package org.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.dto.response.KnowledgeStatsDTO;
import org.example.springboot.entity.HeritageKnowledge;
import org.example.springboot.enums.VectorizedStatus;
import org.example.springboot.mapper.HeritageKnowledgeMapper;
import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 非遗知识库服务
 * 
 * 管理知识库文档的 CRUD 操作和向量化状态
 */
@Slf4j
@Service
public class HeritageKnowledgeService extends ServiceImpl<HeritageKnowledgeMapper, HeritageKnowledge> {

    @Autowired
    private VectorStore vectorStore;

    private static final String METADATA_KNOWLEDGE_ID = "knowledgeId";
    private static final String METADATA_TITLE = "title";
    private static final String METADATA_REGION = "region";
    private static final String METADATA_PERIOD = "period";
    private static final String METADATA_CATEGORY = "category";
    private static final String METADATA_SOURCE = "source";
    private static final String METADATA_TOTAL_CHUNKS = "totalChunks";
    private static final String METADATA_CHUNK_INDEX = "chunkIndex";
    private static final String METADATA_CHUNK_ID = "chunkId";

    /**
     * 向量化单篇知识文档
     */
    public int syncKnowledge(String knowledgeId) {
        log.info("开始向量化知识文档: {}", knowledgeId);

        HeritageKnowledge knowledge = getById(knowledgeId);
        if (knowledge == null) {
            log.error("知识文档不存在: {}", knowledgeId);
            return 0;
        }

        if (!Integer.valueOf(1).equals(knowledge.getStatus())) {
            log.warn("知识文档状态非发布状态 [{}], 跳过并清理向量库", knowledge.getStatus());
            deleteVectorByKnowledgeId(knowledgeId);
            return 0;
        }

        if (VectorizedStatus.SUCCESS.getCode().equals(knowledge.getVectorizedStatus())
                || VectorizedStatus.ON_GOING.getCode().equals(knowledge.getVectorizedStatus())) {
            log.warn("知识文档 {} 已经向量化或正在向量化，跳过", knowledge.getId());
            return 0;
        }

        boolean updateStart = update(new LambdaUpdateWrapper<HeritageKnowledge>()
                .eq(HeritageKnowledge::getId, knowledgeId)
                .set(HeritageKnowledge::getVectorizedStatus, VectorizedStatus.ON_GOING.getCode())
                .set(HeritageKnowledge::getVectorizedProcessAt, LocalDateTime.now())
                .setSql("vectorized_retry_count = vectorized_retry_count + 1")
        );

        if (!updateStart) {
            log.warn("更新知识文档状态失败，可能文档已被删除");
            return 0;
        }

        try {
            String contentRaw = knowledge.getContent();
            if (contentRaw == null || contentRaw.trim().isEmpty()) {
                throw new RuntimeException("知识文档内容为空");
            }

            StringBuilder docContent = new StringBuilder();
            docContent.append("标题：").append(knowledge.getTitle()).append("\n\n");
            if (knowledge.getSummary() != null && !knowledge.getSummary().trim().isEmpty()) {
                docContent.append("摘要：").append(knowledge.getSummary()).append("\n\n");
            }
            if (knowledge.getRegion() != null && !knowledge.getRegion().trim().isEmpty()) {
                docContent.append("地域：").append(knowledge.getRegion()).append("\n\n");
            }
            docContent.append("正文：\n").append(contentRaw);

            Map<String, Object> metadata = new HashMap<>();
            metadata.put(METADATA_KNOWLEDGE_ID, knowledge.getId());
            metadata.put(METADATA_TITLE, knowledge.getTitle());
            metadata.put(METADATA_REGION, knowledge.getRegion());
            metadata.put(METADATA_PERIOD, knowledge.getPeriod());
            metadata.put(METADATA_CATEGORY, knowledge.getCategory());
            metadata.put(METADATA_SOURCE, knowledge.getSource());

            Document doc = new Document(docContent.toString(), metadata);
            TokenTextSplitter splitter = new TokenTextSplitter();
            List<Document> splitDocs = splitter.apply(List.of(doc));

            if (splitDocs == null || splitDocs.isEmpty()) {
                update(new LambdaUpdateWrapper<HeritageKnowledge>()
                        .eq(HeritageKnowledge::getId, knowledgeId)
                        .set(HeritageKnowledge::getVectorizedStatus, VectorizedStatus.ERROR.getCode())
                        .set(HeritageKnowledge::getVectorizedErrorReason, "内容为空或无法生成有效分片")
                );
                return 0;
            }

            for (int i = 0; i < splitDocs.size(); i++) {
                Document document = splitDocs.get(i);
                document.getMetadata().putIfAbsent(METADATA_TOTAL_CHUNKS, splitDocs.size());
                document.getMetadata().putIfAbsent(METADATA_CHUNK_INDEX, i);
                document.getMetadata().putIfAbsent(METADATA_CHUNK_ID, document.getId());
            }

            deleteVectorByKnowledgeId(knowledgeId);

            log.info("知识文档 [{}] 分块完成，共 {} 个块，准备写入向量库", knowledge.getTitle(), splitDocs.size());
            vectorStore.add(splitDocs);

            update(new LambdaUpdateWrapper<HeritageKnowledge>()
                    .eq(HeritageKnowledge::getId, knowledgeId)
                    .set(HeritageKnowledge::getVectorizedStatus, VectorizedStatus.SUCCESS.getCode())
                    .set(HeritageKnowledge::getLastVectorizedSuccessTime, LocalDateTime.now())
                    .set(HeritageKnowledge::getVectorizedErrorReason, "")
            );

            log.info("知识文档 [{}] 向量化流程结束", knowledge.getTitle());
            return splitDocs.size();

        } catch (Exception e) {
            log.error("向量化知识文档失败 id={}: {}", knowledgeId, e.getMessage(), e);
            update(new LambdaUpdateWrapper<HeritageKnowledge>()
                    .eq(HeritageKnowledge::getId, knowledgeId)
                    .set(HeritageKnowledge::getVectorizedStatus, VectorizedStatus.ERROR.getCode())
                    .set(HeritageKnowledge::getVectorizedErrorReason,
                            e.getMessage() != null && e.getMessage().length() > 500 ?
                                    e.getMessage().substring(0, 500) : e.getMessage())
            );
            return 0;
        }
    }

    /**
     * 从向量库中删除指定知识文档的所有切片
     */
    public void deleteVectorByKnowledgeId(String knowledgeId) {
        try {
            Filter.Expression expression = new FilterExpressionBuilder()
                    .eq(METADATA_KNOWLEDGE_ID, knowledgeId)
                    .build();
            vectorStore.delete(expression);
            log.info("已删除知识文档 {} 的向量数据", knowledgeId);
        } catch (Exception e) {
            log.error("删除向量数据失败: {}", e.getMessage());
        }
    }

    /**
     * 重置知识文档的向量化状态
     */
    public void resetVectorizedStatus(String knowledgeId) {
        log.info("重置知识文档向量化状态: {}", knowledgeId);
        update(new LambdaUpdateWrapper<HeritageKnowledge>()
                .eq(HeritageKnowledge::getId, knowledgeId)
                .set(HeritageKnowledge::getVectorizedStatus, VectorizedStatus.NO.getCode())
                .set(HeritageKnowledge::getVectorizedErrorReason, null)
                .set(HeritageKnowledge::getVectorizedProcessAt, null)
                .set(HeritageKnowledge::getLastVectorizedSuccessTime, null)
        );
    }

    /**
     * 批量向量化所有已发布的知识文档
     */
    public void syncAllKnowledge(boolean incrementalOnly) {
        log.info("开始{}向量化所有知识文档...", incrementalOnly ? "增量" : "全量");

        LambdaQueryWrapper<HeritageKnowledge> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HeritageKnowledge::getStatus, 1);

        if (incrementalOnly) {
            queryWrapper.and(w -> w.isNull(HeritageKnowledge::getVectorizedStatus)
                    .or().eq(HeritageKnowledge::getVectorizedStatus, VectorizedStatus.NO.getCode())
                    .or().eq(HeritageKnowledge::getVectorizedStatus, VectorizedStatus.ERROR.getCode()));
        }

        List<HeritageKnowledge> knowledgeList = list(queryWrapper);

        if (knowledgeList.isEmpty()) {
            log.warn("没有需要向量化的知识文档");
            return;
        }

        log.info("找到 {} 篇需要向量化的知识文档", knowledgeList.size());

        int successCount = 0;
        for (HeritageKnowledge knowledge : knowledgeList) {
            int chunks = syncKnowledge(knowledge.getId());
            if (chunks > 0) {
                successCount++;
            }
        }

        log.info("批量向量化完成，成功: {}/{}", successCount, knowledgeList.size());
    }

    /**
     * 获取知识库统计信息
     */
    public KnowledgeStatsDTO getStats() {
        log.info("获取知识库统计信息");

        KnowledgeStatsDTO statsDTO = new KnowledgeStatsDTO();

        LambdaQueryWrapper<HeritageKnowledge> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(HeritageKnowledge::getStatus, 1);
        List<HeritageKnowledge> publishedList = list(queryWrapper);

        statsDTO.setTotalPublished(publishedList.size());

        int successCount = 0;
        int inProgressCount = 0;
        int failedCount = 0;
        int pendingCount = 0;

        List<KnowledgeStatsDTO.KnowledgeVectorizationStatus> statusList = new ArrayList<>();

        for (HeritageKnowledge knowledge : publishedList) {
            Integer vectorizedStatus = knowledge.getVectorizedStatus();

            if (vectorizedStatus == null || vectorizedStatus.equals(VectorizedStatus.NO.getCode())) {
                pendingCount++;
            } else if (vectorizedStatus.equals(VectorizedStatus.ON_GOING.getCode())) {
                inProgressCount++;
            } else if (vectorizedStatus.equals(VectorizedStatus.SUCCESS.getCode())) {
                successCount++;
            } else if (vectorizedStatus.equals(VectorizedStatus.ERROR.getCode())) {
                failedCount++;
            }

            KnowledgeStatsDTO.KnowledgeVectorizationStatus status = new KnowledgeStatsDTO.KnowledgeVectorizationStatus();
            status.setKnowledgeId(knowledge.getId());
            status.setTitle(knowledge.getTitle());
            status.setRegion(knowledge.getRegion());
            status.setVectorizedStatus(vectorizedStatus);
            status.setVectorizedErrorReason(knowledge.getVectorizedErrorReason());
            status.setLastVectorizedSuccessTime(knowledge.getLastVectorizedSuccessTime());
            statusList.add(status);
        }

        statsDTO.setSuccessfullyVectorized(successCount);
        statsDTO.setInProgressVectorization(inProgressCount);
        statsDTO.setFailedVectorization(failedCount);
        statsDTO.setPendingVectorization(pendingCount);
        statsDTO.setKnowledgeStatuses(statusList);

        return statsDTO;
    }

    /**
     * 分页查询知识文档
     */
    public Page<HeritageKnowledge> pageQuery(int page, int size, String region, Integer status) {
        LambdaQueryWrapper<HeritageKnowledge> queryWrapper = new LambdaQueryWrapper<>();

        if (region != null && !region.trim().isEmpty()) {
            queryWrapper.like(HeritageKnowledge::getRegion, region);
        }
        if (status != null) {
            queryWrapper.eq(HeritageKnowledge::getStatus, status);
        }

        queryWrapper.orderByDesc(HeritageKnowledge::getCreateTime);
        return page(new Page<>(page, size), queryWrapper);
    }

    /**
     * 从 Markdown 文件导入知识文档
     */
    @Transactional
    public HeritageKnowledge importFromMarkdown(String title, String content, String region,
                                                 String period, String category, String source) {
        HeritageKnowledge knowledge = new HeritageKnowledge();
        knowledge.setTitle(title);
        knowledge.setContent(content);
        knowledge.setRegion(region);
        knowledge.setPeriod(period);
        knowledge.setCategory(category);
        knowledge.setSource(source);
        knowledge.setStatus(1);
        knowledge.setVectorizedStatus(VectorizedStatus.NO.getCode());
        knowledge.setVectorizedRetryCount(0);
        knowledge.setCreateTime(LocalDateTime.now());
        knowledge.setUpdateTime(LocalDateTime.now());

        if (content != null && content.length() > 200) {
            knowledge.setSummary(content.substring(0, 200) + "...");
        } else {
            knowledge.setSummary(content);
        }

        save(knowledge);
        return knowledge;
    }

    /**
     * 删除知识文档（同时删除向量数据）
     */
    @Transactional
    public void deleteKnowledge(String knowledgeId) {
        log.info("删除知识文档: {}", knowledgeId);
        deleteVectorByKnowledgeId(knowledgeId);
        removeById(knowledgeId);
        log.info("知识文档删除完成: {}", knowledgeId);
    }

    /**
     * 更新知识文档（重置向量化状态）
     */
    @Transactional
    public void updateKnowledge(HeritageKnowledge knowledge) {
        log.info("更新知识文档: {}", knowledge.getId());
        knowledge.setUpdateTime(LocalDateTime.now());
        knowledge.setVectorizedStatus(VectorizedStatus.NO.getCode());
        knowledge.setVectorizedErrorReason(null);
        updateById(knowledge);
    }

    /**
     * 根据来源查询知识文档
     */
    public HeritageKnowledge getBySource(String source) {
        return getOne(new LambdaQueryWrapper<HeritageKnowledge>()
                .eq(HeritageKnowledge::getSource, source));
    }

    /**
     * 检查来源是否已存在
     */
    public boolean existsBySource(String source) {
        return count(new LambdaQueryWrapper<HeritageKnowledge>()
                .eq(HeritageKnowledge::getSource, source)) > 0;
    }
}
