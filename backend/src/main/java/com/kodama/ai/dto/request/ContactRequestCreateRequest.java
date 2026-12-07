package com.kodama.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ContactRequestCreateRequest(
        Long conversationId,

        @Size(max = 120)
        String requesterName,

        @NotBlank(message = "Un medio de contacto (teléfono o correo) es obligatorio.")
        @Size(min = 5, max = 150)
        String contactInfo,

        @NotBlank(message = "El motivo de la solicitud es obligatorio.")
        @Size(max = 1500)
        String reason,

        @Size(max = 60)
        String preferredChannel
) {}
