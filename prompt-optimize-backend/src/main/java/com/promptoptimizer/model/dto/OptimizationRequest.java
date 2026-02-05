package com.promptoptimizer.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for prompt optimization
 *
 * @author Claude Code
 * @version 3.0.0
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

}
