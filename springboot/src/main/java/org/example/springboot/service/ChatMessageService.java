package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.ChatMessage;
import org.example.springboot.mapper.ChatMessageMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI对话消息服务
 * 
 * 管理用户与AI非遗助手的对话消息内容
 */
@Slf4j
@Service
public class ChatMessageService extends ServiceImpl<ChatMessageMapper, ChatMessage> {

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 保存消息（同步方式）
     */
    public ChatMessage saveMessage(String sessionId, String role, String content, String thinkingProcess) {
        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setRole(role);
        message.setContent(content);

        // 将思考过程包装成JSON格式
        if (thinkingProcess != null && !thinkingProcess.isEmpty()) {
            try {
                Map<String, Object> thinkingMap = new HashMap<>();
                thinkingMap.put("content", thinkingProcess);
                thinkingMap.put("timestamp", System.currentTimeMillis());
                message.setThinkingProcess(objectMapper.writeValueAsString(thinkingMap));
            } catch (JsonProcessingException e) {
                log.error("序列化思考过程失败: {}", e.getMessage());
                message.setThinkingProcess("{\"content\":\"序列化失败\"}");
            }
        }

        message.setCreateTime(LocalDateTime.now());
        save(message);
        log.info("保存消息成功: sessionId={}, role={}, contentLength={}, hasThinking={}",
                sessionId, role, content != null ? content.length() : 0, thinkingProcess != null);
        return message;
    }

    /**
     * 异步保存消息
     */
    @Async
    public void saveMessageAsync(String sessionId, String role, String content, String thinkingProcess) {
        try {
            saveMessage(sessionId, role, content, thinkingProcess);
        } catch (Exception e) {
            log.error("异步保存消息失败: sessionId={}, role={}, error={}", sessionId, role, e.getMessage());
        }
    }

    /**
     * 获取会话消息历史（限制数量）
     */
    public List<ChatMessage> getMessageHistory(String sessionId, int limit) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getSessionId, sessionId)
                   .orderByDesc(ChatMessage::getCreateTime)
                   .last("LIMIT " + limit);

        List<ChatMessage> messages = list(queryWrapper);
        java.util.Collections.reverse(messages);
        return messages;
    }

    /**
     * 获取会话所有消息
     */
    public List<ChatMessage> getAllMessages(String sessionId) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getSessionId, sessionId)
                   .orderByAsc(ChatMessage::getCreateTime);
        return list(queryWrapper);
    }

    /**
     * 删除会话所有消息
     */
    public void deleteBySessionId(String sessionId) {
        remove(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId));
        log.info("删除会话消息: sessionId={}", sessionId);
    }

    /**
     * 获取会话最后一条消息
     */
    public ChatMessage getLastMessage(String sessionId) {
        LambdaQueryWrapper<ChatMessage> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(ChatMessage::getSessionId, sessionId)
                   .orderByDesc(ChatMessage::getCreateTime)
                   .last("LIMIT 1");
        return getOne(queryWrapper);
    }

    /**
     * 获取会话消息数量
     */
    public long getMessageCount(String sessionId) {
        return count(new LambdaQueryWrapper<ChatMessage>()
                .eq(ChatMessage::getSessionId, sessionId));
    }
}
