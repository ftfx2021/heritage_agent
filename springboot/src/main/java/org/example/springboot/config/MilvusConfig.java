package org.example.springboot.config;

import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.ai.vectorstore.filter.Filter;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Milvus 向量数据库条件化配置
 * 
 * 启动时尝试连接 Milvus，连接失败时提供空实现，不阻止应用启动
 */
@Slf4j
@Configuration
public class MilvusConfig {

    @Value("${spring.ai.vectorstore.milvus.client.host:localhost}")
    private String host;

    @Value("${spring.ai.vectorstore.milvus.client.port:19530}")
    private int port;

    @Value("${spring.ai.vectorstore.milvus.database-name:default}")
    private String databaseName;

    @Value("${spring.ai.vectorstore.milvus.collection-name:heritage_knowledge}")
    private String collectionName;

    @Value("${spring.ai.vectorstore.milvus.embedding-dimension:2560}")
    private int embeddingDimension;

    @Value("${spring.ai.vectorstore.milvus.initialize-schema:true}")
    private boolean initializeSchema;

    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        try {
            log.info("尝试连接 Milvus: {}:{}", host, port);

            MilvusServiceClient milvusClient = new MilvusServiceClient(
                ConnectParam.newBuilder()
                    .withHost(host)
                    .withPort(port)
                    .withDatabaseName(databaseName)
                    .build()
            );

            MilvusVectorStore vectorStore = MilvusVectorStore.builder(milvusClient, embeddingModel)
                .collectionName(collectionName)
                .embeddingDimension(embeddingDimension)
                .initializeSchema(initializeSchema)
                .build();

            vectorStore.afterPropertiesSet();

            log.info("✓ Milvus 向量数据库连接成功");
            return vectorStore;
        } catch (Exception e) {
            log.warn("✗ Milvus 向量数据库连接失败，将使用空实现，相关功能不可用: {}", e.getMessage());
            return new NoOpVectorStore();
        }
    }

    /**
     * Milvus 不可用时的空实现，避免 NPE
     */
    public static class NoOpVectorStore implements VectorStore {

        @Override
        public void add(List<Document> documents) {
            log.warn("Milvus 不可用，忽略文档添加操作");
        }

        @Override
        public void delete(List<String> idList) {
            log.warn("Milvus 不可用，忽略删除操作");
        }

        @Override
        public void delete(Filter.Expression expression) {
            log.warn("Milvus 不可用，忽略按表达式删除操作");
        }

        @Override
        public List<Document> similaritySearch(SearchRequest request) {
            log.warn("Milvus 不可用，返回空搜索结果");
            return Collections.emptyList();
        }

        private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(NoOpVectorStore.class);
    }
}
