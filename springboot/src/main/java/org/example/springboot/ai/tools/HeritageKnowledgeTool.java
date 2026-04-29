package org.example.springboot.ai.tools;

import lombok.extern.slf4j.Slf4j;
import org.example.springboot.ai.rag.HeritageKnowledgeBaseService;
import org.springframework.ai.document.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 非遗知识库搜索工具（RAG）
 * 
 * 封装 HeritageKnowledgeBaseService，供 Agent 调用
 */
@Slf4j
@Component
public class HeritageKnowledgeTool {

    @Autowired
    private HeritageKnowledgeBaseService knowledgeBaseService;

    @Tool(
        name = "searchHeritageKnowledge",
        description = "搜索本地非遗知识库（基于向量数据库的RAG检索），获取专业的非遗文化知识。" +
                "当用户询问非遗历史、技艺详情、文化背景、保护政策等深度知识时使用此工具。" +
                "返回知识库中最相关的文档片段。",
        returnDirect = false
    )
    public String searchHeritageKnowledge(
        @ToolParam(description = "搜索关键词或问题，如'苏绣的历史渊源'、'非遗保护政策'、'景德镇瓷器制作工艺'等") String query
    ) {
        try {
            log.info("AI工具调用: 搜索非遗知识库, query={}", query);

            List<Document> docs = knowledgeBaseService.search(query, 5);

            if (docs == null || docs.isEmpty()) {
                return String.format("在非遗知识库中未找到与'%s'相关的内容。", query);
            }

            StringBuilder result = new StringBuilder(
                    String.format("从非遗知识库中找到 %d 条相关知识：\n\n", docs.size()));

            for (int i = 0; i < docs.size(); i++) {
                Document doc = docs.get(i);
                String source = doc.getMetadata().getOrDefault("source", "未知").toString();
                String category = doc.getMetadata().getOrDefault("category", "").toString();

                result.append(String.format("**知识片段 %d**（来源: %s", i + 1, source));
                if (!category.isEmpty()) {
                    result.append("，类别: ").append(category);
                }
                result.append("）\n");

                String text = doc.getText();
                if (text.length() > 300) {
                    text = text.substring(0, 300) + "...";
                }
                result.append(text).append("\n\n");
            }

            return result.toString();

        } catch (Exception e) {
            log.error("搜索非遗知识库失败: {}", e.getMessage(), e);
            return "查询非遗知识库时发生错误，请稍后重试。";
        }
    }
}
