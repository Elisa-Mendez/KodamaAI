package com.kodama.ai.service;

import com.kodama.ai.dto.request.ConversationStatusUpdateRequest;
import com.kodama.ai.dto.response.ConversationDetailResponse;
import com.kodama.ai.dto.response.ConversationSummaryResponse;
import com.kodama.ai.dto.response.MessageResponse;
import com.kodama.ai.entity.ContactRequest;
import com.kodama.ai.entity.Conversation;
import com.kodama.ai.entity.ConversationStatus;
import com.kodama.ai.entity.Lead;
import com.kodama.ai.entity.Message;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ContactRequestRepository;
import com.kodama.ai.repository.ConversationRepository;
import com.kodama.ai.repository.LeadRepository;
import com.kodama.ai.repository.MessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final LeadRepository leadRepository;
    private final ContactRequestRepository contactRequestRepository;
    private final KodamaMapper mapper;

    public ConversationService(ConversationRepository conversationRepository,
                               MessageRepository messageRepository,
                               LeadRepository leadRepository,
                               ContactRequestRepository contactRequestRepository,
                               KodamaMapper mapper) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.leadRepository = leadRepository;
        this.contactRequestRepository = contactRequestRepository;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public ConversationDetailResponse getConversationDetail(Long id) {
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conversación no encontrada con ID: " + id));
        List<Message> messages = messageRepository.findByConversationIdOrderByCreatedAtAsc(id);
        List<Lead> leads = leadRepository.findByConversationIdOrderByCreatedAtDesc(id);
        List<ContactRequest> contactRequests = contactRequestRepository.findByConversationIdOrderByCreatedAtDesc(id);
        return mapper.toConversationDetail(conversation, messages, leads, contactRequests);
    }

    @Transactional(readOnly = true)
    public List<MessageResponse> getConversationMessages(Long id) {
        if (!conversationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Conversación no encontrada con ID: " + id);
        }
        return messageRepository.findByConversationIdOrderByCreatedAtAsc(id)
                .stream()
                .map(mapper::toMessageResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ConversationSummaryResponse> listConversations(ConversationStatus status) {
        List<Conversation> conversations = status != null
                ? conversationRepository.findByStatusOrderByUpdatedAtDesc(status)
                : conversationRepository.findAllByOrderByUpdatedAtDesc();
        return conversations.stream()
                .map(conv -> {
                    long msgCount = messageRepository.countByConversationId(conv.getId());
                    boolean hasLead = !leadRepository.findByConversationIdOrderByCreatedAtDesc(conv.getId()).isEmpty();
                    return mapper.toConversationSummary(conv, msgCount, hasLead);
                })
                .toList();
    }

    @Transactional
    public ConversationDetailResponse updateConversationStatus(Long id, ConversationStatusUpdateRequest request) {
        Conversation conversation = conversationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Conversación no encontrada con ID: " + id));
        conversation.setStatus(request.status());
        if (request.needsHumanAttention() != null) {
            conversation.setNeedsHumanAttention(request.needsHumanAttention());
        }
        if (request.summary() != null) {
            conversation.setSummary(request.summary().trim());
        }
        conversationRepository.save(conversation);
        return getConversationDetail(id);
    }
}
