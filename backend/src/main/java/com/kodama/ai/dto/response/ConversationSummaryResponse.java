package com.kodama.ai.dto.response;

import com.kodama.ai.entity.ConversationStatus;

import java.time.Instant;

public record ConversationSummaryResponse(
        Long id,
        String sessionToken,
        String visitorName,
        ConversationStatus status,
        boolean needsHumanAttention,
        String summary,
        long messageCount,
        boolean hasLead,
        Instant createdAt,
        Instant updatedAt
) {}
