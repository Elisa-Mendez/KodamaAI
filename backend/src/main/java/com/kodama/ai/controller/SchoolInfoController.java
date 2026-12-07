package com.kodama.ai.controller;

import com.kodama.ai.dto.request.SchoolInfoUpdateRequest;
import com.kodama.ai.dto.response.SchoolInfoResponse;
import com.kodama.ai.service.SchoolInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Información de la Escuela", description = "Contenido institucional configurable de KODAMA")
public class SchoolInfoController {

    private final SchoolInfoService schoolInfoService;

    public SchoolInfoController(SchoolInfoService schoolInfoService) {
        this.schoolInfoService = schoolInfoService;
    }

    @GetMapping("/api/school/info")
    @Operation(summary = "Consultar bloques de información escolar configurados")
    public List<SchoolInfoResponse> getPublicSchoolInfo() {
        return schoolInfoService.getPublicSchoolInfo();
    }

    @GetMapping("/api/admin/school/info")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Listar todos los bloques configurables de la escuela")
    public List<SchoolInfoResponse> getAllSchoolInfo() {
        return schoolInfoService.getAllSchoolInfo();
    }

    @PutMapping("/api/admin/school/info")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear o actualizar un bloque institucional por clave infoKey")
    public SchoolInfoResponse upsert(@Valid @RequestBody SchoolInfoUpdateRequest payload) {
        return schoolInfoService.upsertSchoolInfo(payload);
    }

    @PutMapping("/api/admin/school/info/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un bloque institucional por identificador")
    public SchoolInfoResponse updateById(@PathVariable Long id, @Valid @RequestBody SchoolInfoUpdateRequest payload) {
        return schoolInfoService.updateById(id, payload);
    }
}
