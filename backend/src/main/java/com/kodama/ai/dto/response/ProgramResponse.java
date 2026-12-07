package com.kodama.ai.dto.response;

import com.kodama.ai.entity.DisciplineType;

import java.time.Instant;
import java.util.List;

public record ProgramResponse(
        Long id,
        String name,
        DisciplineType discipline,
        String description,
        String targetAudience,
        String modality,
        String requirements,
        boolean active,
        List<ScheduleResponse> schedules,
        Instant createdAt,
        Instant updatedAt
) {}
