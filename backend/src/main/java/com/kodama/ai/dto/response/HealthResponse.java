package com.kodama.ai.dto.response;

import java.time.Instant;

public record HealthResponse(
        String status,
        String service,
        boolean aiConfigured,
        Instant timestamp
) {}
