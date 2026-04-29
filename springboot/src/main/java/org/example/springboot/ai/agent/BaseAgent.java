package org.example.springboot.ai.agent;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 抽象基础代理类，用于管理代理状态和执行流程。
 */
@Data
@Slf4j
public abstract class BaseAgent {

    private String name;
    private String systemPrompt;
    private String nextStepPrompt;
    private AgentState state = AgentState.IDLE;
    private int currentStep = 0;
    private int maxSteps = 10;
    private ChatClient chatClient;
    private List<Message> messageList = new ArrayList<>();
    private ChatMemory chatMemory;
    private String conversationId;
    private StringBuilder thinkingProcessCollector = new StringBuilder();
    private String originalUserPrompt;
    /** 用于持久化存储的用户消息（当与 originalUserPrompt 不同时使用，如多模态场景） */
    private String displayUserPrompt;
    private String finalResponse;

    // SSE 输出流（直接写 HttpServletResponse）
    private PrintWriter sseWriter;

    // 收集本次对话中生成的图片URL，用于确保保存到历史记录
    private List<String> generatedImageUrls = new ArrayList<>();

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private long stepIntervalMs = 2000;
    private int maxRetries = 3;

    /**
     * 运行代理（带会话记忆）
     */
    public String run(String userPrompt, String conversationId, ChatMemory chatMemory) {
        this.conversationId = conversationId;
        this.chatMemory = chatMemory;
        this.originalUserPrompt = userPrompt;
        this.thinkingProcessCollector = new StringBuilder();

        if (chatMemory != null && conversationId != null) {
            List<Message> history = chatMemory.get(conversationId);
            if (history != null && !history.isEmpty()) {
                messageList.addAll(new ArrayList<>(history));
                log.info("加载会话 {} 的历史消息: {} 条", conversationId, history.size());
            }
        }
        return run(userPrompt);
    }

    /**
     * 运行代理
     */
    public String run(String userPrompt) {
        if (this.state != AgentState.IDLE) {
            throw new RuntimeException("Cannot run agent from state: " + this.state);
        }
        if (StrUtil.isBlank(userPrompt)) {
            throw new RuntimeException("Cannot run agent with empty user prompt");
        }
        if (this.originalUserPrompt == null) {
            this.originalUserPrompt = userPrompt;
        }
        this.state = AgentState.RUNNING;
        messageList.add(new UserMessage(userPrompt));
        List<String> results = new ArrayList<>();
        try {
            for (int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                int stepNumber = i + 1;
                currentStep = stepNumber;
                log.info("Executing step {}/{}", stepNumber, maxSteps);
                String stepResult = executeStepWithRetry(stepNumber);
                results.add("Step " + stepNumber + ": " + stepResult);
                if (state != AgentState.FINISHED && i < maxSteps - 1) {
                    try { Thread.sleep(stepIntervalMs); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt(); break;
                    }
                }
            }
            if (currentStep >= maxSteps) {
                state = AgentState.FINISHED;
                results.add("Terminated: Reached max steps (" + maxSteps + ")");
            }
            this.finalResponse = extractFinalResponse(results);
            return String.join("\n", results);
        } catch (Exception e) {
            state = AgentState.ERROR;
            log.error("error executing agent", e);
            this.finalResponse = "执行错误：" + e.getMessage();
            return "执行错误" + e.getMessage();
        } finally {
            this.saveMemory();
            this.cleanup();
        }
    }

    private String executeStepWithRetry(int stepNumber) {
        for (int retry = 0; retry <= maxRetries; retry++) {
            try {
                return step();
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : "";
                boolean isRateLimit = msg.contains("RPM limit") || msg.contains("rate_limit")
                        || msg.contains("429") || msg.contains("Too Many Requests")
                        || msg.contains("identity verification");
                if (isRateLimit && retry < maxRetries) {
                    long waitMs = (long) Math.pow(2, retry + 1) * 5000;
                    log.warn("Step {} 触发 RPM 限制，第 {} 次重试，等待 {}ms", stepNumber, retry + 1, waitMs);
                    try { Thread.sleep(waitMs); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt(); throw e;
                    }
                } else {
                    throw e;
                }
            }
        }
        return "重试次数耗尽";
    }

    /**
     * 运行代理（流式输出，带会话记忆）
     * 直接在当前线程中执行，通过 PrintWriter 实时写入 SSE 数据
     */
    public void runStream(String userPrompt, String conversationId, ChatMemory chatMemory, PrintWriter writer) {
        this.conversationId = conversationId;
        this.chatMemory = chatMemory;
        this.originalUserPrompt = userPrompt;
        this.thinkingProcessCollector = new StringBuilder();
        this.sseWriter = writer;

        if (chatMemory != null && conversationId != null) {
            List<Message> history = chatMemory.get(conversationId);
            if (history != null && !history.isEmpty()) {
                messageList.addAll(new ArrayList<>(history));
                log.info("加载会话 {} 的历史消息: {} 条", conversationId, history.size());
            }
        }

        runStream(userPrompt);
    }

    /**
     * 运行代理（流式输出）
     */
    public void runStream(String userPrompt) {
        if (this.state != AgentState.IDLE) {
            sendSseEvent("error", "无法从状态运行代理：" + this.state);
            return;
        }
        if (StrUtil.isBlank(userPrompt)) {
            sendSseEvent("error", "不能使用空提示词运行代理");
            return;
        }
        if (this.originalUserPrompt == null) {
            this.originalUserPrompt = userPrompt;
        }

        this.state = AgentState.RUNNING;
        messageList.add(new UserMessage(userPrompt));
        List<String> results = new ArrayList<>();

        try {
            for (int i = 0; i < maxSteps && state != AgentState.FINISHED; i++) {
                int stepNumber = i + 1;
                currentStep = stepNumber;
                log.info("Executing step {}/{}", stepNumber, maxSteps);

                sendSseEvent("step_start", Map.of("step", stepNumber, "maxSteps", maxSteps));

                String stepResult = executeStepWithRetry(stepNumber);
                results.add("Step " + stepNumber + ": " + stepResult);

                sendSseEvent("step_end", Map.of("step", stepNumber));

                if (state != AgentState.FINISHED && i < maxSteps - 1) {
                    try { Thread.sleep(stepIntervalMs); } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt(); break;
                    }
                }
            }
            if (currentStep >= maxSteps) {
                state = AgentState.FINISHED;
                results.add("Terminated: Reached max steps (" + maxSteps + ")");
                sendSseEvent("max_steps", "达到最大步骤（" + maxSteps + "）");
            }
            this.finalResponse = extractFinalResponse(results);
        } catch (Exception e) {
            state = AgentState.ERROR;
            log.error("error executing agent", e);
            this.finalResponse = "执行错误：" + e.getMessage();
            sendSseEvent("error", e.getMessage());
        } finally {
            this.saveMemory();
            this.cleanup();
        }
    }

    /**
     * 发送 SSE 事件 — 直接写入 PrintWriter 并立即 flush
     */
    public void sendSseEvent(String eventType, Object data) {
        if (sseWriter == null) return;
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("type", eventType);
            event.put("data", data);
            event.put("timestamp", System.currentTimeMillis());
            String jsonStr = objectMapper.writeValueAsString(event);
            // 标准 SSE 格式: "data: {json}\n\n"
            sseWriter.write("data: " + jsonStr + "\n\n");
            sseWriter.flush();
        } catch (Exception e) {
            log.warn("发送SSE事件失败: {}", e.getMessage());
        }
    }

    /**
     * 发送流式文本（用于逐字输出）
     */
    public void sendStreamText(String text) {
        sendSseEvent("stream", Map.of("text", text));
    }

    /**
     * 发送思考过程
     */
    public void sendThinkingStep(int step, String type, String content, List<String> tools) {
        Map<String, Object> data = new HashMap<>();
        data.put("step", step);
        data.put("type", type);
        data.put("content", content);
        data.put("tools", tools != null ? tools : List.of());
        sendSseEvent("thinking", data);
    }

    public abstract String step();

    protected String extractFinalResponse(List<String> results) {
        if (results == null || results.isEmpty()) return "执行完成";
        String lastResult = results.get(results.size() - 1);
        if (lastResult.contains("Reached max steps") && results.size() > 1) {
            lastResult = results.get(results.size() - 2);
        }
        if (lastResult.startsWith("Step ")) {
            int colonIndex = lastResult.indexOf(": ");
            if (colonIndex > 0) return lastResult.substring(colonIndex + 2);
        }
        return lastResult;
    }

    /**
     * 保存会话记忆
     */
    protected void saveMemory() {
        if (chatMemory != null && conversationId != null) {
            List<Message> messagesToSave = new ArrayList<>();
            // 优先使用 displayUserPrompt（多模态场景下只保存用户原始文字，不含图片描述）
            String userMsgToSave = StrUtil.isNotBlank(displayUserPrompt) ? displayUserPrompt : originalUserPrompt;
            if (StrUtil.isNotBlank(userMsgToSave)) {
                messagesToSave.add(new UserMessage(userMsgToSave));
            }
            if (StrUtil.isNotBlank(finalResponse)) {
                // 确保生成的图片URL包含在最终回复中，避免历史记录丢失图片
                String responseToSave = finalResponse;
                if (generatedImageUrls != null && !generatedImageUrls.isEmpty()) {
                    for (String imageUrl : generatedImageUrls) {
                        if (!responseToSave.contains(imageUrl)) {
                            responseToSave = responseToSave + "\n\n![AI生成的图片](" + imageUrl + ")";
                            log.info("将生成的图片URL追加到最终回复中: {}", imageUrl);
                        }
                    }
                }
                AssistantMessage assistantMessage = new AssistantMessage(responseToSave);
                messagesToSave.add(assistantMessage);
                String thinkingStr = thinkingProcessCollector.length() > 0 ? thinkingProcessCollector.toString() : null;
                log.info("思考过程收集器长度: {}, 内容预览: {}",
                        thinkingProcessCollector.length(),
                        thinkingStr != null ? thinkingStr.substring(0, Math.min(200, thinkingStr.length())) + "..." : "null");
                if (chatMemory instanceof org.example.springboot.ai.chatmemory.PersistentChatMemory persistentMemory) {
                    persistentMemory.addWithThinkingProcess(conversationId, messagesToSave, thinkingStr, currentStep);
                    log.info("保存会话 {} 的消息: 用户消息1条, AI回复1条（包含{}步思考过程）", conversationId, currentStep);
                    return;
                }
            }
            if (!messagesToSave.isEmpty()) {
                chatMemory.add(conversationId, messagesToSave);
                log.info("保存会话 {} 的消息: 用户消息1条, AI回复1条", conversationId);
            }
        }
    }

    public void addThinkingProcess(int stepNumber, String thinking, String toolInfo) {
        thinkingProcessCollector.append("### 步骤 ").append(stepNumber).append("\n");
        if (StrUtil.isNotBlank(thinking)) {
            thinkingProcessCollector.append("**思考：**\n").append(thinking).append("\n");
        }
        if (StrUtil.isNotBlank(toolInfo)) {
            thinkingProcessCollector.append("**工具调用：**\n").append(toolInfo).append("\n");
        }
        thinkingProcessCollector.append("\n---\n\n");
    }

    public void addToolResults(String toolResults) {
        if (StrUtil.isNotBlank(toolResults)) {
            thinkingProcessCollector.append("**执行结果：**\n").append(toolResults).append("\n\n");
        }
    }

    protected void cleanup() {
        // 子类可以重写
    }
}
