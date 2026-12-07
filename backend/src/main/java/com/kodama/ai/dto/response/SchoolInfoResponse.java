package com.kodama.ai.dto.response;

import java.time.Instant;

public record SchoolInfoResponse(
        Long id,
        String infoKey,
        String title,
        String content,
        String category,
        boolean configured,
        Integer displayOrder,
        Instant createdAt,
        Instant updatedAt
) {}
