package com.kodama.ai.service;

import com.kodama.ai.dto.request.KnowledgeDocumentRequest;
import com.kodama.ai.dto.response.KnowledgeDocumentResponse;
import com.kodama.ai.entity.KnowledgeDocument;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.KnowledgeDocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KnowledgeDocumentService {

    private final KnowledgeDocumentRepository repository;
    private final KodamaMapper mapper;

    public KnowledgeDocumentService(KnowledgeDocumentRepository repository, KodamaMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<KnowledgeDocumentResponse> getAllDocuments() {
        return repository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .map(mapper::toKnowledgeDocumentResponse)
                .toList();
    }

    @Transactional
    public KnowledgeDocumentResponse createDocument(KnowledgeDocumentRequest request) {
        KnowledgeDocument doc = new KnowledgeDocument();
        applyRequest(doc, request);
        return mapper.toKnowledgeDocumentResponse(repository.save(doc));
    }

    @Transactional
    public KnowledgeDocumentResponse updateDocument(Long id, KnowledgeDocumentRequest request) {
        KnowledgeDocument doc = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Documento de conocimiento no encontrado con ID: " + id));
        applyRequest(doc, request);
        return mapper.toKnowledgeDocumentResponse(repository.save(doc));
    }

    @Transactional
    public void deleteDocument(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Documento de conocimiento no encontrado con ID: " + id);
        }
        repository.deleteById(id);
    }

    private void applyRequest(KnowledgeDocument doc, KnowledgeDocumentRequest request) {
        doc.setTitle(request.title().trim());
        doc.setCategory(request.category().trim().toUpperCase());
        doc.setContent(request.content().trim());
        doc.setTags(request.tags() != null && !request.tags().isBlank() ? request.tags().trim() : null);
        doc.setActive(request.active() == null || request.active());
    }
}
