package com.kodama.ai.dto.response;

import com.kodama.ai.entity.ContactRequestStatus;

import java.time.Instant;

public record ContactRequestResponse(
        Long id,
        Long conversationId,
        String requesterName,
        String contactInfo,
        String reason,
        String preferredChannel,
        ContactRequestStatus status,
        String adminNotes,
        Instant createdAt,
        Instant updatedAt
) {}
