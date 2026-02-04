package com.promptoptimizer.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for template data transfer
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TemplateDTO {

    /**
     * Unique identifier for the template
     */
    @JsonProperty("id")
    private String id;

    /**
     * Human-readable template name
     */
    @JsonProperty("name")
    private String name;

    /**
     * Template content with Mustache-style placeholders
     */
    @JsonProperty("content")
    private String content;

    /**
     * Template type: optimize, iterate, context-optimize
     */
    @JsonProperty("templateType")
    private String templateType;

    /**
     * Template language (en, zh, etc.)
     */
    @JsonProperty("language")
    private String language;

    /**
     * Detailed description of the template
     */
    @JsonProperty("description")
    private String description;
}
