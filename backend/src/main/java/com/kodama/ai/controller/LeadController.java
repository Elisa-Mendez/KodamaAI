package com.kodama.ai.controller;

import com.kodama.ai.dto.request.LeadCreateRequest;
import com.kodama.ai.dto.request.LeadUpdateRequest;
import com.kodama.ai.dto.response.LeadResponse;
import com.kodama.ai.entity.LeadStatus;
import com.kodama.ai.service.LeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Prospectos", description = "Registro y seguimiento de prospectos interesados en KODAMA")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping("/api/leads")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar prospecto con consentimiento informado explícito")
    public LeadResponse registerLead(@Valid @RequestBody LeadCreateRequest payload) {
        return leadService.createLead(payload);
    }

    @GetMapping("/api/admin/leads")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Listar prospectos filtrables por estado")
    public List<LeadResponse> listLeads(@RequestParam(required = false) LeadStatus status) {
        return leadService.getAllLeads(status);
    }

    @GetMapping("/api/admin/leads/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Consultar detalle de un prospecto")
    public LeadResponse getLead(@PathVariable Long id) {
        return leadService.getLeadById(id);
    }

    @PutMapping("/api/admin/leads/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Actualizar estado o información de seguimiento de un prospecto")
    public LeadResponse updateLead(@PathVariable Long id, @Valid @RequestBody LeadUpdateRequest payload) {
        return leadService.updateLead(id, payload);
    }

    @DeleteMapping("/api/admin/leads/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un registro de prospecto")
    public void deleteLead(@PathVariable Long id) {
        leadService.deleteLead(id);
    }
}
