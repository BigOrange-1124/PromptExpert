package com.promptoptimizer.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Template processor for Mustache-style variable substitution
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@Component
public class TemplateProcessor {

    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{(\\w+)}}");

    /**
     * Process template by replacing Mustache-style variables with actual values
     *
     * @param templateContent The template content with {{variable}} placeholders
     * @param context Map of variable names to values
     * @return Processed content with variables replaced
     */
    public String processTemplate(String templateContent, Map<String, Object> context) {
        if (templateContent == null || templateContent.isEmpty()) {
            return templateContent;
        }

        if (context == null || context.isEmpty()) {
            log.debug("No context provided for template processing");
            return templateContent;
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(templateContent);
        StringBuffer result = new StringBuffer();

        while (matcher.find()) {
            String variableName = matcher.group(1);
            Object value = context.get(variableName);

            String replacement;
            if (value != null) {
                replacement = value.toString();
                log.debug("Replacing variable {} with value of length {}",
                         variableName, replacement.length());
            } else {
                replacement = "";
                log.debug("Variable {} not found in context, replacing with empty string",
                         variableName);
            }

            matcher.appendReplacement(result, Matcher.quoteReplacement(replacement));
        }

        matcher.appendTail(result);
        return result.toString();
    }

    /**
     * Format conversation messages as text for context-aware optimization
     *
     * @param messages List of conversation messages with role and content
     * @return Formatted text representation
     */
    public String formatConversationAsText(String conversationContext) {
        if (conversationContext == null || conversationContext.isEmpty()) {
            return "No previous conversation context available.";
        }

        // If it's already formatted, return as-is
        if (conversationContext.contains("User:") || conversationContext.contains("Assistant:")) {
            return conversationContext;
        }

        // Otherwise, just return the context as-is
        return conversationContext;
    }

    /**
     * Format tool definitions as text for prompt optimization
     *
     * @param toolsDefinition JSON string of tool definitions
     * @return Formatted text representation
     */
    public String formatToolsAsText(String toolsDefinition) {
        if (toolsDefinition == null || toolsDefinition.isEmpty()) {
            return "No tools defined.";
        }

        // If it's already formatted or not JSON, return as-is
        if (!toolsDefinition.trim().startsWith("{") && !toolsDefinition.trim().startsWith("[")) {
            return toolsDefinition;
        }

        // For JSON, we'd need to parse and format properly
        // For now, return as-is
        return toolsDefinition;
    }

    /**
     * Extract variable names from template
     *
     * @param templateContent The template content
     * @return Set of variable names found in template
     */
    public java.util.Set<String> extractVariables(String templateContent) {
        java.util.Set<String> variables = new java.util.HashSet<>();
        if (templateContent == null || templateContent.isEmpty()) {
            return variables;
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(templateContent);
        while (matcher.find()) {
            variables.add(matcher.group(1));
        }

        return variables;
    }

    /**
     * Validate that all required variables are present in context
     *
     * @param templateContent The template content
     * @param context The context map
     * @return true if all required variables have values, false otherwise
     */
    public boolean validateTemplate(String templateContent, Map<String, Object> context) {
        java.util.Set<String> requiredVariables = extractVariables(templateContent);

        if (requiredVariables.isEmpty()) {
            return true;
        }

        if (context == null) {
            return false;
        }

        for (String variable : requiredVariables) {
            if (!context.containsKey(variable) || context.get(variable) == null) {
                log.warn("Missing required variable: {}", variable);
                return false;
            }
        }

        return true;
    }
}
