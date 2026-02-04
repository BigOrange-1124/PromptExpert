package com.promptoptimizer.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing an AI model configuration for optimization
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptimizationModel {

    /**
     * Unique identifier for the model configuration
     */
    private String id;

    /**
     * Human-readable model name
     */
    private String name;

    /**
     * Provider identifier (openai, anthropic, google)
     */
    private String providerId;

    /**
     * API key for accessing the model
     */
    private String apiKey;

    /**
     * Base URL for API requests
     */
    private String baseUrl;

    /**
     * Whether this model is enabled for use
     */
    private Boolean enabled;

    /**
     * Model key (e.g., "gpt-4", "claude-3-opus-20240229")
     */
    private String modelKey;
}
