package com.kodama.ai.dto.response;

import com.kodama.ai.entity.ConversationStatus;

import java.time.Instant;
import java.util.List;

public record ConversationDetailResponse(
        Long id,
        String sessionToken,
        String visitorName,
        ConversationStatus status,
        boolean needsHumanAttention,
        String summary,
        Instant createdAt,
        Instant updatedAt,
        List<MessageResponse> messages,
        List<LeadResponse> leads,
        List<ContactRequestResponse> contactRequests
) {}
