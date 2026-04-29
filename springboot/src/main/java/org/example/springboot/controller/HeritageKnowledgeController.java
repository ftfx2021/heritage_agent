package org.example.springboot.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.springboot.ai.rag.HeritageKnowledgeBaseService;
import org.example.springboot.ai.rag.HeritageVectorStoreConfig;
import org.example.springboot.common.Result;
import org.example.springboot.dto.response.KnowledgeStatsDTO;
import org.example.springboot.entity.HeritageKnowledge;
import org.example.springboot.service.HeritageKnowledgeService;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import reactor.core.publisher.Flux;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 非遗知识库管理控制器
 *
 * 功能说明：
 * - 提供知识库搜索、问答接口
 * - 提供知识库文档 CRUD 管理接口
 * - 提供向量化管理接口
 */
@Slf4j
@RestController
@RequestMapping("/heritage-knowledge")
@Tag(name = "非遗知识库管理", description = "基于 Milvus 的非遗知识库 RAG 接口")
public class HeritageKnowledgeController {

    @Autowired
    private HeritageKnowledgeBaseService knowledgeBaseService;

    @Autowired
    private HeritageVectorStoreConfig vectorStoreConfig;

    @Autowired
    private HeritageKnowledgeService knowledgeService;

    // ==================== 搜索与问答接口 ====================

    @GetMapping("/search")
    @Operation(summary = "搜索非遗知识库", description = "根据关键词搜索相关非遗知识文档")
    public Result<List<Map<String, Object>>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "5") int topK) {
        log.info("搜索知识库: query={}, topK={}", query, topK);
        List<Document> documents = knowledgeBaseService.search(query, topK);
        List<Map<String, Object>> results = documents.stream()
                .map(doc -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("content", doc.getText());
                    item.put("metadata", doc.getMetadata());
                    String preview = doc.getText();
                    if (preview.length() > 200) {
                        preview = preview.substring(0, 200) + "...";
                    }
                    item.put("preview", preview);
                    return item;
                })
                .collect(Collectors.toList());
        return Result.success(results);
    }

    @GetMapping("/search/region")
    @Operation(summary = "按地域搜索", description = "根据地域名称搜索相关非遗知识")
    public Result<List<Map<String, Object>>> searchByRegion(
            @RequestParam String region,
            @RequestParam(defaultValue = "5") int topK) {
        log.info("按地域搜索: region={}, topK={}", region, topK);
        List<Document> documents = knowledgeBaseService.searchByRegion(region, topK);
        List<Map<String, Object>> results = documents.stream()
                .map(doc -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("content", doc.getText());
                    item.put("metadata", doc.getMetadata());
                    return item;
                })
                .collect(Collectors.toList());
        return Result.success(results);
    }

    @PostMapping("/ask")
    @Operation(summary = "知识库问答", description = "基于非遗知识库进行 RAG 问答")
    public Result<String> ask(
            @RequestParam String question,
            @RequestParam(defaultValue = "5") int topK) {
        log.info("知识库问答: question={}, topK={}", question, topK);
        String answer = knowledgeBaseService.ask(question, topK);
        return Result.success(answer);
    }

    @GetMapping(value = "/ask/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "知识库流式问答", description = "基于非遗知识库进行流式 RAG 问答")
    public Flux<String> askStream(
            @RequestParam String question,
            @RequestParam(defaultValue = "5") int topK) {
        log.info("知识库流式问答: question={}, topK={}", question, topK);
        List<Document> relevantDocs = knowledgeBaseService.search(question, topK);
        return knowledgeBaseService.streamAskWithDocs(question, relevantDocs);
    }

    // ==================== 知识库管理接口 ====================

    @GetMapping("/list")
    @Operation(summary = "分页查询知识文档", description = "分页查询知识库中的文档列表")
    public Result<Page<HeritageKnowledge>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) Integer status) {
        log.info("分页查询知识文档: page={}, size={}, region={}, status={}", page, size, region, status);
        Page<HeritageKnowledge> result = knowledgeService.pageQuery(page, size, region, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取知识文档详情", description = "根据ID获取知识文档详细信息")
    public Result<HeritageKnowledge> getById(@PathVariable String id) {
        log.info("获取知识文档详情: id={}", id);
        HeritageKnowledge knowledge = knowledgeService.getById(id);
        if (knowledge == null) {
            return Result.error("知识文档不存在");
        }
        return Result.success(knowledge);
    }

    @PostMapping
    @Operation(summary = "新增知识文档", description = "新增一篇非遗知识文档")
    public Result<HeritageKnowledge> add(@RequestBody HeritageKnowledge knowledge) {
        log.info("新增知识文档: title={}", knowledge.getTitle());
        HeritageKnowledge created = knowledgeService.importFromMarkdown(
                knowledge.getTitle(),
                knowledge.getContent(),
                knowledge.getRegion(),
                knowledge.getPeriod(),
                knowledge.getCategory(),
                knowledge.getSource()
        );
        return Result.success(created);
    }

    @PostMapping("/upload")
    @Operation(summary = "上传MD文件", description = "上传 Markdown 文件导入到知识库")
    public Result<Map<String, Object>> uploadMarkdown(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String category) {
        log.info("上传MD文件: filename={}, size={}", file.getOriginalFilename(), file.getSize());
        String filename = file.getOriginalFilename();
        if (filename == null || !filename.toLowerCase().endsWith(".md")) {
            return Result.error("只支持上传 .md 格式的文件");
        }
        try {
            String content;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                content = reader.lines().collect(Collectors.joining("\n"));
            }
            if (content == null || content.trim().isEmpty()) {
                return Result.error("文件内容为空");
            }
            String title = filename.substring(0, filename.length() - 3);
            HeritageKnowledge created = knowledgeService.importFromMarkdown(
                    title, content, region, period, category, "file:" + filename);
            Map<String, Object> result = new HashMap<>();
            result.put("id", created.getId());
            result.put("title", created.getTitle());
            result.put("contentLength", content.length());
            result.put("success", true);
            return Result.success(result);
        } catch (Exception e) {
            log.error("上传MD文件失败: {}", e.getMessage(), e);
            return Result.error("上传失败: " + e.getMessage());
        }
    }

    @PostMapping("/upload/batch")
    @Operation(summary = "批量上传MD文件", description = "批量上传多个 Markdown 文件导入到知识库")
    public Result<Map<String, Object>> uploadMarkdownBatch(
            @RequestParam("files") MultipartFile[] files,
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String period,
            @RequestParam(required = false) String category) {
        log.info("批量上传MD文件: count={}", files.length);
        List<Map<String, Object>> successList = new ArrayList<>();
        List<Map<String, Object>> failList = new ArrayList<>();
        for (MultipartFile file : files) {
            String filename = file.getOriginalFilename();
            if (filename == null || !filename.toLowerCase().endsWith(".md")) {
                Map<String, Object> fail = new HashMap<>();
                fail.put("filename", filename);
                fail.put("error", "不是 .md 格式文件");
                failList.add(fail);
                continue;
            }
            try {
                String content;
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                    content = reader.lines().collect(Collectors.joining("\n"));
                }
                if (content == null || content.trim().isEmpty()) {
                    Map<String, Object> fail = new HashMap<>();
                    fail.put("filename", filename);
                    fail.put("error", "文件内容为空");
                    failList.add(fail);
                    continue;
                }
                String title = filename.substring(0, filename.length() - 3);
                HeritageKnowledge created = knowledgeService.importFromMarkdown(
                        title, content, region, period, category, "file:" + filename);
                Map<String, Object> success = new HashMap<>();
                success.put("id", created.getId());
                success.put("title", created.getTitle());
                success.put("filename", filename);
                successList.add(success);
            } catch (Exception e) {
                log.error("上传文件 {} 失败: {}", filename, e.getMessage());
                Map<String, Object> fail = new HashMap<>();
                fail.put("filename", filename);
                fail.put("error", e.getMessage());
                failList.add(fail);
            }
        }
        Map<String, Object> result = new HashMap<>();
        result.put("successCount", successList.size());
        result.put("failCount", failList.size());
        result.put("successList", successList);
        result.put("failList", failList);
        return Result.success(result);
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新知识文档", description = "更新知识文档内容（会重置向量化状态）")
    public Result<String> update(@PathVariable String id, @RequestBody HeritageKnowledge knowledge) {
        log.info("更新知识文档: id={}", id);
        knowledge.setId(id);
        knowledgeService.updateKnowledge(knowledge);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除知识文档", description = "删除知识文档（同时删除向量数据）")
    public Result<String> delete(@PathVariable String id) {
        log.info("删除知识文档: id={}", id);
        knowledgeService.deleteKnowledge(id);
        return Result.success("删除成功");
    }

    // ==================== 向量化管理接口 ====================

    @PostMapping("/{id}/vectorize")
    @Operation(summary = "向量化单篇文档", description = "将指定知识文档向量化存储到 Milvus")
    public Result<Map<String, Object>> vectorize(@PathVariable String id) {
        log.info("向量化单篇文档: id={}", id);
        int chunks = knowledgeService.syncKnowledge(id);
        Map<String, Object> result = new HashMap<>();
        result.put("knowledgeId", id);
        result.put("chunks", chunks);
        result.put("success", chunks > 0);
        if (chunks <= 0) {
            return Result.error("向量化失败，请检查文档内容或向量数据库连接状态");
        }
        return Result.success(result);
    }

    @PostMapping("/vectorize/all")
    @Operation(summary = "批量向量化所有文档", description = "向量化所有已发布的知识文档")
    public Result<String> vectorizeAll(
            @RequestParam(defaultValue = "true") boolean incrementalOnly) {
        log.info("批量向量化所有文档: incrementalOnly={}", incrementalOnly);
        try {
            knowledgeService.syncAllKnowledge(incrementalOnly);
            return Result.success("批量向量化任务已启动");
        } catch (Exception e) {
            log.error("批量向量化失败: {}", e.getMessage(), e);
            return Result.error("批量向量化失败: " + e.getMessage());
        }
    }

    @PostMapping("/{id}/reset-vectorize")
    @Operation(summary = "重置向量化状态", description = "重置知识文档的向量化状态为未向量化")
    public Result<String> resetVectorize(@PathVariable String id) {
        log.info("重置向量化状态: id={}", id);
        knowledgeService.resetVectorizedStatus(id);
        return Result.success("重置成功");
    }

    @DeleteMapping("/{id}/vector")
    @Operation(summary = "删除向量数据", description = "仅删除 Milvus 中的向量数据，保留数据库记录")
    public Result<String> deleteVector(@PathVariable String id) {
        log.info("删除向量数据: id={}", id);
        knowledgeService.deleteVectorByKnowledgeId(id);
        knowledgeService.resetVectorizedStatus(id);
        return Result.success("向量数据已删除");
    }

    // ==================== 统计与状态接口 ====================

    @GetMapping("/stats")
    @Operation(summary = "获取知识库统计信息", description = "获取知识库文档数量和向量化状态统计")
    public Result<KnowledgeStatsDTO> getStats() {
        log.info("获取知识库统计信息");
        KnowledgeStatsDTO stats = knowledgeService.getStats();
        return Result.success(stats);
    }

    @GetMapping("/vector-status")
    @Operation(summary = "获取向量数据库状态", description = "获取 Milvus 向量数据库连接状态")
    public Result<Map<String, Object>> getVectorStatus() {
        log.info("获取向量数据库状态");
        Map<String, Object> status = knowledgeBaseService.getStats();
        status.put("initialized", vectorStoreConfig.isInitialized());
        return Result.success(status);
    }

    @PostMapping("/reload")
    @Operation(summary = "重新加载知识库", description = "从文件重新加载非遗知识文档到向量数据库")
    public Result<String> reload() {
        log.info("手动重新加载知识库");
        try {
            vectorStoreConfig.reloadKnowledgeBase();
            return Result.success("知识库重新加载成功");
        } catch (Exception e) {
            log.error("重新加载知识库失败: {}", e.getMessage(), e);
            return Result.error("重新加载失败: " + e.getMessage());
        }
    }

    @PostMapping("/sync-from-db")
    @Operation(summary = "从数据库同步到向量库", description = "将数据库中的知识文档同步到 Milvus 向量库")
    public Result<String> syncFromDatabase(
            @RequestParam(defaultValue = "true") boolean incrementalOnly) {
        log.info("从数据库同步到向量库: incrementalOnly={}", incrementalOnly);
        try {
            knowledgeService.syncAllKnowledge(incrementalOnly);
            return Result.success("同步任务已启动");
        } catch (Exception e) {
            log.error("同步失败: {}", e.getMessage(), e);
            return Result.error("同步失败: " + e.getMessage());
        }
    }
}
