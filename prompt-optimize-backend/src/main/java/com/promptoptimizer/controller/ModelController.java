package com.promptoptimizer.controller;

import com.promptoptimizer.model.dto.ModelConfigDTO;
import com.promptoptimizer.model.entity.OptimizationModel;
import com.promptoptimizer.service.MemoryStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for AI model management
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/models")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ModelController {

    private final MemoryStorageService storageService;

    /**
     * Get all available models
     *
     * GET /api/models
     */
    @GetMapping
    public ResponseEntity<List<ModelConfigDTO>> getAllModels() {
        log.info("Fetching all models");

        List<OptimizationModel> models = storageService.getAllModels();
        List<ModelConfigDTO> modelDTOs = models.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(modelDTOs);
    }

    /**
     * Get a specific model by ID
     *
     * GET /api/models/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<ModelConfigDTO> getModel(@PathVariable String id) {
        log.info("Fetching model: {}", id);

        OptimizationModel model = storageService.getModel(id);

        if (model == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(convertToDTO(model));
    }

    /**
     * Create a new model configuration
     *
     * POST /api/models
     */
    @PostMapping
    public ResponseEntity<ModelConfigDTO> createModel(@RequestBody ModelConfigDTO modelDTO) {
        log.info("Creating new model: {}", modelDTO.getName());

        OptimizationModel model = convertToEntity(modelDTO);
        OptimizationModel savedModel = storageService.saveModel(model);

        return ResponseEntity.ok(convertToDTO(savedModel));
    }

    /**
     * Update an existing model
     *
     * PUT /api/models/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<ModelConfigDTO> updateModel(
            @PathVariable String id,
            @RequestBody ModelConfigDTO modelDTO) {

        log.info("Updating model: {}", id);

        OptimizationModel existingModel = storageService.getModel(id);
        if (existingModel == null) {
            return ResponseEntity.notFound().build();
        }

        // Update fields
        existingModel.setName(modelDTO.getName());
        existingModel.setProviderId(modelDTO.getProviderId());
        existingModel.setModelKey(modelDTO.getModelKey());
        existingModel.setEnabled(modelDTO.getEnabled());
        existingModel.setBaseUrl(modelDTO.getBaseUrl());

        // Only update API key if provided
        if (modelDTO.getApiKey() != null && !modelDTO.getApiKey().isEmpty()) {
            existingModel.setApiKey(modelDTO.getApiKey());
        }

        OptimizationModel updatedModel = storageService.saveModel(existingModel);

        return ResponseEntity.ok(convertToDTO(updatedModel));
    }

    /**
     * Delete a model
     *
     * DELETE /api/models/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModel(@PathVariable String id) {
        log.info("Deleting model: {}", id);

        OptimizationModel model = storageService.getModel(id);
        if (model == null) {
            return ResponseEntity.notFound().build();
        }

        storageService.deleteModel(id);

        return ResponseEntity.noContent().build();
    }

    // ==================== Helper Methods ====================

    private ModelConfigDTO convertToDTO(OptimizationModel model) {
        return ModelConfigDTO.builder()
                .id(model.getId())
                .name(model.getName())
                .providerId(model.getProviderId())
                .modelKey(model.getModelKey())
                .enabled(model.getEnabled())
                .baseUrl(model.getBaseUrl())
                .apiKey(model.getApiKey()) // Include for completeness
                .build();
    }

    private OptimizationModel convertToEntity(ModelConfigDTO dto) {
        return OptimizationModel.builder()
                .id(dto.getId())
                .name(dto.getName())
                .providerId(dto.getProviderId())
                .modelKey(dto.getModelKey())
                .enabled(dto.getEnabled() != null ? dto.getEnabled() : true)
                .baseUrl(dto.getBaseUrl())
                .apiKey(dto.getApiKey())
                .build();
    }
}
