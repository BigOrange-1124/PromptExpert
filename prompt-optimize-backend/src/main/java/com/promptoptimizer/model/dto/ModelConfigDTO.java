package com.promptoptimizer.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for model configuration transfer
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModelConfigDTO {

    /**
     * Unique identifier for the model configuration
     */
    @JsonProperty("id")
    private String id;

    /**
     * Human-readable model name
     */
    @JsonProperty("name")
    private String name;

    /**
     * Provider identifier (openai, anthropic, google)
     */
    @JsonProperty("providerId")
    private String providerId;

    /**
     * Model key (e.g., "gpt-4", "claude-3-opus-20240229")
     */
    @JsonProperty("modelKey")
    private String modelKey;

    /**
     * Whether this model is enabled for use
     */
    @JsonProperty("enabled")
    private Boolean enabled;

    /**
     * Base URL for API requests (without API key)
     */
    @JsonProperty("baseUrl")
    private String baseUrl;

    /**
     * API key for the model (optional, for configuration only)
     */
    @JsonProperty("apiKey")
    private String apiKey;
}
