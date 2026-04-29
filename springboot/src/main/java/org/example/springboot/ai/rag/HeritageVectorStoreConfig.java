package org.example.springboot.ai.rag;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 非遗知识库向量数据库配置
 * 
 * 功能说明：
 * - 使用 Spring AI 自动配置的 Milvus VectorStore
 * - 启动时从文件加载非遗知识文档并向量化存储
 * - 为 RAG 检索工具提供向量存储支持
 */
@Slf4j
@Configuration
public class HeritageVectorStoreConfig {

    @Resource
    private HeritageDocumentLoader heritageDocumentLoader;

    @Autowired
    private VectorStore vectorStore;

    @Value("${knowledge.auto-load:true}")
    private boolean autoLoad;

    @Value("${knowledge.startup-delay-seconds:5}")
    private int startupDelaySeconds;

    private volatile boolean isInitialized = false;

    /**
     * 应用启动完成后异步加载知识库
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (autoLoad && !isInitialized) {
            log.info("========== 应用启动完成，非遗知识库将在后台异步加载 ==========");
            CompletableFuture.runAsync(() -> {
                try {
                    if (startupDelaySeconds > 0) {
                        log.info("等待 {} 秒以确保 Milvus 服务就绪...", startupDelaySeconds);
                        Thread.sleep(startupDelaySeconds * 1000L);
                    }

                    if (!checkVectorStoreReady()) {
                        log.error("VectorStore 未就绪，跳过知识库自动加载");
                        return;
                    }

                    isInitialized = true;
                    loadHeritageDocuments();
                    log.info("非遗知识库初始化完成");

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    log.error("非遗知识库异步加载被中断: {}", e.getMessage());
                } catch (Exception e) {
                    log.error("非遗知识库异步加载失败: {}", e.getMessage(), e);
                }
            });
        } else if (!autoLoad) {
            log.info("非遗知识库自动加载已禁用");
            isInitialized = true;
        }
    }

    private boolean checkVectorStoreReady() {
        try {
            if (vectorStore == null) {
                log.error("VectorStore (Milvus) 未初始化");
                return false;
            }
            if (vectorStore instanceof org.example.springboot.config.MilvusConfig.NoOpVectorStore) {
                log.warn("VectorStore 为空实现（Milvus 不可用），跳过知识库加载");
                return false;
            }
            log.info("✓ VectorStore (Milvus) 已就绪");
            return true;
        } catch (Exception e) {
            log.error("VectorStore (Milvus) 检查失败: {}", e.getMessage());
            return false;
        }
    }

    private void loadHeritageDocuments() {
        log.info("开始从文件加载非遗知识文档到 Milvus...");
        try {
            List<Document> documentList = heritageDocumentLoader.loadMarkdowns();
            if (documentList.isEmpty()) {
                log.warn("未加载到任何非遗知识文档，向量存储为空");
                return;
            }
            vectorStore.add(documentList);
            log.info("非遗知识库加载完成，共加载 {} 个文档块", documentList.size());
        } catch (Exception e) {
            log.error("加载非遗知识文档失败: {}", e.getMessage(), e);
        }
    }

    public boolean isInitialized() {
        return isInitialized;
    }

    public void reloadKnowledgeBase() {
        log.info("手动重新加载非遗知识库...");
        loadHeritageDocuments();
    }
}
