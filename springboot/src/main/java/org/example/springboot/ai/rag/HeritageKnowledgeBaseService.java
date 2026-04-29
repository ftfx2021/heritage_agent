package org.example.springboot.ai.rag;

import io.modelcontextprotocol.client.McpSyncClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 非遗知识库服务
 * 
 * 功能说明：
 * - 基于 Milvus 向量数据库的非遗知识库检索
 * - 支持相似度搜索和 RAG 问答
 * - 集成 MCP 工具
 */
@Slf4j
@Service
public class HeritageKnowledgeBaseService {

    @Autowired
    private VectorStore vectorStore;

    @Autowired
    @Qualifier("open-ai")
    private ChatClient chatClient;

    @Autowired(required = false)
    private List<McpSyncClient> mcpSyncClients;

    private static final String METADATA_CATEGORY = "category";
    private static final String METADATA_REGION = "region";
    private static final String METADATA_CRAFT = "craft";
    private static final String METADATA_SOURCE = "source";

    /**
     * 在知识库中搜索相关文档
     */
    public List<Document> search(String question, int topK) {
        log.info("搜索非遗知识库，问题: {}", question);

        SearchRequest request = SearchRequest.builder()
                .query(question)
                .topK(topK)
                .build();

        List<Document> results = vectorStore.similaritySearch(request);
        if (results != null) {
            log.info("找到 {} 个相关文档", results.size());
        }

        return results;
    }

    /**
     * 按类别搜索文档
     */
    public List<Document> searchByCategory(String category, int topK) {
        log.info("按类别搜索: {}", category);

        try {
            Filter.Expression expression = new FilterExpressionBuilder()
                    .eq(METADATA_CATEGORY, category)
                    .build();

            SearchRequest request = SearchRequest.builder()
                    .query(category + " 非遗知识")
                    .filterExpression(expression)
                    .topK(topK)
                    .build();

            return vectorStore.similaritySearch(request);
        } catch (Exception e) {
            log.warn("按类别过滤搜索失败，回退到普通搜索: {}", e.getMessage());
            return search(category + " 非遗知识", topK);
        }
    }

    /**
     * 按地域搜索文档
     */
    public List<Document> searchByRegion(String region, int topK) {
        log.info("按地域搜索: {}", region);

        try {
            Filter.Expression expression = new FilterExpressionBuilder()
                    .eq(METADATA_REGION, region)
                    .build();

            SearchRequest request = SearchRequest.builder()
                    .query(region + " 非遗文化")
                    .filterExpression(expression)
                    .topK(topK)
                    .build();

            return vectorStore.similaritySearch(request);
        } catch (Exception e) {
            log.warn("按地域过滤搜索失败，回退到普通搜索: {}", e.getMessage());
            return search(region + " 非遗文化", topK);
        }
    }

    /**
     * 基于知识库进行问答
     */
    public String ask(String question) {
        return ask(question, 5);
    }

    public String ask(String question, int topK) {
        List<Document> relevantDocs = search(question, topK);
        return askWithDocs(question, relevantDocs);
    }

    public String askWithDocs(String question, List<Document> relevantDocs) {
        log.info("非遗知识库问答，问题: {}", question);

        if (relevantDocs == null || relevantDocs.isEmpty()) {
            return "抱歉，在非遗知识库中没有找到相关信息。请尝试换个问法或咨询其他问题。";
        }

        String prompt = buildPrompt(question, relevantDocs);

        String answer = chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        log.info("问答完成");
        return answer;
    }

    /**
     * 流式问答
     */
    public Flux<String> streamAskWithDocs(String question, List<Document> relevantDocs) {
        log.info("非遗知识库流式问答，问题: {}", question);

        if (relevantDocs == null || relevantDocs.isEmpty()) {
            return Flux.just("抱歉，在非遗知识库中没有找到相关信息。");
        }

        String prompt = buildPrompt(question, relevantDocs);

        if (mcpSyncClients != null && !mcpSyncClients.isEmpty()) {
            Map<String, McpSyncClient> uniqueClients = new LinkedHashMap<>();
            for (McpSyncClient client : mcpSyncClients) {
                String clientName = client.getClientInfo().name();
                if (!uniqueClients.containsKey(clientName)) {
                    uniqueClients.put(clientName, client);
                }
            }

            List<McpSyncClient> deduplicatedClients = new ArrayList<>(uniqueClients.values());

            SyncMcpToolCallbackProvider syncMcpToolCallbackProvider = SyncMcpToolCallbackProvider.builder()
                    .mcpClients(deduplicatedClients)
                    .build();

            return chatClient.prompt()
                    .user(prompt)
                    .toolCallbacks(syncMcpToolCallbackProvider.getToolCallbacks())
                    .stream()
                    .content();
        }

        return chatClient.prompt()
                .user(prompt)
                .stream()
                .content();
    }

    private String buildPrompt(String question, List<Document> relevantDocs) {
        String context = relevantDocs.stream()
                .map(doc -> {
                    String source = doc.getMetadata().getOrDefault(METADATA_SOURCE, "未知").toString();
                    String category = doc.getMetadata().getOrDefault(METADATA_CATEGORY, "").toString();
                    String region = doc.getMetadata().getOrDefault(METADATA_REGION, "").toString();

                    StringBuilder sb = new StringBuilder();
                    sb.append("【来源: ").append(source);
                    if (!category.isEmpty()) {
                        sb.append(" | 类别: ").append(category);
                    }
                    if (!region.isEmpty()) {
                        sb.append(" | 地域: ").append(region);
                    }
                    sb.append("】\n").append(doc.getText());
                    return sb.toString();
                })
                .collect(Collectors.joining("\n\n---\n\n"));

        return String.format(
                """
                你是一个专业的非物质文化遗产顾问助手。请根据以下非遗知识库内容回答用户的问题。
                如果知识库中没有相关信息，请诚实告知用户，并提供一些通用的非遗文化建议。
                回答时请引用信息来源，并给出实用的文化传承建议。
                
                非遗知识库内容：
                %s
                
                用户问题：%s
                
                请用中文回答，并尽量提供详细、专业的非遗文化解答：""",
                context,
                question
        );
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        try {
            SearchRequest request = SearchRequest.builder()
                    .query("非遗")
                    .topK(1)
                    .build();
            List<Document> testResults = vectorStore.similaritySearch(request);

            stats.put("status", "connected");
            stats.put("testSearchSuccess", testResults != null);
            stats.put("message", "Milvus 向量数据库连接正常");

        } catch (Exception e) {
            stats.put("status", "error");
            stats.put("error", e.getMessage());
            stats.put("message", "Milvus 向量数据库连接异常");
        }
        return stats;
    }

    public void deleteBySource(String source) {
        log.info("删除来源为 {} 的文档", source);
        try {
            Filter.Expression expression = new FilterExpressionBuilder()
                    .eq(METADATA_SOURCE, source)
                    .build();
            vectorStore.delete(expression);
            log.info("删除完成");
        } catch (Exception e) {
            log.error("删除文档失败: {}", e.getMessage(), e);
        }
    }
}
