package com.promptoptimizer.service;

import com.promptoptimizer.model.entity.OptimizationModel;
import com.promptoptimizer.model.entity.PromptRecord;
import com.promptoptimizer.model.entity.Template;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * In-memory storage service using ConcurrentHashMap for thread-safe operations
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@Service
public class MemoryStorageService {

    // Thread-safe in-memory storage
    private final Map<String, PromptRecord> records = new ConcurrentHashMap<>();
    private final Map<String, OptimizationModel> models = new ConcurrentHashMap<>();
    private final Map<String, Template> templates = new ConcurrentHashMap<>();
    private final Map<String, List<PromptRecord>> versionChains = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        log.info("Initializing MemoryStorageService...");
        loadDefaultTemplates();
        loadDefaultModels();
        log.info("MemoryStorageService initialized with {} template and {} model",
                 templates.size(), models.size());
    }

    /**
     * Load default optimization templates
     */
    private void loadDefaultTemplates() {
        // Basic optimization template
        Template basicTemplate = Template.builder()
                .id("optimize-basic")
                .name("Basic Optimization")
                .templateType("optimize")
                .language("en")
                .description("Basic prompt optimization template")
                .content(getBasicOptimizationTemplate())
                .build();

        // System prompt template
        Template systemTemplate = Template.builder()
                .id("optimize-system")
                .name("System Prompt Optimization")
                .templateType("optimize")
                .language("en")
                .description("Specialized template for optimizing system prompts")
                .content(getSystemOptimizationTemplate())
                .build();

        // User prompt template
        Template userTemplate = Template.builder()
                .id("optimize-user")
                .name("User Prompt Optimization")
                .templateType("optimize")
                .language("en")
                .description("Specialized template for optimizing user-facing prompts")
                .content(getUserOptimizationTemplate())
                .build();

        // Iteration template
        Template iterateTemplate = Template.builder()
                .id("iterate")
                .name("Iterative Optimization")
                .templateType("iterate")
                .language("en")
                .description("Template for iterative prompt refinement")
                .content(getIterationTemplate())
                .build();

        // Context-aware template
        Template contextTemplate = Template.builder()
                .id("context-optimize")
                .name("Context-Aware Optimization")
                .templateType("context-optimize")
                .language("en")
                .description("Template for optimization with conversation context")
                .content(getContextOptimizationTemplate())
                .build();

        templates.put(basicTemplate.getId(), basicTemplate);
        templates.put(systemTemplate.getId(), systemTemplate);
        templates.put(userTemplate.getId(), userTemplate);
        templates.put(iterateTemplate.getId(), iterateTemplate);
        templates.put(contextTemplate.getId(), contextTemplate);
    }

    /**
     * Load default AI models from configuration
     * 智谱 AI 模型配置 - 只保留 glm-4.7-flash
     */
    private void loadDefaultModels() {
        // 智谱 AI GLM-4.7-Flash (唯一模型)
        OptimizationModel glm47Flash = OptimizationModel.builder()
                .id("glm-4-7-flash-model")
                .name("GLM-4.7-Flash")
                .providerId("zhipu")
                .modelKey("glm-4-flash")
                .baseUrl("https://open.bigmodel.cn/api/paas/v4")
                .enabled(true)
                .build();

        models.put(glm47Flash.getId(), glm47Flash);
    }

    // ==================== Record Operations ====================

    public PromptRecord saveRecord(PromptRecord record) {
        if (record.getId() == null) {
            record.setId(UUID.randomUUID().toString());
        }
        if (record.getTimestamp() == null) {
            record.setTimestamp(LocalDateTime.now());
        }

        records.put(record.getId(), record);

        // Update version chain
        if (record.getChainId() != null) {
            versionChains.computeIfAbsent(record.getChainId(), k -> new ArrayList<>())
                         .add(record);
        }

        log.debug("Saved record: id={}, chainId={}, version={}",
                  record.getId(), record.getChainId(), record.getVersion());
        return record;
    }

    public PromptRecord getRecord(String id) {
        return records.get(id);
    }

    public List<PromptRecord> getAllRecords() {
        return new ArrayList<>(records.values());
    }

    public List<PromptRecord> getChain(String chainId) {
        return versionChains.getOrDefault(chainId, new ArrayList<>())
                .stream()
                .sorted(Comparator.comparing(PromptRecord::getVersion))
                .collect(Collectors.toList());
    }

    public void deleteRecord(String id) {
        PromptRecord record = records.remove(id);
        if (record != null && record.getChainId() != null) {
            List<PromptRecord> chain = versionChains.get(record.getChainId());
            if (chain != null) {
                chain.removeIf(r -> r.getId().equals(id));
                if (chain.isEmpty()) {
                    versionChains.remove(record.getChainId());
                }
            }
        }
        log.debug("Deleted record: id={}", id);
    }

    // ==================== Model Operations ====================

    public OptimizationModel saveModel(OptimizationModel model) {
        if (model.getId() == null) {
            model.setId(UUID.randomUUID().toString());
        }
        models.put(model.getId(), model);
        log.debug("Saved model: id={}, name={}", model.getId(), model.getName());
        return model;
    }

    public OptimizationModel getModel(String id) {
        return models.get(id);
    }

    public List<OptimizationModel> getAllModels() {
        return new ArrayList<>(models.values());
    }

    public OptimizationModel getModelByKey(String modelKey) {
        return models.values().stream()
                .filter(m -> modelKey.equals(m.getModelKey()))
                .findFirst()
                .orElse(null);
    }

    public void deleteModel(String id) {
        models.remove(id);
        log.debug("Deleted model: id={}", id);
    }

    // ==================== Template Operations ====================

    public Template saveTemplate(Template template) {
        if (template.getId() == null) {
            template.setId(UUID.randomUUID().toString());
        }
        templates.put(template.getId(), template);
        log.debug("Saved template: id={}, name={}", template.getId(), template.getName());
        return template;
    }

    public Template getTemplate(String id) {
        return templates.get(id);
    }

    public List<Template> getAllTemplates() {
        return new ArrayList<>(templates.values());
    }

    public List<Template> getTemplatesByType(String type) {
        return templates.values().stream()
                .filter(t -> type.equals(t.getTemplateType()))
                .collect(Collectors.toList());
    }

    public void deleteTemplate(String id) {
        templates.remove(id);
        log.debug("Deleted template: id={}", id);
    }

    // ==================== Template Content Methods ====================

    private String getBasicOptimizationTemplate() {
        return "You are a professional prompt optimization expert.\n" +
                "\n" +
                "## Original Prompt\n" +
                "{{originalPrompt}}\n" +
                "\n" +
                "## Task\n" +
                "Analyze and optimize the above prompt to make it clearer, more accurate, and effective. Consider:\n" +
                "- Clarity and specificity\n" +
                "- Structure and organization\n" +
                "- Completeness of instructions\n" +
                "- Potential ambiguities or improvements\n" +
                "\n" +
                "## Output Format\n" +
                "Output only the optimized prompt without additional explanation or meta-commentary.";
    }

    private String getSystemOptimizationTemplate() {
        return "You are an expert in system prompt engineering for AI assistants.\n" +
                "\n" +
                "## Original System Prompt\n" +
                "{{originalPrompt}}\n" +
                "\n" +
                "## Task\n" +
                "Optimize this system prompt to:\n" +
                "- Establish clear role and behavioral guidelines\n" +
                "- Define response format and style expectations\n" +
                "- Set appropriate boundaries and constraints\n" +
                "- Include relevant context or knowledge areas\n" +
                "- Ensure clarity and reduce ambiguity\n" +
                "\n" +
                "## Considerations\n" +
                "- System prompts should be concise yet comprehensive\n" +
                "- Use clear directives (must, should, avoid)\n" +
                "- Include examples if helpful\n" +
                "- Define output format requirements\n" +
                "\n" +
                "## Output Format\n" +
                "Output only the optimized system prompt without additional explanation.";
    }

    private String getUserOptimizationTemplate() {
        return "You are an expert in crafting effective user prompts for AI interactions.\n" +
                "\n" +
                "## Original User Prompt\n" +
                "{{originalPrompt}}\n" +
                "\n" +
                "## Task\n" +
                "Optimize this user prompt to:\n" +
                "- Clearly state the request or question\n" +
                "- Provide necessary context and background\n" +
                "- Specify desired output format\n" +
                "- Include relevant constraints or preferences\n" +
                "- Structure for maximum clarity\n" +
                "\n" +
                "## Considerations\n" +
                "- Be specific and detailed\n" +
                "- Use clear, unambiguous language\n" +
                "- Include examples if helpful\n" +
                "- Define success criteria\n" +
                "\n" +
                "## Output Format\n" +
                "Output only the optimized user prompt without additional explanation.";
    }

    private String getIterationTemplate() {
        return "You are a prompt refinement specialist.\n" +
                "\n" +
                "## Previously Optimized Prompt\n" +
                "{{lastOptimizedPrompt}}\n" +
                "\n" +
                "## Iteration Request\n" +
                "{{iterateInput}}\n" +
                "\n" +
                "## Task\n" +
                "Refine and improve the previously optimized prompt based on the iteration request. Maintain the core intent while incorporating the requested changes.\n" +
                "\n" +
                "## Output Format\n" +
                "Output only the refined prompt without additional explanation.";
    }

    private String getContextOptimizationTemplate() {
        return "You are an expert in context-aware prompt optimization.\n" +
                "\n" +
                "## Original Prompt\n" +
                "{{originalPrompt}}\n" +
                "\n" +
                "## Conversation Context\n" +
                "{{conversationContext}}\n" +
                "\n" +
                "## Task\n" +
                "Optimize the prompt considering the conversation context. Ensure the prompt:\n" +
                "- References relevant context appropriately\n" +
                "- Maintains conversation flow\n" +
                "- Avoids unnecessary repetition\n" +
                "- Incorporates learned preferences if any\n" +
                "\n" +
                "## Output Format\n" +
                "Output only the optimized prompt without additional explanation.";
    }
}
