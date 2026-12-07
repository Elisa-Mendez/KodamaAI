package com.kodama.ai.service;

import com.kodama.ai.dto.request.ContactRequestCreateRequest;
import com.kodama.ai.dto.request.ContactRequestUpdateRequest;
import com.kodama.ai.dto.response.ContactRequestResponse;
import com.kodama.ai.entity.ContactRequest;
import com.kodama.ai.entity.ContactRequestStatus;
import com.kodama.ai.entity.Conversation;
import com.kodama.ai.entity.ConversationStatus;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ContactRequestRepository;
import com.kodama.ai.repository.ConversationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContactRequestService {

    private final ContactRequestRepository contactRequestRepository;
    private final ConversationRepository conversationRepository;
    private final KodamaMapper mapper;

    public ContactRequestService(ContactRequestRepository contactRequestRepository,
                                 ConversationRepository conversationRepository,
                                 KodamaMapper mapper) {
        this.contactRequestRepository = contactRequestRepository;
        this.conversationRepository = conversationRepository;
        this.mapper = mapper;
    }

    @Transactional
    public ContactRequestResponse createContactRequest(ContactRequestCreateRequest request) {
        ContactRequest entity = new ContactRequest();
        if (request.conversationId() != null) {
            Conversation conversation = conversationRepository.findById(request.conversationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Conversación no encontrada con ID: " + request.conversationId()));
            entity.setConversation(conversation);
            conversation.setNeedsHumanAttention(true);
            conversation.setStatus(ConversationStatus.ESCALATED);
            if ((conversation.getVisitorName() == null || conversation.getVisitorName().isBlank())
                    && request.requesterName() != null && !request.requesterName().isBlank()) {
                conversation.setVisitorName(request.requesterName().trim());
            }
            conversationRepository.save(conversation);
        }

        entity.setRequesterName(request.requesterName() != null && !request.requesterName().isBlank()
                ? request.requesterName().trim() : null);
        entity.setContactInfo(request.contactInfo().trim());
        entity.setReason(request.reason().trim());
        entity.setPreferredChannel(request.preferredChannel() != null && !request.preferredChannel().isBlank()
                ? request.preferredChannel().trim() : "Cualquiera");
        entity.setStatus(ContactRequestStatus.PENDING);

        return mapper.toContactRequestResponse(contactRequestRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public List<ContactRequestResponse> getAllContactRequests(ContactRequestStatus status) {
        List<ContactRequest> list = status != null
                ? contactRequestRepository.findByStatusOrderByCreatedAtDesc(status)
                : contactRequestRepository.findAllByOrderByCreatedAtDesc();
        return list.stream().map(mapper::toContactRequestResponse).toList();
    }

    @Transactional
    public ContactRequestResponse updateContactRequest(Long id, ContactRequestUpdateRequest request) {
        ContactRequest entity = contactRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitud de contacto no encontrada con ID: " + id));
        entity.setStatus(request.status());
        if (request.adminNotes() != null) {
            entity.setAdminNotes(request.adminNotes().trim());
        }
        return mapper.toContactRequestResponse(contactRequestRepository.save(entity));
    }
}
