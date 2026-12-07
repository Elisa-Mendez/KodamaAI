package com.kodama.ai.repository;

import com.kodama.ai.entity.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, Long> {
    List<KnowledgeDocument> findByActiveTrueOrderByIdAsc();
    List<KnowledgeDocument> findAllByOrderByUpdatedAtDesc();
    long countByActiveTrue();
}
