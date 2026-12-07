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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeadServiceTest {

    @Mock
    private LeadRepository leadRepository;

    @Mock
    private ConversationRepository conversationRepository;

    private LeadService leadService;

    @BeforeEach
    void setUp() {
        leadService = new LeadService(leadRepository, conversationRepository, new KodamaMapper());
    }

    @Test
    void createLeadShouldRejectWhenConsentIsNotGiven() {
        LeadCreateRequest request = new LeadCreateRequest(
                null, "Ana Torres", 25, null, "5512345678", "ana@test.com",
                "Taekwondo", "Principiante", "Presencial", null, false
        );

        assertThatThrownBy(() -> leadService.createLead(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("consentimiento");

        verifyNoInteractions(leadRepository);
    }

    @Test
    void createLeadShouldRequireGuardianNameForMinor() {
        LeadCreateRequest request = new LeadCreateRequest(
                null, "Mateo Pérez", 10, null, "5512345678", null,
                "Karate-Do", "Ninguna", null, null, true
        );

        assertThatThrownBy(() -> leadService.createLead(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("tutor");

        verifyNoInteractions(leadRepository);
    }

    @Test
    void createLeadShouldSaveValidMinorLeadWithGuardianAndLinkConversation() {
        Conversation conversation = new Conversation();
        conversation.setId(42L);
        conversation.setSessionToken("sess-42");

        when(conversationRepository.findById(42L)).thenReturn(Optional.of(conversation));
        when(leadRepository.save(any(Lead.class))).thenAnswer(inv -> {
            Lead saved = inv.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        LeadCreateRequest request = new LeadCreateRequest(
                42L, "Mateo Pérez", 10, "Laura Pérez", "5512345678", "laura@test.com",
                "Taekwondo", "Ninguna", "Infantil", "Interés en horario vespertino", true
        );

        LeadResponse response = leadService.createLead(request);

        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.conversationId()).isEqualTo(42L);
        assertThat(response.guardianName()).isEqualTo("Laura Pérez");
        assertThat(response.consentGiven()).isTrue();
        assertThat(response.consentTimestamp()).isNotNull();
        assertThat(response.status()).isEqualTo(LeadStatus.NEW);

        ArgumentCaptor<Conversation> convCaptor = ArgumentCaptor.forClass(Conversation.class);
        verify(conversationRepository).save(convCaptor.capture());
        assertThat(convCaptor.getValue().getVisitorName()).isEqualTo("Laura Pérez");
    }

    @Test
    void updateLeadShouldUpdateStatusAndComments() {
        Lead existing = new Lead();
        existing.setId(5L);
        existing.setFullName("Carlos Vega");
        existing.setPhone("5599887766");
        existing.setDisciplineInterest("Karate-Do");
        existing.setStatus(LeadStatus.NEW);

        when(leadRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(leadRepository.save(any(Lead.class))).thenAnswer(inv -> inv.getArgument(0));

        LeadResponse updated = leadService.updateLead(5L, new LeadUpdateRequest(
                null, null, null, null, null, null, null, null, "Se envió información por llamada", LeadStatus.CONTACTED
        ));

        assertThat(updated.status()).isEqualTo(LeadStatus.CONTACTED);
        assertThat(updated.comments()).isEqualTo("Se envió información por llamada");
    }

    @Test
    void deleteLeadShouldThrowWhenNotFound() {
        when(leadRepository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> leadService.deleteLead(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
