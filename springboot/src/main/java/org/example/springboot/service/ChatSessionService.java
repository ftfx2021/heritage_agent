package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.ChatMessage;
import org.example.springboot.entity.ChatSession;
import org.example.springboot.mapper.ChatSessionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI对话会话服务
 * 
 * 管理用户与AI非遗助手的会话元数据
 */
@Slf4j
@Service
public class ChatSessionService extends ServiceImpl<ChatSessionMapper, ChatSession> {

    @Autowired
    private ChatMessageService chatMessageService;

    /**
     * 创建新会话
     */
    @Transactional
    public ChatSession createSession(Long userId, String title) {
        ChatSession session = new ChatSession();
        session.setUserId(userId);
        session.setTitle(title != null && !title.trim().isEmpty() ? title : "新对话");
        session.setMessageCount(0);
        session.setStatus(1);
        session.setCreateTime(LocalDateTime.now());
        session.setUpdateTime(LocalDateTime.now());

        save(session);
        log.info("创建新会话: id={}, userId={}, title={}", session.getId(), userId, session.getTitle());
        return session;
    }

    /**
     * 获取用户会话列表
     */
    public List<ChatSession> getSessionList(Long userId) {
        LambdaQueryWrapper<ChatSession> queryWrapper = new LambdaQueryWrapper<>();

        if (userId != null) {
            queryWrapper.eq(ChatSession::getUserId, userId);
        } else {
            return List.of();
        }

        queryWrapper.eq(ChatSession::getStatus, 1)
                   .orderByDesc(ChatSession::getUpdateTime);

        List<ChatSession> sessions = list(queryWrapper);

        for (ChatSession session : sessions) {
            ChatMessage lastMessage = chatMessageService.getLastMessage(session.getId());
            if (lastMessage != null) {
                String content = lastMessage.getContent();
                session.setLastMessage(content.length() > 50 ? content.substring(0, 50) + "..." : content);
            }
        }

        return sessions;
    }

    /**
     * 获取会话详情
     */
    public ChatSession getSessionDetail(String sessionId) {
        ChatSession session = getById(sessionId);
        if (session == null || session.getStatus() == 0) {
            return null;
        }

        ChatMessage lastMessage = chatMessageService.getLastMessage(sessionId);
        if (lastMessage != null) {
            String content = lastMessage.getContent();
            session.setLastMessage(content.length() > 50 ? content.substring(0, 50) + "..." : content);
        }

        return session;
    }

    /**
     * 更新会话标题
     */
    public void updateTitle(String sessionId, String title) {
        update(new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .set(ChatSession::getTitle, title)
                .set(ChatSession::getUpdateTime, LocalDateTime.now()));
        log.info("更新会话标题: sessionId={}, title={}", sessionId, title);
    }

    /**
     * 删除会话（软删除）
     */
    @Transactional
    public void deleteSession(String sessionId) {
        update(new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .set(ChatSession::getStatus, 0)
                .set(ChatSession::getUpdateTime, LocalDateTime.now()));
        log.info("删除会话: sessionId={}", sessionId);
    }

    /**
     * 检查会话访问权限
     */
    public boolean checkSessionAccess(String sessionId, Long userId) {
        ChatSession session = getById(sessionId);
        if (session == null || session.getStatus() == 0) {
            return false;
        }
        if (session.getUserId() == null) {
            return true;
        }
        return session.getUserId().equals(userId);
    }

    /**
     * 增加会话消息数量
     */
    public void incrementMessageCount(String sessionId) {
        update(new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .setSql("message_count = message_count + 1")
                .set(ChatSession::getUpdateTime, LocalDateTime.now()));
    }

    /**
     * 根据首条消息自动生成会话标题
     */
    public void autoGenerateTitle(String sessionId, String firstMessage) {
        if (firstMessage == null || firstMessage.trim().isEmpty()) {
            return;
        }
        String title = firstMessage.length() > 20 ? firstMessage.substring(0, 20) + "..." : firstMessage;
        title = title.replace("\n", " ").replace("\r", "");
        updateTitle(sessionId, title);
    }

    /**
     * 绑定会话到用户
     */
    public void bindSessionToUser(String sessionId, Long userId) {
        update(new LambdaUpdateWrapper<ChatSession>()
                .eq(ChatSession::getId, sessionId)
                .isNull(ChatSession::getUserId)
                .set(ChatSession::getUserId, userId)
                .set(ChatSession::getUpdateTime, LocalDateTime.now()));
        log.info("绑定会话到用户: sessionId={}, userId={}", sessionId, userId);
    }
}
