package com.kodama.ai.controller;

import com.kodama.ai.dto.request.ScheduleRequest;
import com.kodama.ai.dto.response.ScheduleResponse;
import com.kodama.ai.service.ScheduleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Horarios", description = "Configuración de horarios y modalidades de programas")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @PostMapping("/programs/{programId}/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Agregar un horario a un programa específico")
    public ScheduleResponse create(@PathVariable Long programId, @Valid @RequestBody ScheduleRequest payload) {
        return scheduleService.createSchedule(programId, payload);
    }

    @PutMapping("/schedules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un horario configurado")
    public ScheduleResponse update(@PathVariable Long id, @Valid @RequestBody ScheduleRequest payload) {
        return scheduleService.updateSchedule(id, payload);
    }

    @DeleteMapping("/schedules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un horario")
    public void delete(@PathVariable Long id) {
        scheduleService.deleteSchedule(id);
    }
}
