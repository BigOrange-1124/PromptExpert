package com.promptoptimizer.controller;

import com.promptoptimizer.model.dto.OptimizationRequest;
import com.promptoptimizer.model.dto.OptimizationResponse;
import com.promptoptimizer.service.OptimizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * REST controller for prompt optimization endpoints
 *
 * @author Claude Code
 * @version 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/optimize")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class OptimizationController {

    private final OptimizationService optimizationService;

    /**
     * Optimize a prompt (non-streaming)
     *
     * POST /api/optimize/prompt
     */
    @PostMapping("/prompt")
    public ResponseEntity<OptimizationResponse> optimizePrompt(
            @Valid @RequestBody OptimizationRequest request) {

        log.info("Received optimization request: model={}", request.getModelKey());

        OptimizationResponse response = optimizationService.optimizePrompt(request);

        if (Boolean.TRUE.equals(response.getSuccess())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Optimize a prompt with streaming response (SSE)
     *
     * POST /api/optimize/prompt/stream
     */
    @PostMapping(value = "/prompt/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter optimizePromptStream(
            @Valid @RequestBody OptimizationRequest request) {

        log.info("Received streaming optimization request: model={}", request.getModelKey());

        // Create SSE emitter with 60 second timeout
        SseEmitter emitter = new SseEmitter(60000L);

        // Handle completion and error
        emitter.onCompletion(() -> log.debug("SSE emitter completed"));
        emitter.onTimeout(() -> {
            log.warn("SSE emitter timed out");
            emitter.complete();
        });
        emitter.onError((ex) -> {
            log.error("SSE emitter error", ex);
            emitter.completeWithError(ex);
        });

        // Process optimization asynchronously
        CompletableFuture.runAsync(() -> {
            try {
                Consumer<String> onToken = (token) -> {
                    try {
                        emitter.send(SseEmitter.event().data(token));
                        log.debug("Sent token: {}", token.substring(0, Math.min(20, token.length())));
                    } catch (Exception e) {
                        log.error("Error sending SSE event", e);
                        throw new RuntimeException(e);
                    }
                };

                CompletableFuture<OptimizationResponse> future =
                        optimizationService.optimizePromptStream(request, onToken);

                OptimizationResponse response = future.get();

                // Send final event with metadata
                emitter.send(SseEmitter.event()
                        .name("metadata")
                        .data(response));

                emitter.complete();

                log.info("Streaming optimization completed successfully");

            } catch (Exception e) {
                log.error("Error in streaming optimization", e);
                try {
                    emitter.send(SseEmitter.event()
                            .name("error")
                            .data("Optimization failed: " + e.getMessage()));
                } catch (Exception ex) {
                    log.error("Error sending error message", ex);
                }
                emitter.completeWithError(e);
            }
        });

        return emitter;
    }

    /**
     * Iterate on an existing optimization
     *
     * POST /api/optimize/iterate
     */
    @PostMapping("/iterate")
    public ResponseEntity<OptimizationResponse> iteratePrompt(
            @Valid @RequestBody OptimizationRequest request) {

        log.info("Received iteration request: model={}", request.getModelKey());

        OptimizationResponse response = optimizationService.iteratePrompt(request);

        if (Boolean.TRUE.equals(response.getSuccess())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }
}
