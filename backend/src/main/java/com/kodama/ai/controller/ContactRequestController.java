package com.kodama.ai.controller;

import com.kodama.ai.dto.request.ContactRequestCreateRequest;
import com.kodama.ai.dto.request.ContactRequestUpdateRequest;
import com.kodama.ai.dto.response.ContactRequestResponse;
import com.kodama.ai.entity.ContactRequestStatus;
import com.kodama.ai.service.ContactRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Atención Humana", description = "Solicitudes de transferencia y seguimiento humano")
public class ContactRequestController {

    private final ContactRequestService contactRequestService;

    public ContactRequestController(ContactRequestService contactRequestService) {
        this.contactRequestService = contactRequestService;
    }

    @PostMapping("/api/chat/contact-requests")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registrar una solicitud de atención humana desde el chatbot")
    public ContactRequestResponse createContactRequest(@Valid @RequestBody ContactRequestCreateRequest payload) {
        return contactRequestService.createContactRequest(payload);
    }

    @GetMapping("/api/admin/contact-requests")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Listar solicitudes de atención humana")
    public List<ContactRequestResponse> listContactRequests(@RequestParam(required = false) ContactRequestStatus status) {
        return contactRequestService.getAllContactRequests(status);
    }

    @PutMapping("/api/admin/contact-requests/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Actualizar estado o notas administrativas de una solicitud")
    public ContactRequestResponse updateContactRequest(@PathVariable Long id,
                                                       @Valid @RequestBody ContactRequestUpdateRequest payload) {
        return contactRequestService.updateContactRequest(id, payload);
    }
}
