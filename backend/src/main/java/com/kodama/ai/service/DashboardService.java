package com.kodama.ai.service;

import com.kodama.ai.config.GoogleGenAiProperties;
import com.kodama.ai.dto.response.ContactRequestResponse;
import com.kodama.ai.dto.response.ConversationSummaryResponse;
import com.kodama.ai.dto.response.DashboardResponse;
import com.kodama.ai.dto.response.LeadResponse;
import com.kodama.ai.entity.ContactRequestStatus;
import com.kodama.ai.entity.ConversationStatus;
import com.kodama.ai.entity.LeadStatus;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ContactRequestRepository;
import com.kodama.ai.repository.ConversationRepository;
import com.kodama.ai.repository.FaqRepository;
import com.kodama.ai.repository.KnowledgeDocumentRepository;
import com.kodama.ai.repository.LeadRepository;
import com.kodama.ai.repository.MessageRepository;
import com.kodama.ai.repository.ProgramRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DashboardService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final LeadRepository leadRepository;
    private final ContactRequestRepository contactRequestRepository;
    private final FaqRepository faqRepository;
    private final ProgramRepository programRepository;
    private final KnowledgeDocumentRepository knowledgeDocumentRepository;
    private final GoogleGenAiProperties googleGenAiProperties;
    private final KodamaMapper mapper;

    public DashboardService(ConversationRepository conversationRepository,
                            MessageRepository messageRepository,
                            LeadRepository leadRepository,
                            ContactRequestRepository contactRequestRepository,
                            FaqRepository faqRepository,
                            ProgramRepository programRepository,
                            KnowledgeDocumentRepository knowledgeDocumentRepository,
                            GoogleGenAiProperties googleGenAiProperties,
                            KodamaMapper mapper) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.leadRepository = leadRepository;
        this.contactRequestRepository = contactRequestRepository;
        this.faqRepository = faqRepository;
        this.programRepository = programRepository;
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
        this.googleGenAiProperties = googleGenAiProperties;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboardMetrics() {
        List<ConversationSummaryResponse> recentConversations = conversationRepository.findAllByOrderByUpdatedAtDesc()
                .stream()
                .limit(6)
                .map(c -> mapper.toConversationSummary(
                        c,
                        messageRepository.countByConversationId(c.getId()),
                        !leadRepository.findByConversationIdOrderByCreatedAtDesc(c.getId()).isEmpty()
                ))
                .toList();

        List<LeadResponse> recentLeads = leadRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .limit(6)
                .map(mapper::toLeadResponse)
                .toList();

        List<ContactRequestResponse> pendingContacts = contactRequestRepository
                .findByStatusOrderByCreatedAtDesc(ContactRequestStatus.PENDING)
                .stream()
                .limit(6)
                .map(mapper::toContactRequestResponse)
                .toList();

        return new DashboardResponse(
                conversationRepository.count(),
                conversationRepository.countByStatus(ConversationStatus.ACTIVE),
                conversationRepository.countByStatus(ConversationStatus.ESCALATED),
                leadRepository.count(),
                leadRepository.countByStatus(LeadStatus.NEW),
                contactRequestRepository.countByStatus(ContactRequestStatus.PENDING),
                faqRepository.countByActiveTrue(),
                programRepository.countByActiveTrue(),
                knowledgeDocumentRepository.countByActiveTrue(),
                googleGenAiProperties.isConfigured(),
                recentConversations,
                recentLeads,
                pendingContacts
        );
    }
}
