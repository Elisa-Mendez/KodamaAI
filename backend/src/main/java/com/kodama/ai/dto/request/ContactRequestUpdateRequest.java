package com.kodama.ai.dto.request;

import com.kodama.ai.entity.ContactRequestStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ContactRequestUpdateRequest(
        @NotNull(message = "El estado es obligatorio.")
        ContactRequestStatus status,

        @Size(max = 2000)
        String adminNotes
) {}
