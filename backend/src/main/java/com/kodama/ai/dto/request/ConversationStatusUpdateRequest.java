package com.kodama.ai.dto.request;

import com.kodama.ai.entity.ConversationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ConversationStatusUpdateRequest(
        @NotNull(message = "El estado es obligatorio.")
        ConversationStatus status,

        Boolean needsHumanAttention,

        @Size(max = 500, message = "El resumen no debe exceder 500 caracteres.")
        String summary
) {}
