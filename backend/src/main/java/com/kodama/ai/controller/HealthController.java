package com.kodama.ai.controller;

import com.kodama.ai.config.OpenAiProperties;
import com.kodama.ai.dto.response.HealthResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/health")
@Tag(name = "Sistema", description = "Estado de conexión y disponibilidad del servicio")
public class HealthController {

    private final OpenAiProperties openAiProperties;

    public HealthController(OpenAiProperties openAiProperties) {
        this.openAiProperties = openAiProperties;
    }

    @GetMapping
    @Operation(summary = "Verifica estado del backend y disponibilidad de OpenAI")
    public HealthResponse health() {
        return new HealthResponse("UP", "KODAMA AI Backend", openAiProperties.isConfigured(), Instant.now());
    }
}
