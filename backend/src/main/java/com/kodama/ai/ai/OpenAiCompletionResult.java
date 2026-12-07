package com.kodama.ai.ai;

public record OpenAiCompletionResult(
        String content,
        Integer totalTokens
) {}
