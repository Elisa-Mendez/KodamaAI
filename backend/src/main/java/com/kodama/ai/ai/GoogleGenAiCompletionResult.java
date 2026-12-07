package com.kodama.ai.ai;

public record GoogleGenAiCompletionResult(
        String content,
        Integer totalTokens
) {}
