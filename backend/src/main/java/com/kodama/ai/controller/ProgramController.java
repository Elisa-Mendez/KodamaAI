package com.kodama.ai.controller;

import com.kodama.ai.dto.request.ProgramRequest;
import com.kodama.ai.dto.response.ProgramResponse;
import com.kodama.ai.service.ProgramService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Programas y Disciplinas", description = "Gestión de programas de Taekwondo y Karate-Do")
public class ProgramController {

    private final ProgramService programService;

    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }

    @GetMapping("/api/programs")
    @Operation(summary = "Consultar programas activos con sus horarios vigentes")
    public List<ProgramResponse> listPublicPrograms() {
        return programService.getPublicPrograms();
    }

    @GetMapping("/api/admin/programs")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Listar todos los programas y horarios en el panel")
    public List<ProgramResponse> listAdminPrograms() {
        return programService.getAllPrograms();
    }

    @PostMapping("/api/admin/programs")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Registrar un nuevo programa marcial")
    public ProgramResponse create(@Valid @RequestBody ProgramRequest payload) {
        return programService.createProgram(payload);
    }

    @PutMapping("/api/admin/programs/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Editar un programa existente")
    public ProgramResponse update(@PathVariable Long id, @Valid @RequestBody ProgramRequest payload) {
        return programService.updateProgram(id, payload);
    }

    @DeleteMapping("/api/admin/programs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un programa y sus horarios asociados")
    public void delete(@PathVariable Long id) {
        programService.deleteProgram(id);
    }
}
