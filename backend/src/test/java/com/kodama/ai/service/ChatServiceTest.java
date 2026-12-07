package com.kodama.ai.service;

import com.kodama.ai.ai.KodamaPromptBuilder;
import com.kodama.ai.ai.GoogleGenAiClient;
import com.kodama.ai.ai.GoogleGenAiCompletionResult;
import com.kodama.ai.ai.RagKnowledgeService;
import com.kodama.ai.ai.RateLimiterService;
import com.kodama.ai.config.ChatProperties;
import com.kodama.ai.dto.request.ChatMessageRequest;
import com.kodama.ai.dto.response.ChatMessageResponse;
import com.kodama.ai.entity.Conversation;
import com.kodama.ai.entity.ConversationStatus;
import com.kodama.ai.entity.Faq;
import com.kodama.ai.entity.Message;
import com.kodama.ai.exception.AiServiceException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ConversationRepository;
import com.kodama.ai.repository.MessageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ConversationRepository conversationRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private RagKnowledgeService ragKnowledgeService;

    @Mock
    private GoogleGenAiClient googleGenAiClient;

    private ChatService chatService;

    @BeforeEach
    void setUp() {
        ChatProperties chatProperties = new ChatProperties();
        chatProperties.setHistoryLimit(10);
        chatProperties.setRateLimitPerMinute(50);

        chatService = new ChatService(
                conversationRepository,
                messageRepository,
                ragKnowledgeService,
                new KodamaPromptBuilder(),
                googleGenAiClient,
                new RateLimiterService(chatProperties),
                chatProperties,
                new KodamaMapper()
        );
    }

    @Test
    void processMessageShouldReturnGoogleGenAiResponseAndPersistMessages() {
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(inv -> {
            Conversation c = inv.getArgument(0);
            if (c.getId() == null) c.setId(1L);
            return c;
        });
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> {
            Message m = inv.getArgument(0);
            if (m.getId() == null) m.setId(10L);
            return m;
        });
        when(messageRepository.findByConversationIdOrderByCreatedAtDesc(eq(1L), any(Pageable.class)))
                .thenReturn(List.of());
        when(ragKnowledgeService.retrieveContext(anyString()))
                .thenReturn(new RagKnowledgeService.RagContext("Contexto oficial KODAMA", Optional.empty(), null));
        when(googleGenAiClient.generateChatCompletion(anyList()))
                .thenReturn(new GoogleGenAiCompletionResult("¡Hola! En KODAMA impartimos Taekwondo y Karate-Do.", 142));

        ChatMessageResponse response = chatService.processMessage(
                new ChatMessageRequest(null, null, null, "Hola, quiero aprender artes marciales"),
                "127.0.0.1"
        );

        assertThat(response.conversationId()).isEqualTo(1L);
        assertThat(response.aiAvailable()).isTrue();
        assertThat(response.assistantMessage().aiGenerated()).isTrue();
        assertThat(response.assistantMessage().tokensUsed()).isEqualTo(142);
        assertThat(response.assistantMessage().content()).contains("Taekwondo");
        verify(messageRepository, times(2)).save(any(Message.class));
    }

    @Test
    void processMessageShouldFallbackGracefullyWhenGoogleGenAiFails() {
        Faq matchedFaq = new Faq();
        matchedFaq.setQuestion("¿Qué disciplinas se imparten en KODAMA?");
        matchedFaq.setAnswer("En KODAMA impartimos Taekwondo y Karate-Do.");

        when(conversationRepository.save(any(Conversation.class))).thenAnswer(inv -> {
            Conversation c = inv.getArgument(0);
            if (c.getId() == null) c.setId(2L);
            return c;
        });
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));
        when(messageRepository.findByConversationIdOrderByCreatedAtDesc(eq(2L), any(Pageable.class)))
                .thenReturn(List.of());
        when(ragKnowledgeService.retrieveContext(anyString()))
                .thenReturn(new RagKnowledgeService.RagContext("Contexto", Optional.of(matchedFaq), "Atención oficial en recepción"));
        when(googleGenAiClient.generateChatCompletion(anyList()))
                .thenThrow(new AiServiceException("Timeout Google GenAI"));

        ChatMessageResponse response = chatService.processMessage(
                new ChatMessageRequest(null, null, null, "¿Qué disciplinas imparten?"),
                "127.0.0.1"
        );

        assertThat(response.aiAvailable()).isFalse();
        assertThat(response.humanHandoffRecommended()).isTrue();
        assertThat(response.assistantMessage().aiGenerated()).isFalse();
        assertThat(response.assistantMessage().content())
                .contains("Taekwondo y Karate-Do")
                .contains("Atención oficial en recepción");
    }

    @Test
    void processMessageShouldEscalateConversationWhenUserRequestsHumanAttention() {
        when(conversationRepository.save(any(Conversation.class))).thenAnswer(inv -> {
            Conversation c = inv.getArgument(0);
            if (c.getId() == null) c.setId(3L);
            return c;
        });
        when(messageRepository.save(any(Message.class))).thenAnswer(inv -> inv.getArgument(0));
        when(messageRepository.findByConversationIdOrderByCreatedAtDesc(eq(3L), any(Pageable.class)))
                .thenReturn(List.of());
        when(ragKnowledgeService.retrieveContext(anyString()))
                .thenReturn(new RagKnowledgeService.RagContext("Contexto", Optional.empty(), null));
        when(googleGenAiClient.generateChatCompletion(anyList()))
                .thenReturn(new GoogleGenAiCompletionResult("Con gusto te canalizamos con nuestro equipo.", 60));

        ChatMessageResponse response = chatService.processMessage(
                new ChatMessageRequest(null, null, null, "Quiero hablar con una persona de la escuela"),
                "127.0.0.1"
        );

        assertThat(response.conversationStatus()).isEqualTo(ConversationStatus.ESCALATED);
        assertThat(response.humanHandoffRecommended()).isTrue();
    }
}
