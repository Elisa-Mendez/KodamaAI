package com.kodama.ai.controller;

import com.kodama.ai.dto.request.ConversationStatusUpdateRequest;
import com.kodama.ai.dto.response.ConversationDetailResponse;
import com.kodama.ai.dto.response.ConversationSummaryResponse;
import com.kodama.ai.dto.response.DashboardResponse;
import com.kodama.ai.entity.ConversationStatus;
import com.kodama.ai.service.ConversationService;
import com.kodama.ai.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@Tag(name = "Administración", description = "Métricas del panel e historial de conversaciones")
public class AdminDashboardController {

    private final DashboardService dashboardService;
    private final ConversationService conversationService;

    public AdminDashboardController(DashboardService dashboardService, ConversationService conversationService) {
        this.dashboardService = dashboardService;
        this.conversationService = conversationService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Consultar indicadores generales del dashboard administrativo")
    public DashboardResponse getDashboard() {
        return dashboardService.getDashboardMetrics();
    }

    @GetMapping("/conversations")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Listar historial de conversaciones con filtro opcional por estado")
    public List<ConversationSummaryResponse> listConversations(@RequestParam(required = false) ConversationStatus status) {
        return conversationService.listConversations(status);
    }

    @GetMapping("/conversations/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Ver detalle completo, mensajes y prospectos de una conversación")
    public ConversationDetailResponse getConversation(@PathVariable Long id) {
        return conversationService.getConversationDetail(id);
    }

    @PutMapping("/conversations/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Actualizar estado o resumen de una conversación")
    public ConversationDetailResponse updateConversationStatus(@PathVariable Long id,
                                                               @Valid @RequestBody ConversationStatusUpdateRequest payload) {
        return conversationService.updateConversationStatus(id, payload);
    }
}
