package com.kodama.ai.dto.response;

import java.time.Instant;

public record FaqResponse(
        Long id,
        String question,
        String answer,
        String category,
        String keywords,
        Integer priority,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
