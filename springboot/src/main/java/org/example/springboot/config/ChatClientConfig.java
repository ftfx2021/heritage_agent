package org.example.springboot.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;

import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.openai.OpenAiChatModel;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ChatClient 配置类
 * 
 * @author system
 */
@Configuration
public class ChatClientConfig {
    public static final Integer MAX_MEMORY_MESSAGE_SIZE = 30;
    
    /**
     * 配置 ChatMemory - 内存存储的会话记忆
     * 
     * @return ChatMemory 内存存储的会话记忆实例
     */
    @Bean
    public ChatMemory chatMemory() {
        return MessageWindowChatMemory.builder()
                .maxMessages(MAX_MEMORY_MESSAGE_SIZE) // 窗口最大消息数目，保留最近30条消息
                .build();
    }


    /**
     * 配置 ChatClient - OpenAI兼容的聊天客户端
     * 
     * Spring AI 会自动扫描带有 @Tool 注解的方法，无需手动注册
     * @param chatMemory 会话记忆存储
     * @return ChatClient 实例
     */
    @Bean("deepseek")
    public ChatClient chatClientbyDeepseek(DeepSeekChatModel chatModel,
                                           ChatMemory chatMemory) {
        return ChatClient.builder(chatModel).
                defaultSystem("你是非遗智能助手，提供非遗知识咨询服务。").
                defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory()).build())
                .build();
    }

    /**
     * 配置 ChatClient - OpenAI兼容（SiliconFlow）
     * 用于 RAG 知识库问答和 Agent 智能体
     *
     * @param chatModel OpenAI聊天模型
     * @return ChatClient 实例
     */
    @Bean("open-ai")
    public ChatClient chatClientByOpenAi(OpenAiChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultSystem("你是非遗智能助手，提供专业的非物质文化遗产知识咨询服务。")
                .build();
    }
}

