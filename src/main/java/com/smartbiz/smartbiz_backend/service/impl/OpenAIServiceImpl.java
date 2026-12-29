package com.smartbiz.smartbiz_backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartbiz.smartbiz_backend.exception.ExternalServiceException;
import com.smartbiz.smartbiz_backend.service.OpenAIService;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class OpenAIServiceImpl implements OpenAIService {

    private static final String CHAT_URL = "https://api.openai.com/v1/chat/completions";
    private static final int MAX_TOKENS = 1000;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build();

    @Value("${app.openai.api-key}")
    private String apiKey;

    @Value("${app.openai.model}")
    private String model;

    @Override
    public String complete(String systemPrompt, String userMessage) {
        try (Response response = client.newCall(buildRequest(systemPrompt, userMessage)).execute()) {
            String body = response.body() != null ? response.body().string() : "";
            if (!response.isSuccessful()) {
                log.warn("OpenAI returned {}: {}", response.code(), body);
                throw new ExternalServiceException(response.code() == 401
                        ? "The AI service rejected the API key. Check app.openai.api-key."
                        : "The AI service returned an error (" + response.code() + "). Please try again.");
            }
            return objectMapper.readTree(body).at("/choices/0/message/content").asText("No response generated.");
        } catch (IOException e) {
            log.warn("OpenAI request failed", e);
            throw new ExternalServiceException("The AI service could not be reached. Please try again.");
        }
    }

    private Request buildRequest(String systemPrompt, String userMessage) throws IOException {
        String json = objectMapper.writeValueAsString(Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userMessage)),
                "max_tokens", MAX_TOKENS));
        return new Request.Builder()
                .url(CHAT_URL)
                .addHeader("Authorization", "Bearer " + apiKey)
                .post(RequestBody.create(json, MediaType.parse("application/json")))
                .build();
    }
}
