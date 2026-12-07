package com.kodama.ai.controller;

import com.kodama.ai.dto.request.FaqRequest;
import com.kodama.ai.dto.response.FaqResponse;
import com.kodama.ai.service.FaqService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Preguntas Frecuentes", description = "Consulta pública y administración de preguntas frecuentes de KODAMA")
public class FaqController {

    private final FaqService faqService;

    public FaqController(FaqService faqService) {
        this.faqService = faqService;
    }

    @GetMapping("/api/faqs")
    @Operation(summary = "Listar preguntas frecuentes activas para visitantes")
    public List<FaqResponse> listPublicFaqs() {
        return faqService.getPublicFaqs();
    }

    @GetMapping("/api/admin/faqs")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Listar todas las preguntas frecuentes en panel administrativo")
    public List<FaqResponse> listAdminFaqs() {
        return faqService.getAllFaqs();
    }

    @PostMapping("/api/admin/faqs")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Crear nueva pregunta frecuente")
    public FaqResponse create(@Valid @RequestBody FaqRequest payload) {
        return faqService.createFaq(payload);
    }

    @PutMapping("/api/admin/faqs/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Actualizar una pregunta frecuente existente")
    public FaqResponse update(@PathVariable Long id, @Valid @RequestBody FaqRequest payload) {
        return faqService.updateFaq(id, payload);
    }

    @DeleteMapping("/api/admin/faqs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar una pregunta frecuente")
    public void delete(@PathVariable Long id) {
        faqService.deleteFaq(id);
    }
}
