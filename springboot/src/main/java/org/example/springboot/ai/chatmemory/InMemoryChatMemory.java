package org.example.springboot.ai.chatmemory;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 基于内存的对话记忆实现
 * 
 * 用于存储用户会话历史，支持多轮对话
 * 
 * 参考: src/main/java/com/yupi/yuaiagent/chatmemory/FileBasedChatMemory.java
 */
@Slf4j
@Component
public class InMemoryChatMemory implements ChatMemory {

    /**
     * 会话存储：conversationId -> 消息列表
     */
    private final Map<String, List<Message>> conversationStore = new ConcurrentHashMap<>();

    /**
     * 最大消息数量（防止内存溢出）
     */
    private static final int MAX_MESSAGES_PER_CONVERSATION = 50;

    @Override
    public void add(String conversationId, List<Message> messages) {
        List<Message> conversationMessages = conversationStore.computeIfAbsent(
                conversationId, 
                k -> new ArrayList<>()
        );
        
        conversationMessages.addAll(messages);
        
        // 如果消息过多，移除最早的消息（保留最近的）
        if (conversationMessages.size() > MAX_MESSAGES_PER_CONVERSATION) {
            int removeCount = conversationMessages.size() - MAX_MESSAGES_PER_CONVERSATION;
            conversationMessages.subList(0, removeCount).clear();
            log.debug("会话 {} 消息过多，移除了 {} 条旧消息", conversationId, removeCount);
        }
        
        log.debug("会话 {} 添加了 {} 条消息，当前共 {} 条", 
                conversationId, messages.size(), conversationMessages.size());
    }

    @Override
    public List<Message> get(String conversationId) {
        List<Message> messages = conversationStore.get(conversationId);
        // 返回副本，防止外部修改影响内部存储
        return messages != null ? new ArrayList<>(messages) : new ArrayList<>();
    }

    @Override
    public void clear(String conversationId) {
        conversationStore.remove(conversationId);
        log.info("已清除会话 {} 的记忆", conversationId);
    }

    /**
     * 清除所有会话记忆
     */
    public void clearAll() {
        conversationStore.clear();
        log.info("已清除所有会话记忆");
    }

    /**
     * 获取会话数量
     */
    public int getConversationCount() {
        return conversationStore.size();
    }

    /**
     * 获取指定会话的消息数量
     */
    public int getMessageCount(String conversationId) {
        List<Message> messages = conversationStore.get(conversationId);
        return messages != null ? messages.size() : 0;
    }
}
