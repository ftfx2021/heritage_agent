package org.example.springboot.ai.rag;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 非遗知识文档加载器
 * 
 * 功能说明：
 * - 加载 heritage-knowledge 目录下的所有 Markdown 格式非遗知识文档
 * - 从 YAML front matter 中提取元数据（类别、地域、技艺类型）
 * - 将文档分割成适合向量存储的文档块
 */
@Component
@Slf4j
public class HeritageDocumentLoader {

    private final ResourcePatternResolver resourcePatternResolver;

    /**
     * 非遗知识库文档路径
     */
    private static final String[] HERITAGE_KNOWLEDGE_PATHS = {
            "classpath:heritage-knowledge/*.md",
            "classpath:*非遗知识.md"
    };

    public HeritageDocumentLoader(ResourcePatternResolver resourcePatternResolver) {
        this.resourcePatternResolver = resourcePatternResolver;
    }

    /**
     * 加载所有非遗知识 Markdown 文档
     */
    public List<Document> loadMarkdowns() {
        List<Document> allDocuments = new ArrayList<>();
        
        for (String path : HERITAGE_KNOWLEDGE_PATHS) {
            try {
                Resource[] resources = resourcePatternResolver.getResources(path);
                log.info("从路径 {} 发现 {} 个非遗知识文档", path, resources.length);
                
                for (Resource resource : resources) {
                    try {
                        List<Document> documents = loadSingleDocument(resource);
                        allDocuments.addAll(documents);
                        log.info("成功加载文档: {}, 分割为 {} 个文档块", 
                                resource.getFilename(), documents.size());
                    } catch (Exception e) {
                        log.error("加载文档失败: {}, 错误: {}", resource.getFilename(), e.getMessage());
                    }
                }
            } catch (IOException e) {
                log.warn("扫描路径 {} 失败: {}", path, e.getMessage());
            }
        }
        
        log.info("共加载 {} 个文档块", allDocuments.size());
        return allDocuments;
    }

    private List<Document> loadSingleDocument(Resource resource) throws IOException {
        String filename = resource.getFilename();
        Map<String, String> yamlMetadata = extractYamlFrontMatter(resource);
        
        MarkdownDocumentReaderConfig config = MarkdownDocumentReaderConfig.builder()
                .withHorizontalRuleCreateDocument(true)
                .withIncludeCodeBlock(false)
                .withIncludeBlockquote(true)
                .withAdditionalMetadata("filename", filename)
                .withAdditionalMetadata("source", "heritage-knowledge/" + filename)
                .build();
        
        MarkdownDocumentReader reader = new MarkdownDocumentReader(resource, config);
        List<Document> documents = reader.get();
        
        for (Document doc : documents) {
            if (yamlMetadata.containsKey("category")) {
                doc.getMetadata().put("category", yamlMetadata.get("category"));
            }
            if (yamlMetadata.containsKey("region")) {
                doc.getMetadata().put("region", yamlMetadata.get("region"));
            }
            if (yamlMetadata.containsKey("craft")) {
                doc.getMetadata().put("craft", yamlMetadata.get("craft"));
            }
        }
        
        return documents;
    }

    private Map<String, String> extractYamlFrontMatter(Resource resource) {
        Map<String, String> metadata = new HashMap<>();
        
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            
            String line;
            boolean inFrontMatter = false;
            int delimiterCount = 0;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                if (line.equals("---")) {
                    delimiterCount++;
                    if (delimiterCount == 1) {
                        inFrontMatter = true;
                        continue;
                    } else if (delimiterCount == 2) {
                        break;
                    }
                }
                
                if (inFrontMatter && line.contains(":")) {
                    int colonIndex = line.indexOf(":");
                    String key = line.substring(0, colonIndex).trim();
                    String value = line.substring(colonIndex + 1).trim();
                    
                    if (!key.isEmpty() && !value.isEmpty()) {
                        metadata.put(key, value);
                    }
                }
            }
        } catch (IOException e) {
            log.warn("提取 YAML front matter 失败: {}, 错误: {}", 
                    resource.getFilename(), e.getMessage());
        }
        
        return metadata;
    }

    public List<Document> filterByCategory(List<Document> documents, String category) {
        return documents.stream()
                .filter(doc -> {
                    Object cat = doc.getMetadata().get("category");
                    return cat != null && cat.toString().contains(category);
                })
                .toList();
    }

    public List<Document> filterByRegion(List<Document> documents, String region) {
        return documents.stream()
                .filter(doc -> {
                    Object reg = doc.getMetadata().get("region");
                    return reg != null && reg.toString().contains(region);
                })
                .toList();
    }

    public List<Document> filterByCraft(List<Document> documents, String craft) {
        return documents.stream()
                .filter(doc -> {
                    Object craftMeta = doc.getMetadata().get("craft");
                    return craftMeta != null && craftMeta.toString().contains(craft);
                })
                .toList();
    }
}
