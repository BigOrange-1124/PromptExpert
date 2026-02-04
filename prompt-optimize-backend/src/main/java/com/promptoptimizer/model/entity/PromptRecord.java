package com.promptoptimizer.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entity representing a prompt optimization record with version tracking
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PromptRecord {

    /**
     * Unique identifier for this record
     */
    private String id;

    /**
     * Original prompt text before optimization
     */
    private String originalPrompt;

    /**
     * Optimized prompt text
     */
    private String optimizedPrompt;

    /**
     * Model key used for optimization (e.g., "gpt-4", "claude-3-opus")
     */
    private String modelKey;

    /**
     * Template ID used for optimization
     */
    private String templateId;

    /**
     * Timestamp when the optimization was created
     */
    private LocalDateTime timestamp;

    /**
     * Version number in the optimization chain
     */
    private Integer version;

    /**
     * ID of the previous version (null for initial version)
     */
    private String previousId;

    /**
     * Chain ID grouping all versions of the same prompt optimization
     */
    private String chainId;
}
