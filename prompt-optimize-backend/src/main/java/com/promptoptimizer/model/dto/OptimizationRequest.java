package com.promptoptimizer.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for prompt optimization
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptimizationRequest {

    /**
     * The target prompt text to optimize
     */
    @NotBlank(message = "Target prompt is required")
    @JsonProperty("targetPrompt")
    private String targetPrompt;

    /**
     * Model key to use for optimization (e.g., "gpt-4", "claude-3-opus")
     */
    @NotBlank(message = "Model key is required")
    @JsonProperty("modelKey")
    private String modelKey;

    /**
     * Optional template ID to use for optimization
     */
    @JsonProperty("templateId")
    private String templateId;

    /**
     * Optimization mode: system or user
     */
    @JsonProperty("optimizationMode")
    private String optimizationMode;

    /**
     * Optional conversation context for context-aware optimization
     */
    @JsonProperty("conversationContext")
    private String conversationContext;

    /**
     * Optional iteration input for iterative optimization
     */
    @JsonProperty("iterateInput")
    private String iterateInput;

    /**
     * Optional last optimized prompt for iteration
     */
    @JsonProperty("lastOptimizedPrompt")
    private String lastOptimizedPrompt;

    /**
     * Optional record ID for iteration
     */
    @JsonProperty("recordId")
    private String recordId;
}
