package com.promptoptimizer.service;

import com.promptoptimizer.model.entity.OptimizationModel;
import com.promptoptimizer.model.entity.PromptRecord;
import com.promptoptimizer.model.entity.Template;
import com.promptoptimizer.model.dto.OptimizationRequest;
import com.promptoptimizer.model.dto.OptimizationResponse;
import com.promptoptimizer.util.TemplateProcessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service for handling prompt optimization logic
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OptimizationService {

    private final AILlmService aiLlmService;
    private final MemoryStorageService storageService;
    private final TemplateProcessor templateProcessor;

    /**
     * Optimize a prompt (non-streaming)
     */
    public OptimizationResponse optimizePrompt(OptimizationRequest request) {
        log.info("Optimizing prompt with model: {}", request.getModelKey());

        try {
            // Validate model
            if (!aiLlmService.isValidModel(request.getModelKey())) {
                return OptimizationResponse.builder()
                        .success(false)
                        .error("Invalid model key: " + request.getModelKey())
                        .build();
            }

            // Get template
            String templateContent = getTemplateContent(request);

            // Build template context
            Map<String, Object> context = buildTemplateContext(request);

            // Process template
            String processedPrompt = templateProcessor.processTemplate(templateContent, context);

            log.debug("Processed prompt length: {}", processedPrompt.length());

            // Get API key from model configuration
            String apiKey = getApiKeyForModel(request.getModelKey());

            // Call AI service
            String optimizedPrompt = aiLlmService.sendMessage(
                    processedPrompt,
                    request.getModelKey(),
                    apiKey
            );

            // Create and save record
            PromptRecord record = createRecord(request, optimizedPrompt);
            storageService.saveRecord(record);

            log.info("Optimization completed successfully: recordId={}", record.getId());

            return OptimizationResponse.builder()
                    .optimizedPrompt(optimizedPrompt)
                    .recordId(record.getId())
                    .version(record.getVersion())
                    .chainId(record.getChainId())
                    .modelKey(record.getModelKey())
                    .templateId(record.getTemplateId())
                    .success(true)
                    .build();

        } catch (Exception e) {
            log.error("Error optimizing prompt", e);
            return OptimizationResponse.builder()
                    .success(false)
                    .error("Optimization failed: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Optimize a prompt with streaming support
     */
    public CompletableFuture<OptimizationResponse> optimizePromptStream(
            OptimizationRequest request,
            java.util.function.Consumer<String> onToken) {

        return CompletableFuture.supplyAsync(() -> {
            log.info("Optimizing prompt with streaming: model={}", request.getModelKey());

            try {
                // Validate model
                if (!aiLlmService.isValidModel(request.getModelKey())) {
                    onToken.accept("[Error: Invalid model key: " + request.getModelKey() + "]");
                    return OptimizationResponse.builder()
                            .success(false)
                            .error("Invalid model key: " + request.getModelKey())
                            .build();
                }

                // Get template
                String templateContent = getTemplateContent(request);

                // Build template context
                Map<String, Object> context = buildTemplateContext(request);

                // Process template
                String processedPrompt = templateProcessor.processTemplate(templateContent, context);

                // Get API key
                String apiKey = getApiKeyForModel(request.getModelKey());

                // Use StringBuilder to collect full response
                StringBuilder fullResponse = new StringBuilder();

                // Call AI service with streaming
                aiLlmService.sendMessageStream(
                        processedPrompt,
                        request.getModelKey(),
                        apiKey,
                        onToken,
                        (completeResponse) -> {
                            if (completeResponse != null) {
                                fullResponse.append(completeResponse);
                            }
                        }
                );

                // Wait a bit for stream to complete
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                String optimizedPrompt = fullResponse.toString();

                // Create and save record
                PromptRecord record = createRecord(request, optimizedPrompt);
                storageService.saveRecord(record);

                log.info("Streaming optimization completed: recordId={}", record.getId());

                return OptimizationResponse.builder()
                        .optimizedPrompt(optimizedPrompt)
                        .recordId(record.getId())
                        .version(record.getVersion())
                        .chainId(record.getChainId())
                        .modelKey(record.getModelKey())
                        .templateId(record.getTemplateId())
                        .success(true)
                        .build();

            } catch (Exception e) {
                log.error("Error in streaming optimization", e);
                onToken.accept("\n[Error: " + e.getMessage() + "]");
                return OptimizationResponse.builder()
                        .success(false)
                        .error("Optimization failed: " + e.getMessage())
                        .build();
            }
        });
    }

    /**
     * Iterate on an existing optimization
     */
    public OptimizationResponse iteratePrompt(OptimizationRequest request) {
        log.info("Iterating on prompt: model={}", request.getModelKey());

        try {
            // Validate request
            if (request.getLastOptimizedPrompt() == null || request.getLastOptimizedPrompt().isEmpty()) {
                return OptimizationResponse.builder()
                        .success(false)
                        .error("Last optimized prompt is required for iteration")
                        .build();
            }

            if (request.getIterateInput() == null || request.getIterateInput().isEmpty()) {
                return OptimizationResponse.builder()
                        .success(false)
                        .error("Iteration input is required")
                        .build();
            }

            // Get iteration template
            Template template = storageService.getTemplate("iterate");
            if (template == null) {
                return OptimizationResponse.builder()
                        .success(false)
                        .error("Iteration template not found")
                        .build();
            }

            // Build context for iteration
            Map<String, Object> context = new HashMap<>();
            context.put("lastOptimizedPrompt", request.getLastOptimizedPrompt());
            context.put("iterateInput", request.getIterateInput());

            // Process template
            String processedPrompt = templateProcessor.processTemplate(template.getContent(), context);

            // Get API key
            String apiKey = getApiKeyForModel(request.getModelKey());

            // Call AI service
            String optimizedPrompt = aiLlmService.sendMessage(
                    processedPrompt,
                    request.getModelKey(),
                    apiKey
            );

            // Get previous record to build version chain
            Integer nextVersion = 1;
            String chainId = UUID.randomUUID().toString();
            String previousId = null;

            if (request.getRecordId() != null) {
                PromptRecord previousRecord = storageService.getRecord(request.getRecordId());
                if (previousRecord != null) {
                    nextVersion = previousRecord.getVersion() + 1;
                    chainId = previousRecord.getChainId();
                    previousId = previousRecord.getId();
                }
            }

            // Create and save record
            PromptRecord record = PromptRecord.builder()
                    .id(UUID.randomUUID().toString())
                    .originalPrompt(request.getLastOptimizedPrompt())
                    .optimizedPrompt(optimizedPrompt)
                    .modelKey(request.getModelKey())
                    .templateId("iterate")
                    .timestamp(LocalDateTime.now())
                    .version(nextVersion)
                    .previousId(previousId)
                    .chainId(chainId)
                    .build();

            storageService.saveRecord(record);

            log.info("Iteration completed: recordId={}, version={}", record.getId(), record.getVersion());

            return OptimizationResponse.builder()
                    .optimizedPrompt(optimizedPrompt)
                    .recordId(record.getId())
                    .version(record.getVersion())
                    .chainId(record.getChainId())
                    .modelKey(record.getModelKey())
                    .templateId(record.getTemplateId())
                    .success(true)
                    .build();

        } catch (Exception e) {
            log.error("Error iterating prompt", e);
            return OptimizationResponse.builder()
                    .success(false)
                    .error("Iteration failed: " + e.getMessage())
                    .build();
        }
    }

    // ==================== Helper Methods ====================

    private String getTemplateContent(OptimizationRequest request) {
        String templateId = request.getTemplateId();

        if (templateId == null || templateId.isEmpty()) {
            // Auto-select template based on optimization mode
            String mode = request.getOptimizationMode();
            if ("system".equalsIgnoreCase(mode)) {
                templateId = "optimize-system";
            } else if ("user".equalsIgnoreCase(mode)) {
                templateId = "optimize-user";
            } else if (request.getConversationContext() != null && !request.getConversationContext().isEmpty()) {
                templateId = "context-optimize";
            } else {
                templateId = "optimize-basic";
            }
        }

        Template template = storageService.getTemplate(templateId);
        if (template == null) {
            throw new IllegalArgumentException("Template not found: " + templateId);
        }

        return template.getContent();
    }

    private Map<String, Object> buildTemplateContext(OptimizationRequest request) {
        Map<String, Object> context = new HashMap<>();
        context.put("originalPrompt", request.getTargetPrompt());

        if (request.getOptimizationMode() != null) {
            context.put("optimizationMode", request.getOptimizationMode());
        }

        if (request.getConversationContext() != null) {
            context.put("conversationContext", request.getConversationContext());
        }

        if (request.getLastOptimizedPrompt() != null) {
            context.put("lastOptimizedPrompt", request.getLastOptimizedPrompt());
        }

        if (request.getIterateInput() != null) {
            context.put("iterateInput", request.getIterateInput());
        }

        return context;
    }

    private String getApiKeyForModel(String modelKey) {
        OptimizationModel model = storageService.getModelByKey(modelKey);
        return model != null ? model.getApiKey() : null;
    }

    private PromptRecord createRecord(OptimizationRequest request, String optimizedPrompt) {
        return PromptRecord.builder()
                .id(UUID.randomUUID().toString())
                .originalPrompt(request.getTargetPrompt())
                .optimizedPrompt(optimizedPrompt)
                .modelKey(request.getModelKey())
                .templateId(request.getTemplateId())
                .timestamp(LocalDateTime.now())
                .version(1)
                .previousId(null)
                .chainId(UUID.randomUUID().toString())
                .build();
    }
}
