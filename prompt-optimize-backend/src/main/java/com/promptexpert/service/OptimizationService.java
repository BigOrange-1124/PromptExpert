package com.promptexpert.service;

import com.promptexpert.model.dto.OptimizationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

/**
 * Service for handling prompt optimization logic
 *
 * @author Claude Code
 * @version 3.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OptimizationService {

    @Autowired
    private ChatClient chatClient;

    /**
     * Optimize a prompt with streaming support
     */
    public Flux<String> optimizePromptStream(OptimizationRequest request) {
        log.info("Optimizing prompt, length: {}", request.getTargetPrompt().length());

        return this.chatClient.prompt()
                .user(request.getTargetPrompt())
                .stream()
                .content();
    }
}
