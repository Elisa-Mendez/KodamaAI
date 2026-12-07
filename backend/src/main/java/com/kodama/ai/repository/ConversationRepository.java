package com.kodama.ai.repository;

import com.kodama.ai.entity.Conversation;
import com.kodama.ai.entity.ConversationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {
    Optional<Conversation> findBySessionToken(String sessionToken);
    List<Conversation> findAllByOrderByUpdatedAtDesc();
    List<Conversation> findByStatusOrderByUpdatedAtDesc(ConversationStatus status);
    long countByStatus(ConversationStatus status);
    long countByNeedsHumanAttentionTrue();
}
