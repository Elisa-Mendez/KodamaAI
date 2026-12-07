package com.kodama.ai.service;

import com.kodama.ai.dto.request.LeadCreateRequest;
import com.kodama.ai.dto.request.LeadUpdateRequest;
import com.kodama.ai.dto.response.LeadResponse;
import com.kodama.ai.entity.Conversation;
import com.kodama.ai.entity.Lead;
import com.kodama.ai.entity.LeadStatus;
import com.kodama.ai.exception.BusinessException;
import com.kodama.ai.exception.ResourceNotFoundException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ConversationRepository;
import com.kodama.ai.repository.LeadRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class LeadService {

    private final LeadRepository leadRepository;
    private final ConversationRepository conversationRepository;
    private final KodamaMapper mapper;

    public LeadService(LeadRepository leadRepository,
                       ConversationRepository conversationRepository,
                       KodamaMapper mapper) {
        this.leadRepository = leadRepository;
        this.conversationRepository = conversationRepository;
        this.mapper = mapper;
    }

    @Transactional
    public LeadResponse createLead(LeadCreateRequest request) {
        if (!request.consentGiven()) {
            throw new BusinessException("Es obligatorio otorgar consentimiento antes de almacenar datos personales.");
        }
        if (request.interestedAge() != null && request.interestedAge() < 18
                && (request.guardianName() == null || request.guardianName().isBlank())) {
            throw new BusinessException("Para menores de edad es necesario registrar el nombre del padre, madre o tutor responsable.");
        }

        Lead lead = new Lead();
        if (request.conversationId() != null) {
            Conversation conversation = conversationRepository.findById(request.conversationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Conversación no encontrada con ID: " + request.conversationId()));
            lead.setConversation(conversation);
            if (conversation.getVisitorName() == null || conversation.getVisitorName().isBlank()) {
                String contactName = request.guardianName() != null && !request.guardianName().isBlank()
                        ? request.guardianName().trim()
                        : request.fullName().trim();
                conversation.setVisitorName(contactName);
                conversationRepository.save(conversation);
            }
        }

        lead.setFullName(request.fullName().trim());
        lead.setInterestedAge(request.interestedAge());
        lead.setGuardianName(trimOrNull(request.guardianName()));
        lead.setPhone(request.phone().trim());
        lead.setEmail(trimOrNull(request.email()));
        lead.setDisciplineInterest(request.disciplineInterest().trim());
        lead.setPreviousExperience(trimOrNull(request.previousExperience()));
        lead.setModalityInterest(trimOrNull(request.modalityInterest()));
        lead.setComments(trimOrNull(request.comments()));
        lead.setConsentGiven(true);
        lead.setConsentTimestamp(Instant.now());
        lead.setStatus(LeadStatus.NEW);

        return mapper.toLeadResponse(leadRepository.save(lead));
    }

    @Transactional(readOnly = true)
    public List<LeadResponse> getAllLeads(LeadStatus status) {
        List<Lead> leads = status != null
                ? leadRepository.findByStatusOrderByCreatedAtDesc(status)
                : leadRepository.findAllByOrderByCreatedAtDesc();
        return leads.stream().map(mapper::toLeadResponse).toList();
    }

    @Transactional(readOnly = true)
    public LeadResponse getLeadById(Long id) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prospecto no encontrado con ID: " + id));
        return mapper.toLeadResponse(lead);
    }

    @Transactional
    public LeadResponse updateLead(Long id, LeadUpdateRequest request) {
        Lead lead = leadRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prospecto no encontrado con ID: " + id));

        if (request.fullName() != null && !request.fullName().isBlank()) {
            lead.setFullName(request.fullName().trim());
        }
        if (request.interestedAge() != null) {
            lead.setInterestedAge(request.interestedAge());
        }
        if (request.guardianName() != null) {
            lead.setGuardianName(trimOrNull(request.guardianName()));
        }
        if (request.phone() != null && !request.phone().isBlank()) {
            lead.setPhone(request.phone().trim());
        }
        if (request.email() != null) {
            lead.setEmail(trimOrNull(request.email()));
        }
        if (request.disciplineInterest() != null && !request.disciplineInterest().isBlank()) {
            lead.setDisciplineInterest(request.disciplineInterest().trim());
        }
        if (request.previousExperience() != null) {
            lead.setPreviousExperience(trimOrNull(request.previousExperience()));
        }
        if (request.modalityInterest() != null) {
            lead.setModalityInterest(trimOrNull(request.modalityInterest()));
        }
        if (request.comments() != null) {
            lead.setComments(trimOrNull(request.comments()));
        }
        if (request.status() != null) {
            lead.setStatus(request.status());
        }

        return mapper.toLeadResponse(leadRepository.save(lead));
    }

    @Transactional
    public void deleteLead(Long id) {
        if (!leadRepository.existsById(id)) {
            throw new ResourceNotFoundException("Prospecto no encontrado con ID: " + id);
        }
        leadRepository.deleteById(id);
    }

    private String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
