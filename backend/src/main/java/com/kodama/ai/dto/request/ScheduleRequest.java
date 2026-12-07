package com.kodama.ai.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record ScheduleRequest(
        @NotBlank(message = "El día de la semana es obligatorio.")
        @Size(max = 30)
        String dayOfWeek,

        @NotNull(message = "La hora de inicio es obligatoria.")
        LocalTime startTime,

        @NotNull(message = "La hora de fin es obligatoria.")
        LocalTime endTime,

        @Size(max = 80)
        String modality,

        @Size(max = 255)
        String notes,

        Boolean active
) {}
