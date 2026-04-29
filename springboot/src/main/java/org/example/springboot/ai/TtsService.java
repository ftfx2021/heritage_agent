package org.example.springboot.ai;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 语音合成服务 - 使用 SiliconFlow CosyVoice2 TTS API
 */
@Slf4j
@Service
public class TtsService {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url}")
    private String baseUrl;

    private static final String TTS_MODEL = "FunAudioLLM/CosyVoice2-0.5B";
    private static final String DEFAULT_VOICE = "FunAudioLLM/CosyVoice2-0.5B:anna";
    private static final int MAX_INPUT_LENGTH = 2000;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * 将文本转换为语音（MP3 格式）
     *
     * @param text  要合成的文本
     * @param voice 音色名称（可选，如 alex/anna/bella/claire/david 等）
     * @return MP3 音频二进制数据
     */
    public byte[] synthesize(String text, String voice) {
        try {
            // 清理文本：去掉 Markdown 标记
            String cleanText = cleanMarkdown(text);

            // 截断过长文本
            if (cleanText.length() > MAX_INPUT_LENGTH) {
                cleanText = cleanText.substring(0, MAX_INPUT_LENGTH) + "……";
            }

            if (cleanText.isBlank()) {
                log.warn("[TTS] 文本为空，跳过合成");
                return new byte[0];
            }

            // 构建音色参数
            String voiceParam = DEFAULT_VOICE;
            if (voice != null && !voice.isBlank()) {
                // 如果只传了短名称如 "alex"，补全为完整格式
                if (!voice.contains("/") && !voice.contains(":")) {
                    voiceParam = TTS_MODEL + ":" + voice;
                } else {
                    voiceParam = voice;
                }
            }

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", TTS_MODEL);
            requestBody.put("input", cleanText);
            requestBody.put("voice", voiceParam);
            requestBody.put("response_format", "mp3");
            requestBody.put("speed", 1.0);
            requestBody.put("stream", false);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            String url = baseUrl + "/v1/audio/speech";
            String bodyJson = new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(bodyJson, headers);

            log.info("[TTS] 合成语音: textLen={}, voice={}", cleanText.length(), voiceParam);

            ResponseEntity<byte[]> response = restTemplate.exchange(url, HttpMethod.POST, entity, byte[].class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("[TTS] 语音合成成功, 音频大小: {}KB", response.getBody().length / 1024);
                return response.getBody();
            } else {
                log.error("[TTS] 语音合成失败: {}", response.getStatusCode());
                return new byte[0];
            }
        } catch (Exception e) {
            log.error("[TTS] 语音合成异常: {}", e.getMessage(), e);
            return new byte[0];
        }
    }

    /**
     * 清理 Markdown 标记，提取纯文本用于语音合成
     */
    private String cleanMarkdown(String text) {
        if (text == null) return "";
        return text
                // 去掉图片标记 ![alt](url)
                .replaceAll("!\\[.*?]\\(.*?\\)", "")
                // 去掉链接，保留文字 [text](url) -> text
                .replaceAll("\\[([^]]*)]\\([^)]*\\)", "$1")
                // 去掉标题标记 ### 
                .replaceAll("#{1,6}\\s*", "")
                // 去掉加粗/斜体 **text** / *text*
                .replaceAll("\\*{1,3}([^*]+)\\*{1,3}", "$1")
                // 去掉代码块
                .replaceAll("```[\\s\\S]*?```", "")
                // 去掉行内代码
                .replaceAll("`([^`]*)`", "$1")
                // 去掉引用标记 >
                .replaceAll("^>\\s*", "")
                // 去掉列表标记 - / * / 1.
                .replaceAll("^[\\-*]\\s+", "")
                .replaceAll("^\\d+\\.\\s+", "")
                // 去掉分隔线
                .replaceAll("^---+$", "")
                // 去掉表格分隔符
                .replaceAll("\\|", " ")
                // 压缩多余空行
                .replaceAll("\n{3,}", "\n\n")
                .trim();
    }
}
