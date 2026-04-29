package org.example.springboot.ai.tools;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * AI 图片生成工具 - 使用 SiliconFlow 文生图 API
 *
 * 生成后自动下载图片到本地，避免临时 URL 过期导致无法访问
 */
@Slf4j
@Component
public class ImageGenerationTool {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    @Value("${ai-image.model}")
    private String imageModel;

    @Value("${ai-image.num-inference-steps}")
    private int numInferenceSteps;

    @Value("${ai-image.default-size}")
    private String defaultSize;

    @Value("${ai-image.save-dir}")
    private String localSaveDir;

    @Value("${ai-image.access-path-prefix}")
    private String accessPathPrefix;

    private final RestTemplate restTemplate;

    public ImageGenerationTool(@Value("${ai-image.connect-timeout}") int connectTimeout,
                               @Value("${ai-image.read-timeout}") int readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        this.restTemplate = new RestTemplate(factory);
    }

    /** 单次对话中的生图调用计数（每次对话重置） */
    private final ThreadLocal<Integer> callCount = ThreadLocal.withInitial(() -> 0);
    private static final int MAX_IMAGES_PER_CONVERSATION = 5;

    @Tool(description = "根据文字描述生成图片。当用户要求画图、生成图片、创作非遗相关插画时使用此工具。" +
            "请将用户的中文描述翻译为详细的英文 prompt 以获得最佳效果。" +
            "【重要规则】" +
            "1. 除非用户明确要求图片中包含文字，否则 prompt 中必须加上 'no text, no letters, no words, no characters, no writing'，因为AI生成的文字经常出现乱码。" +
            "2. 每次对话最多生成5张图片，超过后请告知用户已达上限。" +
            "3. 返回生成图片的本地持久化 URL 地址。")
    public String generateImage(
            @ToolParam(description = "英文图片描述 prompt，要详细描述画面内容、风格、色彩等。" +
                    "例如: 'A traditional Chinese paper-cutting artwork of a phoenix, intricate red design on white background, folk art style'")
            String prompt,
            @ToolParam(description = "图片尺寸，可选: '1024x1024'(正方形), '1024x768'(横版), '768x1024'(竖版)。默认 '1024x1024'")
            String imageSize
    ) {
        try {
            // 硬限制：单次对话最多生成5张图片
            int currentCount = callCount.get();
            if (currentCount >= MAX_IMAGES_PER_CONVERSATION) {
                log.warn("[ImageGeneration] 已达到单次对话生图上限: {}", MAX_IMAGES_PER_CONVERSATION);
                return "已达到本次对话的图片生成上限（" + MAX_IMAGES_PER_CONVERSATION + "张），请开启新对话后继续生成。";
            }
            callCount.set(currentCount + 1);

            if (imageSize == null || imageSize.isBlank()) {
                imageSize = defaultSize;
            }

            log.info("[ImageGeneration] 生成图片: prompt={}, size={}", prompt, imageSize);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", imageModel);
            requestBody.put("prompt", prompt);
            requestBody.put("image_size", imageSize);
            requestBody.put("num_inference_steps", numInferenceSteps);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String url = baseUrl + "/v1/images/generations";
            String bodyJson = JSONUtil.toJsonStr(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(bodyJson, headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JSONObject root = JSONUtil.parseObj(response.getBody());

                // 从 images 或 data 字段提取远程 URL
                String remoteUrl = extractImageUrl(root);
                if (remoteUrl == null) {
                    log.warn("[ImageGeneration] 响应中未找到图片URL: {}", response.getBody());
                    return "图片生成失败：响应中未包含图片数据。";
                }

                log.info("[ImageGeneration] 远程图片URL: {}", remoteUrl);

                // 下载图片到本地持久化
                String localPath = downloadToLocal(remoteUrl);
                if (localPath != null) {
                    log.info("[ImageGeneration] 图片已保存到本地: {}", localPath);
                    return "![生成的图片](" + localPath + ")\n\n图片已生成并保存成功。";
                } else {
                    // 下载失败时降级返回远程 URL
                    log.warn("[ImageGeneration] 本地保存失败，返回远程URL（1小时内有效）");
                    return "![生成的图片](" + remoteUrl + ")\n\n图片已生成成功。注意：图片链接1小时内有效，请及时保存。";
                }
            } else {
                log.error("[ImageGeneration] API 调用失败: {}", response.getStatusCode());
                return "图片生成失败：API 返回状态码 " + response.getStatusCode();
            }
        } catch (Exception e) {
            log.error("[ImageGeneration] 图片生成异常: {}", e.getMessage(), e);
            return "图片生成出错：" + e.getMessage();
        }
    }

    /**
     * 重置生图计数器（新对话时调用）
     */
    public void resetCallCount() {
        callCount.remove();
    }

    /**
     * 从 API 响应中提取图片 URL（兼容 images 和 data 两种格式）
     */
    private String extractImageUrl(JSONObject root) {
        JSONArray images = root.getJSONArray("images");
        if (images != null && !images.isEmpty()) {
            return images.getJSONObject(0).getStr("url");
        }
        JSONArray data = root.getJSONArray("data");
        if (data != null && !data.isEmpty()) {
            return data.getJSONObject(0).getStr("url");
        }
        return null;
    }

    /**
     * 下载远程图片到本地 files 目录，返回可访问的相对路径
     */
    private String downloadToLocal(String remoteUrl) {
        try {
            // 下载图片字节
            ResponseEntity<byte[]> imgResponse = restTemplate.exchange(
                    remoteUrl, HttpMethod.GET, null, byte[].class);

            if (!imgResponse.getStatusCode().is2xxSuccessful() || imgResponse.getBody() == null) {
                log.error("[ImageGeneration] 下载远程图片失败: {}", imgResponse.getStatusCode());
                return null;
            }

            byte[] imageBytes = imgResponse.getBody();

            // 根据 Content-Type 确定扩展名
            String extension = ".png";
            MediaType contentType = imgResponse.getHeaders().getContentType();
            if (contentType != null) {
                if (contentType.includes(MediaType.IMAGE_JPEG)) {
                    extension = ".jpg";
                } else if (contentType.toString().contains("webp")) {
                    extension = ".webp";
                }
            }

            // 生成唯一文件名
            String filename = System.currentTimeMillis() + extension;

            // 确保目录存在
            Path saveDir = Paths.get(localSaveDir);
            if (!Files.exists(saveDir)) {
                Files.createDirectories(saveDir);
            }

            // 写入文件
            Path filePath = saveDir.resolve(filename);
            Files.write(filePath, imageBytes);

            log.info("[ImageGeneration] 图片已保存: {}，大小: {}KB", filePath, imageBytes.length / 1024);
            return accessPathPrefix + filename;

        } catch (IOException e) {
            log.error("[ImageGeneration] 保存图片到本地失败: {}", e.getMessage(), e);
            return null;
        } catch (Exception e) {
            log.error("[ImageGeneration] 下载图片异常: {}", e.getMessage(), e);
            return null;
        }
    }
}
