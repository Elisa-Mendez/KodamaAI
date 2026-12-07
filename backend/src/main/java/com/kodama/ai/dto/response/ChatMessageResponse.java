package com.kodama.ai.dto.response;

import com.kodama.ai.entity.ConversationStatus;

import java.time.Instant;
import java.util.List;

public record ChatMessageResponse(
        Long conversationId,
        String sessionToken,
        ConversationStatus conversationStatus,
        MessageResponse assistantMessage,
        boolean aiAvailable,
        boolean humanHandoffRecommended,
        boolean leadCaptureSuggested,
        String humanContactChannel,
        List<String> suggestedQuestions,
        Instant timestamp
) {}
