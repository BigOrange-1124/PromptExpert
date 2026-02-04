package com.promptoptimizer.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for prompt optimization
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OptimizationResponse {

    /**
     * The optimized prompt text
     */
    @JsonProperty("optimizedPrompt")
    private String optimizedPrompt;

    /**
     * The record ID for this optimization
     */
    @JsonProperty("recordId")
    private String recordId;

    /**
     * Version number of this optimization
     */
    @JsonProperty("version")
    private Integer version;

    /**
     * Chain ID for version tracking
     */
    @JsonProperty("chainId")
    private String chainId;

    /**
     * Model key used for optimization
     */
    @JsonProperty("modelKey")
    private String modelKey;

    /**
     * Template ID used for optimization
     */
    @JsonProperty("templateId")
    private String templateId;

    /**
     * Whether the optimization was successful
     */
    @JsonProperty("success")
    private Boolean success;

    /**
     * Error message if optimization failed
     */
    @JsonProperty("error")
    private String error;
}
