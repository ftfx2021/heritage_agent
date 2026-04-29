package org.example.springboot.ai.chatmemory;

import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.ChatMessage;
import org.example.springboot.entity.ChatSession;
import org.example.springboot.service.ChatMessageService;
import org.example.springboot.service.ChatSessionService;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 持久化ChatMemory实现
 * 
 * 桥接内存缓存（InMemoryChatMemory）和数据库持久化存储
 * 实现会话数据的持久化和恢复
 */
@Slf4j
@Component
public class PersistentChatMemory implements ChatMemory {

    @Autowired
    private InMemoryChatMemory inMemoryChatMemory;

    @Autowired
    private ChatSessionService chatSessionService;

    @Autowired
    private ChatMessageService chatMessageService;

    /**
     * 最大加载到内存的消息数量
     */
    private static final int MAX_MEMORY_MESSAGES = 50;

    @Override
    public void add(String conversationId, List<Message> messages) {
        // 调用带思考过程的方法，思考过程为null
        addWithThinkingProcess(conversationId, messages, null, 0);
    }
    
    /**
     * 添加消息到会话（带思考过程）
     * 
     * @param conversationId 会话ID
     * @param messages 消息列表（只包含用户消息和AI最终回复）
     * @param thinkingProcess AI思考过程（可为null）
     * @param steps 执行步数
     */
    public void addWithThinkingProcess(String conversationId, List<Message> messages, 
                                        String thinkingProcess, int steps) {
        log.info("addWithThinkingProcess 被调用: conversationId={}, messageCount={}, thinkingProcess长度={}", 
                conversationId, messages.size(), thinkingProcess != null ? thinkingProcess.length() : 0);
        
        // 1. 追加到内存缓存（不是替换，是追加本次对话的消息）
        inMemoryChatMemory.add(conversationId, messages);
        
        // 2. 异步写入数据库
        for (Message message : messages) {
            String role = getMessageRole(message);
            String content = message.getText();
            
            // 只有assistant消息才保存思考过程
            String processToSave = "assistant".equals(role) ? thinkingProcess : null;
            
            log.info("准备保存消息: role={}, contentLength={}, thinkingProcess长度={}", 
                    role, content != null ? content.length() : 0, processToSave != null ? processToSave.length() : 0);
            
            // 异步保存消息
            chatMessageService.saveMessageAsync(conversationId, role, content, processToSave);
            
            // 更新会话消息数量
            chatSessionService.incrementMessageCount(conversationId);
            
            // 如果是第一条用户消息，自动生成会话标题
            if ("user".equals(role)) {
                ChatSession session = chatSessionService.getById(conversationId);
                if (session != null && "新对话".equals(session.getTitle())) {
                    chatSessionService.autoGenerateTitle(conversationId, content);
                }
            }
        }
        
        log.debug("添加消息到会话: conversationId={}, messageCount={}, hasThinkingProcess={}", 
                conversationId, messages.size(), thinkingProcess != null);
    }

    @Override
    public List<Message> get(String conversationId) {
        // 优先从内存获取
        List<Message> memoryMessages = inMemoryChatMemory.get(conversationId);
        
        if (memoryMessages != null && !memoryMessages.isEmpty()) {
            return memoryMessages;
        }
        
        // 内存没有，从数据库加载
        log.info("内存中无会话数据，从数据库加载: conversationId={}", conversationId);
        return loadSessionFromDatabase(conversationId);
    }

    @Override
    public void clear(String conversationId) {
        // 仅清除内存缓存，不删除数据库记录
        inMemoryChatMemory.clear(conversationId);
        log.info("清除会话内存缓存: conversationId={}", conversationId);
    }

    /**
     * 从数据库加载会话消息到内存
     * 
     * @param sessionId 会话ID
     * @return 消息列表
     */
    public List<Message> loadSession(String sessionId) {
        // 先清除内存中的旧数据
        inMemoryChatMemory.clear(sessionId);
        
        // 从数据库加载
        List<Message> messages = loadSessionFromDatabase(sessionId);
        
        // 写入内存
        if (!messages.isEmpty()) {
            inMemoryChatMemory.add(sessionId, messages);
        }
        
        log.info("加载会话到内存: sessionId={}, messageCount={}", sessionId, messages.size());
        return messages;
    }

    /**
     * 确保会话存在，不存在则创建
     * 
     * @param sessionId 会话ID（可为null）
     * @param userId 用户ID（可为null）
     * @return 有效的会话ID
     */
    public String ensureSession(String sessionId, Long userId) {
        // 如果sessionId为空，创建新会话
        if (sessionId == null || sessionId.trim().isEmpty()) {
            ChatSession session = chatSessionService.createSession(userId, "新对话");
            return session.getId();
        }
        
        // 检查会话是否存在
        ChatSession session = chatSessionService.getById(sessionId);
        if (session == null || session.getStatus() == 0) {
            // 会话不存在或已删除，创建新会话
            ChatSession newSession = chatSessionService.createSession(userId, "新对话");
            return newSession.getId();
        }
        
        // 如果会话存在但未绑定用户，且当前有用户登录，则绑定
        if (session.getUserId() == null && userId != null) {
            chatSessionService.bindSessionToUser(sessionId, userId);
        }
        
        // 检查内存中是否有数据，没有则从数据库加载
        List<Message> memoryMessages = inMemoryChatMemory.get(sessionId);
        if (memoryMessages == null || memoryMessages.isEmpty()) {
            loadSession(sessionId);
        }
        
        return sessionId;
    }

    /**
     * 从数据库加载消息并转换为Spring AI Message对象
     */
    private List<Message> loadSessionFromDatabase(String sessionId) {
        List<ChatMessage> dbMessages = chatMessageService.getMessageHistory(sessionId, MAX_MEMORY_MESSAGES);
        List<Message> messages = new ArrayList<>();
        
        for (ChatMessage dbMessage : dbMessages) {
            Message message = convertToSpringMessage(dbMessage);
            if (message != null) {
                messages.add(message);
            }
        }
        
        return messages;
    }

    /**
     * 将数据库消息转换为Spring AI Message对象
     */
    private Message convertToSpringMessage(ChatMessage dbMessage) {
        String role = dbMessage.getRole();
        String content = dbMessage.getContent();
        
        return switch (role) {
            case "user" -> new UserMessage(content);
            case "assistant" -> new AssistantMessage(content);
            case "system" -> new SystemMessage(content);
            default -> {
                log.warn("未知的消息角色: {}", role);
                yield null;
            }
        };
    }

    /**
     * 获取消息角色字符串
     */
    private String getMessageRole(Message message) {
        if (message instanceof UserMessage) {
            return "user";
        } else if (message instanceof AssistantMessage) {
            return "assistant";
        } else if (message instanceof SystemMessage) {
            return "system";
        } else {
            return "unknown";
        }
    }

    /**
     * 获取会话数量（内存中）
     */
    public int getConversationCount() {
        return inMemoryChatMemory.getConversationCount();
    }

    /**
     * 获取指定会话的消息数量（内存中）
     */
    public int getMessageCount(String conversationId) {
        return inMemoryChatMemory.getMessageCount(conversationId);
    }
}
