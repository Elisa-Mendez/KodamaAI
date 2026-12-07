package com.kodama.ai.controller;

import com.kodama.ai.dto.request.KnowledgeDocumentRequest;
import com.kodama.ai.dto.response.KnowledgeDocumentResponse;
import com.kodama.ai.service.KnowledgeDocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/knowledge")
@Tag(name = "Base de Conocimiento IA", description = "Administración de documentos utilizados por el motor RAG de KODAMA AI")
public class KnowledgeDocumentController {

    private final KnowledgeDocumentService documentService;

    public KnowledgeDocumentController(KnowledgeDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    @Operation(summary = "Listar documentos de conocimiento disponibles para la IA")
    public List<KnowledgeDocumentResponse> listDocuments() {
        return documentService.getAllDocuments();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Crear un nuevo documento de conocimiento para RAG")
    public KnowledgeDocumentResponse createDocument(@Valid @RequestBody KnowledgeDocumentRequest payload) {
        return documentService.createDocument(payload);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Actualizar un documento de conocimiento")
    public KnowledgeDocumentResponse updateDocument(@PathVariable Long id, @Valid @RequestBody KnowledgeDocumentRequest payload) {
        return documentService.updateDocument(id, payload);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Eliminar un documento de conocimiento")
    public void deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
    }
}
