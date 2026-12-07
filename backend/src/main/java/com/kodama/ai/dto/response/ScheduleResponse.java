package com.kodama.ai.dto.response;

import java.time.Instant;
import java.time.LocalTime;

public record ScheduleResponse(
        Long id,
        Long programId,
        String dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        String modality,
        String notes,
        boolean active,
        Instant createdAt,
        Instant updatedAt
) {}
