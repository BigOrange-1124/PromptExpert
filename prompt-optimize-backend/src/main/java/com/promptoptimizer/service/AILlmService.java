package com.promptoptimizer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import okio.BufferedSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * AI LLM service for integrating with Zhipu AI (智谱)
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@Service
public class AILlmService {

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    @Value("${ai.zhipu.api-key}")
    private String zhipuApiKey;

    @Value("${ai.zhipu.base-url:https://open.bigmodel.cn/api/paas/v4}")
    private String zhipuBaseUrl;

    public AILlmService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Send a message to the AI model (non-streaming)
     *
     * @param prompt The prompt to send
     * @param modelKey The model key (e.g., "glm-4-flash")
     * @param apiKey Optional override API key
     * @return The AI response
     */
    public String sendMessage(String prompt, String modelKey, String apiKey) {
        log.info("Sending message to model: {}", modelKey);

        try {
            if (modelKey.startsWith("glm-")) {
                return callZhipu(prompt, modelKey);
            } else {
                throw new IllegalArgumentException("Unsupported model: " + modelKey);
            }
        } catch (Exception e) {
            log.error("Error calling AI model: {}", modelKey, e);
            throw new RuntimeException("Failed to call AI model: " + e.getMessage(), e);
        }
    }

    /**
     * Send a message with streaming support
     *
     * @param prompt The prompt to send
     * @param modelKey The model key
     * @param apiKey Optional override API key
     * @param onToken Callback for each received token
     * @param onComplete Callback when stream completes
     */
    public void sendMessageStream(String prompt, String modelKey, String apiKey,
                                   Consumer<String> onToken, Consumer<String> onComplete) {
        log.info("Sending stream message to model: {}", modelKey);

        try {
            if (modelKey.startsWith("glm-")) {
                callZhipuStream(prompt, modelKey, onToken, onComplete);
            } else {
                throw new IllegalArgumentException("Unsupported model: " + modelKey);
            }
        } catch (Exception e) {
            log.error("Error calling AI model stream: {}", modelKey, e);
            onToken.accept("\n\n[Error: " + e.getMessage() + "]");
            onComplete.accept(null);
        }
    }

    // ==================== Zhipu AI Integration ====================

    private String callZhipu(String prompt, String model) throws IOException {
        if (zhipuApiKey == null || zhipuApiKey.isEmpty()) {
            throw new IllegalArgumentException("Zhipu AI API key not configured");
        }

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", model);
        requestBody.set("messages", createMessagesArray(prompt));
        requestBody.put("temperature", 0.7);
        requestBody.put("stream", false);

        Request request = new Request.Builder()
                .url(zhipuBaseUrl + "/chat/completions")
                .addHeader("Authorization", "Bearer " + zhipuApiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(requestBody.toString(), MediaType.parse("application/json")))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                throw new IOException("Zhipu AI API error: " + response.code() + " " + errorBody);
            }

            String responseBody = response.body().string();
            JsonNode jsonResponse = objectMapper.readTree(responseBody);

            // 智谱 AI 响应格式
            JsonNode choices = jsonResponse.path("choices");
            if (choices != null && choices.isArray() && choices.size() > 0) {
                return choices.get(0).path("message").path("content").asText();
            }

            throw new IOException("Invalid response format from Zhipu AI");
        }
    }

    private void callZhipuStream(String prompt, String model,
                                    Consumer<String> onToken,
                                    Consumer<String> onComplete) throws IOException {
        if (zhipuApiKey == null || zhipuApiKey.isEmpty()) {
            throw new IllegalArgumentException("Zhipu AI API key not configured");
        }

        ObjectNode requestBody = objectMapper.createObjectNode();
        requestBody.put("model", model);
        requestBody.set("messages", createMessagesArray(prompt));
        requestBody.put("temperature", 0.7);
        requestBody.put("stream", true);

        Request request = new Request.Builder()
                .url(zhipuBaseUrl + "/chat/completions")
                .addHeader("Authorization", "Bearer " + zhipuApiKey)
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(requestBody.toString(), MediaType.parse("application/json")))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "Unknown error";
                throw new IOException("Zhipu AI API error: " + response.code() + " " + errorBody);
            }

            BufferedSource source = response.body().source();
            StringBuilder fullResponse = new StringBuilder();

            while (!source.exhausted()) {
                String line = source.readUtf8Line();
                if (line == null) break;

                if (line.startsWith("data:")) {
                    String data = line.substring(5).trim();

                    if ("[DONE]".equals(data)) {
                        break;
                    }

                    try {
                        JsonNode json = objectMapper.readTree(data);
                        JsonNode delta = json.path("choices");
                        if (delta.isArray() && delta.size() > 0) {
                            String content = delta.get(0).path("delta").path("content").asText();
                            if (!content.isEmpty()) {
                                onToken.accept(content);
                                fullResponse.append(content);
                            }
                        }
                    } catch (Exception e) {
                        log.debug("Error parsing stream data: {}", data, e);
                    }
                }
            }

            onComplete.accept(fullResponse.toString());
        }
    }

    // ==================== Helper Methods ====================

    private ArrayNode createMessagesArray(String prompt) {
        ArrayNode messages = objectMapper.createArrayNode();
        ObjectNode message = messages.addObject();
        message.put("role", "user");
        message.put("content", prompt);
        return messages;
    }

    /**
     * Check if a model key is valid and supported
     *
     * @param modelKey The model key to check
     * @return true if valid, false otherwise
     */
    public boolean isValidModel(String modelKey) {
        if (modelKey == null || modelKey.isEmpty()) {
            return false;
        }

        return modelKey.startsWith("glm-");
    }

    /**
     * Get the provider ID for a given model key
     *
     * @param modelKey The model key
     * @return Provider ID (zhipu)
     */
    public String getProviderId(String modelKey) {
        if (modelKey.startsWith("glm-")) {
            return "zhipu";
        }
        return "unknown";
    }
}
