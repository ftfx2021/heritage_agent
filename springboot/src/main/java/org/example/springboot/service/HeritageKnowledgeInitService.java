package org.example.springboot.service;

import lombok.extern.slf4j.Slf4j;
import org.example.springboot.entity.HeritageKnowledge;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 非遗知识库初始化服务
 * 
 * 应用启动时自动将 Markdown 文件导入到数据库
 */
@Slf4j
@Service
public class HeritageKnowledgeInitService {

    @Autowired
    private HeritageKnowledgeService knowledgeService;

    @Value("${knowledge.auto-import-files:true}")
    private boolean autoImportFiles;

    @Value("${knowledge.import-delay-seconds:3}")
    private int importDelaySeconds;

    // YAML front matter 正则
    private static final Pattern YAML_PATTERN = Pattern.compile("^---\\s*\\n(.*?)\\n---\\s*\\n", Pattern.DOTALL);
    private static final Pattern TITLE_PATTERN = Pattern.compile("title:\\s*[\"']?(.+?)[\"']?\\s*$", Pattern.MULTILINE);
    private static final Pattern REGION_PATTERN = Pattern.compile("region:\\s*[\"']?(.+?)[\"']?\\s*$", Pattern.MULTILINE);
    private static final Pattern PERIOD_PATTERN = Pattern.compile("period:\\s*[\"']?(.+?)[\"']?\\s*$", Pattern.MULTILINE);
    private static final Pattern CATEGORY_PATTERN = Pattern.compile("category:\\s*[\"']?(.+?)[\"']?\\s*$", Pattern.MULTILINE);

    /**
     * 应用启动后自动导入 Markdown 文件到数据库
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onApplicationReady() {
        if (!autoImportFiles) {
            log.info("知识库文件自动导入已禁用");
            return;
        }

        CompletableFuture.runAsync(() -> {
            try {
                if (importDelaySeconds > 0) {
                    log.info("等待 {} 秒后开始导入知识库文件...", importDelaySeconds);
                    Thread.sleep(importDelaySeconds * 1000L);
                }
                importMarkdownFiles();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("知识库文件导入被中断: {}", e.getMessage());
            } catch (Exception e) {
                log.error("知识库文件导入失败: {}", e.getMessage(), e);
            }
        });
    }

    /**
     * 导入 Markdown 文件到数据库
     */
    public void importMarkdownFiles() {
        log.info("开始导入非遗知识 Markdown 文件到数据库...");

        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();

            String[] patterns = {
                    "classpath:heritage-knowledge/*.md"
            };

            int importedCount = 0;
            int skippedCount = 0;

            for (String pattern : patterns) {
                try {
                    Resource[] resources = resolver.getResources(pattern);
                    for (Resource resource : resources) {
                        if (resource.exists() && resource.isReadable()) {
                            boolean imported = importSingleFile(resource);
                            if (imported) {
                                importedCount++;
                            } else {
                                skippedCount++;
                            }
                        }
                    }
                } catch (Exception e) {
                    log.warn("扫描路径 {} 失败: {}", pattern, e.getMessage());
                }
            }

            log.info("知识库文件导入完成，导入: {} 篇，跳过: {} 篇", importedCount, skippedCount);

        } catch (Exception e) {
            log.error("导入 Markdown 文件失败: {}", e.getMessage(), e);
        }
    }

    /**
     * 导入单个文件
     */
    private boolean importSingleFile(Resource resource) {
        try {
            String filename = resource.getFilename();
            String source = "classpath:" + filename;

            if (knowledgeService.existsBySource(source)) {
                log.debug("文件已存在，跳过: {}", filename);
                return false;
            }

            String content;
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
                content = reader.lines().collect(Collectors.joining("\n"));
            }

            String title = extractTitle(content, filename);
            String region = extractMetadata(content, REGION_PATTERN);
            String period = extractMetadata(content, PERIOD_PATTERN);
            String category = extractMetadata(content, CATEGORY_PATTERN);

            String cleanContent = removeYamlFrontMatter(content);

            HeritageKnowledge knowledge = knowledgeService.importFromMarkdown(
                    title, cleanContent, region, period, category, source);

            log.info("导入文件成功: {} -> ID: {}", filename, knowledge.getId());
            return true;

        } catch (Exception e) {
            log.error("导入文件失败 {}: {}", resource.getFilename(), e.getMessage());
            return false;
        }
    }

    private String extractTitle(String content, String filename) {
        Matcher matcher = TITLE_PATTERN.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        if (filename != null && filename.endsWith(".md")) {
            return filename.substring(0, filename.length() - 3);
        }
        return "未命名文档";
    }

    private String extractMetadata(String content, Pattern pattern) {
        Matcher matcher = pattern.matcher(content);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    private String removeYamlFrontMatter(String content) {
        Matcher matcher = YAML_PATTERN.matcher(content);
        if (matcher.find()) {
            return content.substring(matcher.end()).trim();
        }
        return content;
    }
}
