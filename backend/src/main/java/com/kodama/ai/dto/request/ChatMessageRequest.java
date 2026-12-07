package com.kodama.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChatMessageRequest(
        Long conversationId,

        @Size(max = 64, message = "Token de sesión inválido.")
        String sessionToken,

        @Size(max = 120, message = "El nombre no debe exceder 120 caracteres.")
        String visitorName,

        @NotBlank(message = "El mensaje no puede estar vacío.")
        @Size(min = 1, max = 1000, message = "El mensaje debe tener entre 1 y 1000 caracteres.")
        String message
) {}
