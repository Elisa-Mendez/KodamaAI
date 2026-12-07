package com.kodama.ai.dto.response;

import java.time.Instant;

public record KnowledgeDocumentResponse(
        Long id,
        String title,
        String category,
        String content,
        String tags,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
