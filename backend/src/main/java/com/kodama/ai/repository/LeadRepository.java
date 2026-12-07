package com.kodama.ai.repository;

import com.kodama.ai.entity.Lead;
import com.kodama.ai.entity.LeadStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeadRepository extends JpaRepository<Lead, Long> {
    List<Lead> findAllByOrderByCreatedAtDesc();
    List<Lead> findByStatusOrderByCreatedAtDesc(LeadStatus status);
    List<Lead> findByConversationIdOrderByCreatedAtDesc(Long conversationId);
    long countByStatus(LeadStatus status);
}
