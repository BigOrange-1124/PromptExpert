package com.promptoptimizer.service;

import com.promptoptimizer.model.dto.OptimizationRequest;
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

    // System prompt - 明确要求纯文本输出
    private static final String SYSTEM_PROMPT = """
            你是一个专业的提示词优化专家。

            ## 任务
            请分析并优化用户提供的提示词，使其更加清晰、准确、高效。

            ## 优化原则
            1. 明确性：确保指令清晰无歧义
            2. 完整性：包含所有必要的上下文和约束
            3. 结构化：合理组织信息结构
            4. 简洁性：去除冗余，保留关键信息

            ## 重要输出要求
            - 只输出优化后的提示词内容
            - 绝对不要使用任何 markdown 格式符号
            - 不要使用 # ## ### 等标题标记
            - 不要使用 **粗体** 或 *斜体* 标记
            - 不要使用 ``` 代码块标记
            - 不要添加任何开头或结尾的解释说明
            - 使用空行分隔不同的段落或部分
            - 保持纯文本格式
            """;

    /**
     * Optimize a prompt with streaming support
     */
    public Flux<String> optimizePromptStream(OptimizationRequest request) {
        log.info("Optimizing prompt, length: {}", request.getTargetPrompt().length());

        return this.chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(request.getTargetPrompt())
                .stream()
                .content();
    }
}
