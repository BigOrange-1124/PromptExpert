package com.promptoptimizer.controller;

import com.promptoptimizer.model.dto.TemplateDTO;
import com.promptoptimizer.model.entity.Template;
import com.promptoptimizer.service.MemoryStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for template management
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/templates")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class TemplateController {

    private final MemoryStorageService storageService;

    /**
     * Get all templates
     *
     * GET /api/templates
     */
    @GetMapping
    public ResponseEntity<List<TemplateDTO>> getAllTemplates() {
        log.info("Fetching all templates");

        List<Template> templates = storageService.getAllTemplates();
        List<TemplateDTO> templateDTOs = templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(templateDTOs);
    }

    /**
     * Get a specific template by ID
     *
     * GET /api/templates/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<TemplateDTO> getTemplate(@PathVariable String id) {
        log.info("Fetching template: {}", id);

        Template template = storageService.getTemplate(id);

        if (template == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToDTO(template));
    }

    /**
     * Get templates by type
     *
     * GET /api/templates/type/{type}
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<List<TemplateDTO>> getTemplatesByType(@PathVariable String type) {
        log.info("Fetching templates by type: {}", type);

        List<Template> templates = storageService.getTemplatesByType(type);
        List<TemplateDTO> templateDTOs = templates.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(templateDTOs);
    }

    /**
     * Create a new template
     *
     * POST /api/templates
     */
    @PostMapping
    public ResponseEntity<TemplateDTO> createTemplate(@RequestBody TemplateDTO templateDTO) {
        log.info("Creating new template: {}", templateDTO.getName());

        Template template = convertToEntity(templateDTO);
        Template savedTemplate = storageService.saveTemplate(template);

        return ResponseEntity.ok(convertToDTO(savedTemplate));
    }

    /**
     * Update an existing template
     *
     * PUT /api/templates/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<TemplateDTO> updateTemplate(
            @PathVariable String id,
            @RequestBody TemplateDTO templateDTO) {

        log.info("Updating template: {}", id);

        Template existingTemplate = storageService.getTemplate(id);
        if (existingTemplate == null) {
            return ResponseEntity.notFound().build();
        }

        // Update fields
        existingTemplate.setName(templateDTO.getName());
        existingTemplate.setContent(templateDTO.getContent());
        existingTemplate.setTemplateType(templateDTO.getTemplateType());
        existingTemplate.setLanguage(templateDTO.getLanguage());
        existingTemplate.setDescription(templateDTO.getDescription());

        Template updatedTemplate = storageService.saveTemplate(existingTemplate);

        return ResponseEntity.ok(convertToDTO(updatedTemplate));
    }

    /**
     * Delete a template
     *
     * DELETE /api/templates/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable String id) {
        log.info("Deleting template: {}", id);

        Template template = storageService.getTemplate(id);
        if (template == null) {
            return ResponseEntity.notFound().build();
        }

        storageService.deleteTemplate(id);

        return ResponseEntity.noContent().build();
    }

    // ==================== Helper Methods ====================

    private TemplateDTO convertToDTO(Template template) {
        return TemplateDTO.builder()
                .id(template.getId())
                .name(template.getName())
                .content(template.getContent())
                .templateType(template.getTemplateType())
                .language(template.getLanguage())
                .description(template.getDescription())
                .build();
    }

    private Template convertToEntity(TemplateDTO dto) {
        return Template.builder()
                .id(dto.getId())
                .name(dto.getName())
                .content(dto.getContent())
                .templateType(dto.getTemplateType())
                .language(dto.getLanguage())
                .description(dto.getDescription())
                .build();
    }
}
