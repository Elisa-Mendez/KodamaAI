package com.kodama.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
        @NotBlank(message = "El usuario es obligatorio.")
        @Size(max = 120, message = "El usuario no debe exceder 120 caracteres.")
        String username,

        @NotBlank(message = "La contraseña es obligatoria.")
        @Size(max = 120, message = "La contraseña no debe exceder 120 caracteres.")
        String password
) {}
