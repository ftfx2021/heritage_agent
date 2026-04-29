package org.example.springboot.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class VisionService {

    public record VisionAnalysisResult(boolean success, String content, String errorMessage) {}

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    @Value("${ai-vision.model}")
    private String visionModel;

    @Value("${ai-vision.max-tokens}")
    private int maxTokens;

    @Value("${ai-vision.temperature}")
    private double temperature;

    @Value("${ai-vision.detail}")
    private String detail;

    @Value("${ai-vision.max-image-pixels}")
    private int maxImagePixels;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final RestTemplate restTemplate;

    public VisionService(@Value("${ai-vision.connect-timeout}") int connectTimeout,
                         @Value("${ai-vision.read-timeout}") int readTimeout) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeout);
        factory.setReadTimeout(readTimeout);
        this.restTemplate = new RestTemplate(factory);
    }

    public String analyzeImage(MultipartFile imageFile, String userPrompt) {
        VisionAnalysisResult result = analyzeImageWithStatus(imageFile, userPrompt);
        return result.success() ? result.content() : result.errorMessage();
    }

    public VisionAnalysisResult analyzeImageWithStatus(MultipartFile imageFile, String userPrompt) {
        try {
            byte[] imageBytes = compressImage(imageFile);
            String base64Image = Base64.getEncoder().encodeToString(imageBytes);
            String dataUrl = "data:image/jpeg;base64," + base64Image;

            log.info("[VisionService] 原始图片大小: {}KB, 压缩后: {}KB", imageFile.getSize() / 1024, imageBytes.length / 1024);

            String textPrompt = """
                    请分析这张图片，并输出：
                    1) 主要内容描述（主体、场景、可见文字）
                    2) 是否与中国非遗相关（是/否）
                    3) 判断依据（最多3条）
                    """;
            if (userPrompt != null && !userPrompt.isBlank()) {
                textPrompt = userPrompt + "\n\n请结合图片内容回答，并补充是否与中国非遗相关及依据。";
            }

            Map<String, Object> requestBody = Map.of(
                    "model", visionModel,
                    "messages", List.of(Map.of(
                            "role", "user",
                            "content", List.of(
                                    Map.of("type", "image_url", "image_url", Map.of("url", dataUrl, "detail", detail)),
                                    Map.of("type", "text", "text", textPrompt)
                            )
                    )),
                    "max_tokens", maxTokens,
                    "temperature", temperature
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String url = baseUrl + "/v1/chat/completions";
            String requestJson = OBJECT_MAPPER.writeValueAsString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

            log.info("[VisionService] 调用视觉模型: {}, 请求体大小: {}KB", visionModel, requestJson.length() / 1024);
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = OBJECT_MAPPER.readTree(response.getBody());
                String content = root.path("choices").path(0).path("message").path("content").asText("");
                if (content == null || content.isBlank()) {
                    return new VisionAnalysisResult(false, null, "图片分析失败：模型返回为空");
                }
                log.info("[VisionService] 图片分析完成，描述长度: {}", content.length());
                return new VisionAnalysisResult(true, content, null);
            }

            log.error("[VisionService] 视觉模型调用失败: status={}, body={}", response.getStatusCode(), response.getBody());
            return new VisionAnalysisResult(false, null, "图片分析失败，请稍后重试。");
        } catch (Exception e) {
            log.error("[VisionService] 图片分析异常: {}", e.getMessage(), e);
            return new VisionAnalysisResult(false, null, "图片分析出错: " + e.getMessage());
        }
    }

    private byte[] compressImage(MultipartFile imageFile) throws Exception {
        byte[] originalBytes = imageFile.getBytes();

        if (originalBytes.length < 500 * 1024) {
            return originalBytes;
        }

        BufferedImage originalImage = ImageIO.read(new ByteArrayInputStream(originalBytes));
        if (originalImage == null) {
            log.warn("[VisionService] 无法解析图片，使用原始字节");
            return originalBytes;
        }

        int width = originalImage.getWidth();
        int height = originalImage.getHeight();
        long totalPixels = (long) width * height;

        if (totalPixels > maxImagePixels) {
            double scale = Math.sqrt((double) maxImagePixels / totalPixels);
            int newWidth = Math.max(1, (int) (width * scale));
            int newHeight = Math.max(1, (int) (height * scale));

            BufferedImage resized = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = resized.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g.dispose();

            originalImage = resized;
            log.info("[VisionService] 图片缩放: {}x{} -> {}x{}", width, height, newWidth, newHeight);
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(originalImage, "jpg", baos);
        return baos.toByteArray();
    }
}
