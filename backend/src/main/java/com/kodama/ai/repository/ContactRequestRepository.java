package com.kodama.ai.repository;

import com.kodama.ai.entity.ContactRequest;
import com.kodama.ai.entity.ContactRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactRequestRepository extends JpaRepository<ContactRequest, Long> {
    List<ContactRequest> findAllByOrderByCreatedAtDesc();
    List<ContactRequest> findByStatusOrderByCreatedAtDesc(ContactRequestStatus status);
    List<ContactRequest> findByConversationIdOrderByCreatedAtDesc(Long conversationId);
    long countByStatus(ContactRequestStatus status);
}
