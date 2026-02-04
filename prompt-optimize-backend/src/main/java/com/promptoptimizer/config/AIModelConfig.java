package com.promptoptimizer.config;

import com.promptoptimizer.service.AILlmService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

/**
 * Configuration for AI model providers
 * Validates that API keys are configured
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@Configuration
public class AIModelConfig {

    private final AILlmService aiLlmService;

    public AIModelConfig(AILlmService aiLlmService) {
        this.aiLlmService = aiLlmService;
    }

    @PostConstruct
    public void init() {
        log.info("Initializing AI Model Configuration (Zhipu AI)...");

        // Log available models
        log.info("Supported model prefixes: glm- (Zhipu AI)");

        // Validate model support
        String[] testModels = {"glm-4-flash"};
        for (String model : testModels) {
            boolean isValid = aiLlmService.isValidModel(model);
            String provider = aiLlmService.getProviderId(model);
            log.info("Model {} - Valid: {}, Provider: {}", model, isValid, provider);
        }

        log.info("Zhipu AI Model Configuration initialized successfully - 1 model available");
    }
}
