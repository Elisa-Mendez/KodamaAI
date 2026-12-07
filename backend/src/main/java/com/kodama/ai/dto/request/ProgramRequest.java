package com.kodama.ai.dto.request;

import com.kodama.ai.entity.DisciplineType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ProgramRequest(
        @NotBlank(message = "El nombre del programa es obligatorio.")
        @Size(max = 120)
        String name,

        @NotNull(message = "La disciplina es obligatoria.")
        DisciplineType discipline,

        @NotBlank(message = "La descripción es obligatoria.")
        @Size(max = 3000)
        String description,

        @Size(max = 150)
        String targetAudience,

        @Size(max = 100)
        String modality,

        @Size(max = 2000)
        String requirements,

        Boolean active
) {}
