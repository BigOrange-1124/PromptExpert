package com.promptoptimizer.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity representing a prompt optimization template
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Template {

    /**
     * Unique identifier for the template
     */
    private String id;

    /**
     * Human-readable template name
     */
    private String name;

    /**
     * Template content with Mustache-style placeholders
     */
    private String content;

    /**
     * Template type: optimize, iterate, context-optimize
     */
    private String templateType;

    /**
     * Template language (en, zh, etc.)
     */
    private String language;

    /**
     * Detailed description of the template
     */
    private String description;
}
