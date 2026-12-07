package com.kodama.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SchoolInfoUpdateRequest(
        @NotBlank(message = "La clave de información (infoKey) es obligatoria.")
        @Size(max = 80)
        String infoKey,

        @NotBlank(message = "El título es obligatorio.")
        @Size(max = 150)
        String title,

        @Size(max = 4000)
        String content,

        @NotBlank(message = "La categoría es obligatoria.")
        @Size(max = 60)
        String category,

        boolean configured,

        Integer displayOrder
) {}
