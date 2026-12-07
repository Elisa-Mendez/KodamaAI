package com.kodama.ai.dto.response;

import com.kodama.ai.entity.MessageSender;

import java.time.Instant;

public record MessageResponse(
        Long id,
        MessageSender sender,
        String content,
        boolean aiGenerated,
        Integer tokensUsed,
        Instant createdAt
) {}
