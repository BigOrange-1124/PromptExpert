package com.promptexpert.controller;

import com.promptexpert.model.dto.OptimizationRequest;
import com.promptexpert.service.OptimizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

/**
 * REST controller for prompt optimization endpoints
 *
 * @author Claude Code
 * @version 3.0.0
 */
@Slf4j
@RestController
@RequestMapping("/prompt-expert")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OptimizationController {

    private final OptimizationService optimizationService;

    /**
     * Optimize a prompt with streaming response (SSE)
     *
     * POST /prompt-expert/optimize/prompt/stream
     */
    @PostMapping(value = "/prompt/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> optimizePromptStream(
            @Valid @RequestBody OptimizationRequest request) {
        log.info("Received optimization request");
        return optimizationService.optimizePromptStream(request);
    }
}
