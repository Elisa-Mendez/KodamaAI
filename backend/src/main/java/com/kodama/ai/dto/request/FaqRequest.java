package com.kodama.ai.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FaqRequest(
        @NotBlank(message = "La pregunta es obligatoria.")
        @Size(max = 300, message = "La pregunta no debe exceder 300 caracteres.")
        String question,

        @NotBlank(message = "La respuesta es obligatoria.")
        @Size(max = 3000, message = "La respuesta no debe exceder 3000 caracteres.")
        String answer,

        @NotBlank(message = "La categoría es obligatoria.")
        @Size(max = 80, message = "La categoría no debe exceder 80 caracteres.")
        String category,

        @Size(max = 300, message = "Las palabras clave no deben exceder 300 caracteres.")
        String keywords,

        @Min(value = 1, message = "La prioridad mínima es 1.")
        @Max(value = 100, message = "La prioridad máxima es 100.")
        Integer priority,

        Boolean active
) {}
