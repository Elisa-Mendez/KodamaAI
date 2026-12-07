package com.kodama.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KnowledgeDocumentRequest(
        @NotBlank(message = "El título del documento es obligatorio.")
        @Size(max = 180)
        String title,

        @NotBlank(message = "La categoría es obligatoria.")
        @Size(max = 80)
        String category,

        @NotBlank(message = "El contenido es obligatorio.")
        @Size(max = 8000)
        String content,

        @Size(max = 255)
        String tags,

        Boolean active
) {}
