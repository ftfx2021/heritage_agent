package org.example.springboot.ai.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import io.modelcontextprotocol.client.McpSyncClient;
import jakarta.annotation.Resource;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Value;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 处理工具调用的基础代理类，具体实现了 think 和 act 方法
 * 
 * 参考项目: src/main/java/com/yupi/yuaiagent/agent/ToolCallAgent.java
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class ToolCallAgent extends ReActAgent {



    // 保存工具调用信息的响应结果（要调用那些工具）
    private ChatResponse toolCallChatResponse;

    // 工具调用管理者
    private final ToolCallingManager toolCallingManager;

    // 禁用 Spring AI 内置的工具调用机制，自己维护选项和消息上下文
    private final ChatOptions chatOptions;

    private String searchApiKey;






    private final ToolCallback[] availableTools;



    public ToolCallAgent(ToolCallback[] availableTools) {
        super();
        this.availableTools = availableTools;
        this.toolCallingManager = ToolCallingManager.builder().build();

        // 禁用 Spring AI 内置的工具调用机制，自己维护选项和消息上下文
        this.chatOptions = OpenAiChatOptions.builder()
                .internalToolExecutionEnabled(false)
                .build();
    }

    /**
     * 处理当前状态并决定下一步行动
     *
     * @return 是否需要执行行动
     */
    @Override
    public boolean think() {
        // 1、校验提示词，拼接用户提示词
        if (StrUtil.isNotBlank(getNextStepPrompt())) {
            UserMessage userMessage = new UserMessage(getNextStepPrompt());
            getMessageList().add(userMessage);
        }
        // 2、调用 AI 大模型，获取工具调用结果
        List<Message> messageList = getMessageList();

        Prompt prompt = new Prompt(messageList, this.chatOptions);
        try {
            // 发送思考开始事件
            sendThinkingStep(getCurrentStep(), "think", "正在思考...", List.of());
            
            ChatResponse chatResponse = getChatClient().prompt(prompt)
                    .system(getSystemPrompt())
                    .toolCallbacks(availableTools)
                    .call()
                    .chatResponse();
            // 记录响应，用于等下 Act
            this.toolCallChatResponse = chatResponse;
            // 3、解析工具调用结果，获取要调用的工具
            // 助手消息
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            // 获取要调用的工具列表
            List<AssistantMessage.ToolCall> toolCallList = assistantMessage.getToolCalls();
            // 输出提示信息
            String result = assistantMessage.getText();
            log.info(getName() + "的思考：" + result);
            log.info(getName() + "选择了 " + toolCallList.size() + " 个工具来使用");
            
            List<String> toolNames = toolCallList.stream()
                    .map(AssistantMessage.ToolCall::name)
                    .collect(Collectors.toList());
            
            String toolCallInfo = toolCallList.stream()
                    .map(toolCall -> String.format("工具名称：%s，参数：%s", toolCall.name(), toolCall.arguments()))
                    .collect(Collectors.joining("\n"));
            log.info(toolCallInfo);
            
            // 发送思考结果事件
            String thinkContent = StrUtil.isNotBlank(result) ? result : "分析完成，准备执行工具";
            sendThinkingStep(getCurrentStep(), "think", 
                    thinkContent.length() > 300 ? thinkContent.substring(0, 300) + "..." : thinkContent, 
                    toolNames);
            
            // 收集思考过程到 thinkingProcessCollector
            addThinkingProcess(getCurrentStep(), result, toolCallInfo.isEmpty() ? null : toolCallInfo);
            
            // 如果不需要调用工具，返回 false
            if (toolCallList.isEmpty()) {
                // 只有不调用工具时，才需要手动记录助手消息
                getMessageList().add(assistantMessage);
                return false;
            } else {
                // 需要调用工具时，无需记录助手消息，因为调用工具时会自动记录
                return true;
            }
        } catch (Exception e) {
            log.error(getName() + "的思考过程遇到了问题：" + e.getMessage());
            getMessageList().add(new AssistantMessage("处理时遇到了错误：" + e.getMessage()));
            // 发送错误事件
            sendThinkingStep(getCurrentStep(), "error", "处理时遇到了错误：" + e.getMessage(), List.of());
            // 记录错误到思考过程
            addThinkingProcess(getCurrentStep(), "处理时遇到了错误：" + e.getMessage(), null);
            return false;
        }
    }

    /**
     * 执行工具调用并处理结果
     *
     * @return 执行结果
     */
    @Override
    public String act() {
        if (!toolCallChatResponse.hasToolCalls()) {
            return "没有工具需要调用";
        }
        
        // 获取要调用的工具名称
        List<String> toolNames = toolCallChatResponse.getResult().getOutput().getToolCalls().stream()
                .map(AssistantMessage.ToolCall::name)
                .collect(Collectors.toList());
        
        // 发送工具执行开始事件
        sendThinkingStep(getCurrentStep(), "act", "正在执行工具: " + String.join(", ", toolNames), toolNames);
        
        // 调用工具
        Prompt prompt = new Prompt(getMessageList(), this.chatOptions);
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallChatResponse);
        // 记录消息上下文，conversationHistory 已经包含了助手消息和工具调用返回的结果
        setMessageList(toolExecutionResult.conversationHistory());
        ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
        
        // 判断是否调用了终止工具
        for (ToolResponseMessage.ToolResponse response : toolResponseMessage.getResponses()) {
            if ("doTerminate".equals(response.name())) {
                // 任务结束，更改状态
                setState(AgentState.FINISHED);
                // 返回 doTerminate 工具的响应数据（即 AI 传入的 finalAnswer 参数）
                String finalAnswer = response.responseData();
                
                // 如果返回的是 JSON 字符串格式（带引号），去掉外层引号
                if (finalAnswer != null && finalAnswer.startsWith("\"") && finalAnswer.endsWith("\"")) {
                    finalAnswer = finalAnswer.substring(1, finalAnswer.length() - 1);
                    // 处理转义字符
                    finalAnswer = finalAnswer.replace("\\n", "\n")
                                            .replace("\\r", "\r")
                                            .replace("\\t", "\t")
                                            .replace("\\\"", "\"")
                                            .replace("\\\\", "\\");
                }
                
                log.info("最终答案：{}", finalAnswer);
                
                // 发送思考过程完成事件
                sendThinkingStep(getCurrentStep(), "final", "任务完成，生成最终回复", List.of("doTerminate"));
                
                // 流式输出最终答案（逐块发送，模拟打字效果）
                streamFinalAnswer(finalAnswer);
                
                // 记录最终答案到思考过程
                addToolResults("**最终答案：**\n" + finalAnswer);
                return finalAnswer;
            }
        }
        
        String results = toolResponseMessage.getResponses().stream()
                .map(response -> "工具 " + response.name() + " 返回的结果：" + response.responseData())
                .collect(Collectors.joining("\n"));
        log.info(results);
        
        // 检测生图工具结果，直接推送图片给前端（不依赖模型转发）
        for (ToolResponseMessage.ToolResponse response : toolResponseMessage.getResponses()) {
            if ("generateImage".equals(response.name())) {
                String responseData = response.responseData();
                // 提取 markdown 图片链接 ![xxx](url)
                java.util.regex.Matcher imgMatcher = java.util.regex.Pattern
                        .compile("!\\[.*?\\]\\((.*?)\\)")
                        .matcher(responseData);
                if (imgMatcher.find()) {
                    String imageUrl = imgMatcher.group(1);
                    sendSseEvent("generated_image", Map.of("url", imageUrl));
                    // 收集图片URL，确保保存到历史记录
                    getGeneratedImageUrls().add(imageUrl);
                    log.info("[ToolCallAgent] 已推送生成图片到前端: {}", imageUrl);
                }
            }
        }
        
        // 发送工具执行结果事件
        String resultPreview = results.length() > 300 ? results.substring(0, 300) + "..." : results;
        sendThinkingStep(getCurrentStep(), "act", resultPreview, toolNames);
        
        // 记录工具执行结果到思考过程
        addToolResults(results);
        
        return results;
    }
    
    /**
     * 流式输出最终答案（逐块发送，模拟打字效果）
     */
    private void streamFinalAnswer(String finalAnswer) {
        if (finalAnswer == null || finalAnswer.isEmpty()) {
            sendSseEvent("final_answer", "");
            return;
        }
        
        // 按行分割，逐行发送（保留 Markdown 结构）
        String[] lines = finalAnswer.split("(?<=\n)");
        for (String line : lines) {
            // 每行再按一定长度分块发送
            int chunkSize = 15; // 每次发送约15个字符
            for (int i = 0; i < line.length(); i += chunkSize) {
                int end = Math.min(i + chunkSize, line.length());
                String chunk = line.substring(i, end);
                sendStreamText(chunk);
                try {
                    Thread.sleep(20); // 20ms 间隔，模拟打字效果
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        // 发送流式完成标记
        sendSseEvent("stream_done", "");
    }

    /**
     * 获取可用工具数量
     */
    public int getAvailableToolCount() {
        return availableTools != null ? availableTools.length : 0;
    }

    /**
     * 获取可用工具名称列表
     */
    public List<String> getAvailableToolNames() {
        if (availableTools == null) {
            return List.of();
        }
        return java.util.Arrays.stream(availableTools)
                .map(tool -> tool.getToolDefinition().name())
                .collect(Collectors.toList());
    }
}
