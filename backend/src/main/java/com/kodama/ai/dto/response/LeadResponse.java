package com.kodama.ai.dto.response;

import com.kodama.ai.entity.LeadStatus;

import java.time.Instant;

public record LeadResponse(
        Long id,
        Long conversationId,
        String fullName,
        Integer interestedAge,
        String guardianName,
        String phone,
        String email,
        String disciplineInterest,
        String previousExperience,
        String modalityInterest,
        String comments,
        boolean consentGiven,
        Instant consentTimestamp,
        LeadStatus status,
        Instant createdAt,
        Instant updatedAt
) {}
