package com.fitness.api.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek 对话模型封装（OpenAI 兼容接口）。
 * 只在后端调用，API Key 不下发到前端；调用失败由上层降级到规则推荐。
 */
@Service
public class DeepSeekService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final String baseUrl;
    private final String model;
    private final String apiKey;
    private final int maxTokens;
    private final double temperature;

    public DeepSeekService(RestTemplateBuilder builder,
                           @Value("${deepseek.base-url}") String baseUrl,
                           @Value("${deepseek.model}") String model,
                           @Value("${deepseek.api-key}") String apiKey,
                           @Value("${deepseek.max-tokens:512}") int maxTokens,
                           @Value("${deepseek.temperature:0.7}") double temperature,
                           @Value("${deepseek.timeout-seconds:20}") int timeoutSeconds) {
        this.restTemplate = builder
                .setConnectTimeout(Duration.ofSeconds(timeoutSeconds))
                .setReadTimeout(Duration.ofSeconds(timeoutSeconds))
                .build();
        this.baseUrl = baseUrl;
        this.model = model;
        this.apiKey = apiKey;
        this.maxTokens = maxTokens;
        this.temperature = temperature;
    }

    /** 是否已配置可用的 API Key */
    public boolean enabled() {
        return apiKey != null && !apiKey.isBlank();
    }

    /**
     * 发送一段对话，返回模型纯文本回复。
     * 未配置 Key、网络失败、返回结构异常时抛出异常，由调用方降级。
     */
    public String chat(String systemPrompt, String userPrompt) {
        if (!enabled()) {
            throw new IllegalStateException("DeepSeek API Key 未配置");
        }

        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "max_tokens", maxTokens,
                "temperature", temperature,
                "stream", false
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);
        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        ResponseEntity<String> resp = restTemplate.exchange(
                baseUrl + "/chat/completions",
                HttpMethod.POST, entity, String.class);

        JsonNode root;
        try {
            root = objectMapper.readTree(resp.getBody());
        } catch (Exception e) {
            throw new IllegalStateException("解析 DeepSeek 响应失败", e);
        }

        JsonNode choice = root.path("choices").get(0);
        String content = choice.path("message").path("content").asText(null);
        if (content == null || content.isBlank()) {
            String err = root.path("error").path("message").asText("未知错误");
            throw new IllegalStateException("DeepSeek 返回内容为空：" + err);
        }
        return content;
    }
}
