package com.mockmate.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mockmate.config.AppConfig;
import com.mockmate.config.AppConfigService;
import com.mockmate.llm.dto.ChatRequest;
import com.mockmate.llm.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class LlmService {

    private final AppConfigService appConfigService;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public ChatResponse chat(ChatRequest request) {
        AppConfig config = appConfigService.getActiveConfig();

        String baseUrl = config.getBaseUrl() != null ? config.getBaseUrl() : "https://api.openai.com/v1";
        String model = request.getModel() != null ? request.getModel() :
                config.getModelName() != null ? config.getModelName() : "gpt-4o-mini";

        if (request.getModel() == null) {
            request.setModel(model);
        }

        try {
            String body = objectMapper.writeValueAsString(request);
            HttpRequest httpRequest = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/chat/completions"))
                    .header("Authorization", "Bearer " + config.getApiKeyValue())
                    .header("Content-Type", "application/json")
                    .timeout(Duration.ofSeconds(120))
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                log.error("LLM API error: status={}, body={}", response.statusCode(), response.body());
                throw new RuntimeException("AI 服务调用失败，请检查 API Key 和网络连接");
            }

            return objectMapper.readValue(response.body(), ChatResponse.class);
        } catch (java.io.IOException e) {
            log.error("LLM network error: {}", e.getMessage());
            throw new RuntimeException("调用 AI 服务网络错误: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("调用 AI 服务被中断");
        }
    }

    public String extractContent(ChatResponse response) {
        if (response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new RuntimeException("AI 返回了空响应");
        }
        return response.getChoices().get(0).getMessage().getContent();
    }
}
