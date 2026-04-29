package org.example.springboot.controller;

import io.modelcontextprotocol.client.McpSyncClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.ai.TtsService;
import org.example.springboot.ai.VisionService;
import org.example.springboot.ai.agent.HeritageAgent;
import org.example.springboot.ai.chatmemory.PersistentChatMemory;
import org.example.springboot.ai.tools.HeritageKnowledgeTool;
import org.example.springboot.ai.tools.HeritageTools;
import org.example.springboot.ai.tools.ImageGenerationTool;
import org.example.springboot.ai.tools.TerminateTool;
import org.example.springboot.ai.tools.WebSearchTool;
import org.example.springboot.common.Result;
import org.example.springboot.dto.response.UserDetailResponseDTO;
import org.example.springboot.entity.ChatMessage;
import org.example.springboot.entity.ChatSession;
import org.example.springboot.service.ChatMessageService;
import org.example.springboot.service.ChatSessionService;
import org.example.springboot.service.SimpleFileService;
import org.example.springboot.util.JwtTokenUtils;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

@Tag(name = "AI Heritage Agent", description = "AI heritage assistant chat APIs")
@Slf4j
@RestController
@RequestMapping("/heritage-agent")
public class HeritageAgentController {
    private static final List<String> HERITAGE_RELATED_KEYWORDS = List.of(
            "非遗", "非物质文化遗产", "传统技艺", "传统美术", "传统戏剧", "传统音乐", "传统舞蹈",
            "曲艺", "民俗", "手工艺", "刺绣", "剪纸", "皮影", "昆曲", "京剧", "木版年画",
            "陶瓷", "漆器", "竹编", "草编", "绣", "传承人", "申遗", "文化遗产"
    );

    @Resource
    private OpenAiChatModel chatModel;

    @Autowired
    private PersistentChatMemory chatMemory;

    @Resource
    private ChatSessionService chatSessionService;

    @Resource
    private ChatMessageService chatMessageService;

    @Resource
    private HeritageTools heritageTools;

    @Resource
    private HeritageKnowledgeTool heritageKnowledgeTool;

    @Resource
    private WebSearchTool webSearchTool;

    @Resource
    private TerminateTool terminateTool;

    @Resource
    private ImageGenerationTool imageGenerationTool;

    @Autowired(required = false)
    private List<McpSyncClient> syncClients;

    @Resource
    private VisionService visionService;

    @Resource
    private SimpleFileService simpleFileService;

    @Resource
    private TtsService ttsService;

    public record HeritageChatRequest(String message, String sessionId) {}

    public record HeritageChatResponse(boolean success, String result, int steps) {}

    public record CreateSessionRequest(String title) {}

    public record UpdateTitleRequest(String title) {}

    public record SwitchSessionResponse(ChatSession session, List<ChatMessage> messages) {}

    public record AgentStatusResponse(boolean available, List<String> tools, int maxSteps) {}

    public record McpToolInfo(String name, String description) {}

    private ToolCallback[] buildTools() {
        ToolCallback[] localTools = ToolCallbacks.from(
                heritageTools,
                heritageKnowledgeTool,
                webSearchTool,
                imageGenerationTool,
                terminateTool
        );

        ToolCallback[] mcpTools = buildMcpTools();

        return java.util.stream.Stream.concat(
                Arrays.stream(localTools),
                Arrays.stream(mcpTools)
        ).toArray(ToolCallback[]::new);
    }

    private ToolCallback[] buildMcpTools() {
        if (syncClients == null || syncClients.isEmpty()) {
            return new ToolCallback[0];
        }

        Map<String, McpSyncClient> uniqueClients = new LinkedHashMap<>();
        for (McpSyncClient client : syncClients) {
            String clientName = client.getClientInfo().name();
            if (!uniqueClients.containsKey(clientName)) {
                uniqueClients.put(clientName, client);
                log.info("注册 MCP 客户端: {}", clientName);
            }
        }

        List<McpSyncClient> deduplicatedClients = new ArrayList<>(uniqueClients.values());
        SyncMcpToolCallbackProvider provider = SyncMcpToolCallbackProvider.builder()
                .mcpClients(deduplicatedClients)
                .build();
        return provider.getToolCallbacks();
    }

    private Map<String, List<McpToolInfo>> getMcpToolsInfo() {
        Map<String, List<McpToolInfo>> result = new LinkedHashMap<>();
        if (syncClients == null) {
            return result;
        }

        for (McpSyncClient client : syncClients) {
            String clientName = client.getClientInfo().name();
            if (result.containsKey(clientName)) {
                continue;
            }

            List<McpToolInfo> toolInfos = new ArrayList<>();
            try {
                var tools = client.listTools();
                if (tools != null && tools.tools() != null) {
                    for (var tool : tools.tools()) {
                        toolInfos.add(new McpToolInfo(
                                tool.name(),
                                tool.description() != null ? tool.description() : "No description"
                        ));
                    }
                }
            } catch (Exception e) {
                log.warn("获取 MCP 客户端 {} 工具列表失败: {}", clientName, e.getMessage());
            }
            result.put(clientName, toolInfos);
        }
        return result;
    }

    private String buildMcpToolsDescription() {
        Map<String, List<McpToolInfo>> mcpToolsInfo = getMcpToolsInfo();
        if (mcpToolsInfo.isEmpty()) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, List<McpToolInfo>> entry : mcpToolsInfo.entrySet()) {
            String clientName = entry.getKey();
            String displayName = getClientDisplayName(clientName);
            sb.append("### ").append(displayName).append("\n");
            for (McpToolInfo tool : entry.getValue()) {
                sb.append("- **").append(tool.name()).append("**: ").append(tool.description()).append("\n");
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String getClientDisplayName(String clientName) {
        String lowerName = clientName.toLowerCase();
        if (lowerName.contains("xiaohongshu") || lowerName.contains("xhs")) {
            return "Xiaohongshu Tools";
        } else if (lowerName.contains("xinzhi") || lowerName.contains("weather")) {
            return "Weather Tools";
        } else if (lowerName.contains("amap") || lowerName.contains("gaode") || lowerName.contains("高德")) {
            return "AMap Tools";
        } else {
            return clientName + " Tools";
        }
    }

    @Operation(summary = "SSE chat", description = "Stream AI responses via SSE with session memory")
    @GetMapping(value = "/chat", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
    public void chat(
            @RequestParam String message,
            @RequestParam(required = false) String sessionId,
            HttpServletResponse response) throws IOException {

        response.setContentType("text/event-stream;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Connection", "keep-alive");
        response.setCharacterEncoding("UTF-8");
        response.setBufferSize(0);
        response.flushBuffer();

        PrintWriter writer = response.getWriter();

        UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        String userName = null;
        if (currentUser != null) {
            userName = currentUser.getName() != null ? currentUser.getName() : currentUser.getUsername();
        }

        sessionId = chatMemory.ensureSession(sessionId, userId);
        log.info("收到非遗智能体对话请求: message={}, sessionId={}", message, sessionId);

        ToolCallback[] allTools = buildTools();
        String mcpToolsDesc = buildMcpToolsDescription();
        log.info("构建工具完成，共 {} 个", allTools.length);

        HeritageAgent agent = new HeritageAgent(allTools, chatModel, mcpToolsDesc, userName);
        imageGenerationTool.resetCallCount();
        agent.runStream(message, sessionId, chatMemory, writer);

        writer.close();
    }

    @Operation(summary = "multimodal SSE chat", description = "support image upload and multimodal chat")
    @PostMapping(value = "/chat/multimodal", produces = org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE)
    public void chatWithImage(
            @RequestParam String message,
            @RequestParam(required = false) String sessionId,
            @RequestParam("image") MultipartFile image,
            HttpServletResponse response) throws IOException {

        response.setContentType("text/event-stream;charset=UTF-8");
        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("X-Accel-Buffering", "no");
        response.setHeader("Connection", "keep-alive");
        response.setCharacterEncoding("UTF-8");
        response.setBufferSize(0);
        response.flushBuffer();

        PrintWriter writer = response.getWriter();

        UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        String userName = null;
        if (currentUser != null) {
            userName = currentUser.getName() != null ? currentUser.getName() : currentUser.getUsername();
        }

        sessionId = chatMemory.ensureSession(sessionId, userId);
        log.info("收到多模态对话请求: message={}, sessionId={}, imageSize={}KB",
                message, sessionId, image.getSize() / 1024);

        sendSseEvent(writer, "thinking", Map.of(
                "step", 0, "type", "think",
                "content", "正在分析上传图片...", "tools", List.of("VisionModel")));

        VisionService.VisionAnalysisResult visionResult = visionService.analyzeImageWithStatus(image, message);
        String imageDescription = visionResult.success() ? visionResult.content() : visionResult.errorMessage();
        String safeDescription = imageDescription == null ? "" : imageDescription;
        log.info("图片分析结果: success={}, preview={}", visionResult.success(),
                safeDescription.substring(0, Math.min(200, safeDescription.length())));

        String uploadedImageUrl = null;
        try {
            Result<String> uploadResult = simpleFileService.uploadImage(image);
            if (uploadResult != null && uploadResult.isSuccess() && uploadResult.getData() != null) {
                uploadedImageUrl = uploadResult.getData();
            } else {
                log.warn("chatWithImage save upload failed, sessionId={}, msg={}", sessionId,
                        uploadResult != null ? uploadResult.getMsg() : "unknown");
            }
        } catch (Exception e) {
            log.warn("chatWithImage save upload error, sessionId={}, error={}", sessionId, e.getMessage());
        }
        String userMessageForHistory = buildUserImageMessageContent(message, uploadedImageUrl);

        if (!visionResult.success()) {
            sendSseEvent(writer, "thinking", Map.of(
                    "step", 0, "type", "act",
                    "content", "图片识别失败: " + imageDescription,
                    "tools", List.of("VisionModel")));
            sendSseEvent(writer, "result", Map.of(
                    "content", "抱歉，图片识别失败，请更换清晰图片后重试。"));
            sendSseEvent(writer, "done", Map.of("content", "[DONE]"));
            chatMessageService.saveMessage(sessionId, "user", userMessageForHistory, String.valueOf(userId));
            chatMessageService.saveMessage(sessionId, "assistant",
                    "抱歉，图片识别失败，请更换清晰图片后重试。", null);
            writer.close();
            return;
        }

        if (!isHeritageRelated(message, imageDescription)) {
            String reply = "已识别到你上传的图片内容，但它与“非遗”主题关联度较低。"
                    + "本次不会继续调用非遗工具链，避免给出无关结果。"
                    + "你可以上传非遗相关图片（如传统技艺、非遗项目、传承活动等）后再试。";
            sendSseEvent(writer, "thinking", Map.of(
                    "step", 0, "type", "act",
                    "content", "图片内容与非遗主题关联度低，已终止后续工具调用。",
                    "tools", List.of("VisionModel")));
            sendSseEvent(writer, "result", Map.of("content", reply));
            sendSseEvent(writer, "done", Map.of("content", "[DONE]"));
            chatMessageService.saveMessage(sessionId, "user", userMessageForHistory, String.valueOf(userId));
            chatMessageService.saveMessage(sessionId, "assistant", reply, null);
            writer.close();
            return;
        }

        sendSseEvent(writer, "thinking", Map.of(
                "step", 0, "type", "act",
                "content", "图片分析完成: " + (imageDescription.length() > 200
                        ? imageDescription.substring(0, 200) + "..." : imageDescription),
                "tools", List.of("VisionModel")));

        String combinedMessage = String.format(
                "用户上传了一张图片，以下是图片内容描述：\n\n【图片内容】\n%s\n\n【用户问题】\n%s",
                imageDescription, message);

        ToolCallback[] allTools = buildTools();
        String mcpToolsDesc = buildMcpToolsDescription();

        HeritageAgent agent = new HeritageAgent(allTools, chatModel, mcpToolsDesc, userName);
        agent.setDisplayUserPrompt(userMessageForHistory);
        imageGenerationTool.resetCallCount();
        agent.runStream(combinedMessage, sessionId, chatMemory, writer);

        writer.close();
    }

    private String buildUserImageMessageContent(String message, String imageUrl) {
        String text = (message != null && !message.isBlank()) ? message : "（上传了一张图片）";
        if (imageUrl == null || imageUrl.isBlank()) {
            return text;
        }
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("type", "user_image_message");
            payload.put("text", text);
            payload.put("imageUrl", imageUrl);
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(payload);
        } catch (Exception e) {
            log.warn("buildUserImageMessageContent failed: {}", e.getMessage());
            return text;
        }
    }

    private boolean isHeritageRelated(String message, String imageDescription) {
        String merged = ((message == null ? "" : message) + " " + (imageDescription == null ? "" : imageDescription))
                .toLowerCase(Locale.ROOT);
        for (String keyword : HERITAGE_RELATED_KEYWORDS) {
            if (merged.contains(keyword.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }
        return false;
    }

    private void sendSseEvent(PrintWriter writer, String eventType, Object data) {
        try {
            Map<String, Object> event = new HashMap<>();
            event.put("type", eventType);
            event.put("data", data);
            event.put("timestamp", System.currentTimeMillis());
            String jsonStr = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(event);
            writer.write("data: " + jsonStr + "\n\n");
            writer.flush();
        } catch (Exception e) {
            log.warn("发送 SSE 事件失败: {}", e.getMessage());
        }
    }

    @Operation(summary = "sync chat", description = "Return full response after AI finishes")
    @PostMapping("/chat/sync")
    public Result<HeritageChatResponse> chatSync(@RequestBody HeritageChatRequest request) {
        UserDetailResponseDTO currentUser = JwtTokenUtils.getCurrentUser();
        Long userId = currentUser != null ? currentUser.getId() : null;
        String userName = null;
        if (currentUser != null) {
            userName = currentUser.getName() != null ? currentUser.getName() : currentUser.getUsername();
        }

        String sessionId = chatMemory.ensureSession(request.sessionId(), userId);
        log.info("收到非遗智能体同步对话请求: message={}, sessionId={}", request.message(), sessionId);

        try {
            ToolCallback[] allTools = buildTools();
            String mcpToolsDesc = buildMcpToolsDescription();
            HeritageAgent agent = new HeritageAgent(allTools, chatModel, mcpToolsDesc, userName);
            imageGenerationTool.resetCallCount();
            String result = agent.run(request.message(), sessionId, chatMemory);
            int steps = agent.getCurrentStep();

            log.info("非遗智能体同步对话完成，执行步骤数: {}", steps);
            return Result.success(new HeritageChatResponse(true, result, steps));

        } catch (Exception e) {
            log.error("非遗智能体同步对话失败: {}", e.getMessage(), e);
            return Result.error("非遗智能体服务暂时不可用: " + e.getMessage());
        }
    }

    @Operation(summary = "clear memory", description = "Clear in-memory cache for a session")
    @DeleteMapping("/memory/{sessionId}")
    public Result<String> clearMemory(@PathVariable String sessionId) {
        chatMemory.clear(sessionId);
        return Result.success("会话记忆已清除");
    }

    @Operation(summary = "session list", description = "Get all sessions of current user")
    @GetMapping("/sessions")
    public Result<List<ChatSession>> getSessionList() {
        Long userId = JwtTokenUtils.getCurrentUserId();
        List<ChatSession> sessions = chatSessionService.getSessionList(userId);
        return Result.success(sessions);
    }

    @Operation(summary = "create session", description = "Create a new chat session")
    @PostMapping("/sessions")
    public Result<ChatSession> createSession(@RequestBody(required = false) CreateSessionRequest request) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        String title = request != null && request.title() != null ? request.title() : "新对话";
        ChatSession session = chatSessionService.createSession(userId, title);
        return Result.success(session);
    }

    @Operation(summary = "session detail", description = "Get session detail")
    @GetMapping("/sessions/{sessionId}")
    public Result<ChatSession> getSessionDetail(@PathVariable String sessionId) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        if (!chatSessionService.checkSessionAccess(sessionId, userId)) {
            return Result.error("403", "无权访问该会话");
        }
        ChatSession session = chatSessionService.getSessionDetail(sessionId);
        if (session == null) {
            return Result.error("404", "会话不存在");
        }
        return Result.success(session);
    }

    @Operation(summary = "update title", description = "Update session title")
    @PutMapping("/sessions/{sessionId}/title")
    public Result<String> updateSessionTitle(
            @PathVariable String sessionId,
            @RequestBody UpdateTitleRequest request) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        if (!chatSessionService.checkSessionAccess(sessionId, userId)) {
            return Result.error("403", "无权修改该会话");
        }
        chatSessionService.updateTitle(sessionId, request.title());
        return Result.success("标题更新成功");
    }

    @Operation(summary = "delete session", description = "Soft delete session")
    @DeleteMapping("/sessions/{sessionId}")
    public Result<String> deleteSession(@PathVariable String sessionId) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        if (!chatSessionService.checkSessionAccess(sessionId, userId)) {
            return Result.error("403", "无权删除该会话");
        }
        chatSessionService.deleteSession(sessionId);
        chatMemory.clear(sessionId);
        return Result.success("会话已删除");
    }

    @Operation(summary = "message history", description = "Get message history of a session")
    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ChatMessage>> getSessionMessages(
            @PathVariable String sessionId,
            @RequestParam(defaultValue = "100") int limit) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        if (!chatSessionService.checkSessionAccess(sessionId, userId)) {
            return Result.error("403", "无权访问该会话");
        }
        List<ChatMessage> messages = chatMessageService.getMessageHistory(sessionId, limit);
        return Result.success(messages);
    }

    @Operation(summary = "switch session", description = "Switch to session and load history")
    @PostMapping("/sessions/{sessionId}/switch")
    public Result<SwitchSessionResponse> switchSession(@PathVariable String sessionId) {
        Long userId = JwtTokenUtils.getCurrentUserId();
        if (!chatSessionService.checkSessionAccess(sessionId, userId)) {
            return Result.error("403", "无权访问该会话");
        }
        chatMemory.loadSession(sessionId);
        ChatSession session = chatSessionService.getSessionDetail(sessionId);
        List<ChatMessage> messages = chatMessageService.getAllMessages(sessionId);
        return Result.success(new SwitchSessionResponse(session, messages));
    }

    @Operation(summary = "text to speech", description = "Synthesize text to MP3")
    @PostMapping(value = "/tts", produces = "audio/mpeg")
    public ResponseEntity<byte[]> textToSpeech(@RequestBody Map<String, String> body) {
        String text = body.getOrDefault("text", "");
        String voice = body.getOrDefault("voice", "anna");
        byte[] audio = ttsService.synthesize(text, voice);
        if (audio == null || audio.length == 0) {
            return ResponseEntity.status(500).body(null);
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("audio/mpeg"))
                .header("Content-Disposition", "inline; filename=\"speech.mp3\"")
                .body(audio);
    }

    @Operation(summary = "agent status", description = "Get agent status and tools")
    @GetMapping("/status")
    public Result<AgentStatusResponse> getStatus() {
        List<String> toolNames = Arrays.stream(buildTools())
                .map(t -> t.getToolDefinition().name())
                .toList();
        return Result.success(new AgentStatusResponse(true, toolNames, 15));
    }

    @Operation(summary = "get MCP tools", description = "return all configured MCP tools and descriptions")
    @GetMapping("/mcp-tools")
    public Result<Map<String, List<McpToolInfo>>> getMcpTools() {
        return Result.success(getMcpToolsInfo());
    }
}
