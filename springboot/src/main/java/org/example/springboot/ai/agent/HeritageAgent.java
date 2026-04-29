package org.example.springboot.ai.agent;


import lombok.extern.slf4j.Slf4j;
import org.example.springboot.ai.PromptManage;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;

/**
 * 非遗智能体 - AI 非遗文化顾问
 * 
 * 注意：不要加 @Component，在 Controller 里手动 new
 */
@Slf4j
public class HeritageAgent extends ToolCallAgent {

    /**
     * 构造函数（不带 MCP 工具描述和用户信息）
     */
    public HeritageAgent(ToolCallback[] allTools, ChatModel chatModel) {
        this(allTools, chatModel, null, null);
    }

    /**
     * 构造函数（带 MCP 工具描述）
     */
    public HeritageAgent(ToolCallback[] allTools, ChatModel chatModel, String mcpToolsDescription) {
        this(allTools, chatModel, mcpToolsDescription, null);
    }

    /**
     * 构造函数（完整版，带 MCP 工具描述和用户信息）
     * 
     * @param allTools 所有可用工具
     * @param chatModel AI 模型
     * @param mcpToolsDescription MCP 工具描述文本
     * @param userName 当前登录用户昵称（可为空）
     */
    public HeritageAgent(ToolCallback[] allTools, ChatModel chatModel, String mcpToolsDescription, 
                         String userName) {
        super(allTools);
        this.setName("HeritageAgent");
        
        String systemPrompt = buildSystemPrompt(mcpToolsDescription, userName);
        this.setSystemPrompt(systemPrompt);
        this.setNextStepPrompt(PromptManage.HERITAGE_AGENT_NEXT_STEP_PROMPT);
        this.setMaxSteps(15);
        
        ChatClient chatClient = ChatClient.builder(chatModel).build();
        this.setChatClient(chatClient);
        
        log.info("[HeritageAgent] 初始化完成，可用工具数: {}, 用户: {}", 
                allTools.length, userName != null ? userName : "未登录");
    }

    /**
     * 构建包含用户信息和 MCP 工具信息的系统提示词
     */
    private String buildSystemPrompt(String mcpToolsDescription, String userName) {
        String basePrompt = PromptManage.getHeritageAgentSystemPrompt(userName);
        
        if (mcpToolsDescription == null || mcpToolsDescription.isBlank()) {
            return basePrompt;
        }
        
        return basePrompt + """
            
            ## MCP 外部工具（重要！优先使用）
            以下是通过 MCP 协议接入的外部工具，请根据用户需求优先使用：
            
            """ + mcpToolsDescription + """
            
            **使用建议**：
            - 获取真实的非遗体验分享、探店攻略、手作体验时，优先使用小红书工具
            - 查询非遗相关展览、市集、工坊等真实用户评价时，优先使用小红书工具
            - 查询非遗相关新闻和政策时，优先使用搜索工具
            - 获取非遗传承人最新动态时，优先使用搜索工具
            - 这些工具提供的信息更加实时和真实
            """;
    }
}
