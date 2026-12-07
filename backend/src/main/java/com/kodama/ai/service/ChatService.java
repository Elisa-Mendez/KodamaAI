package com.kodama.ai.service;

import com.kodama.ai.ai.KodamaPromptBuilder;
import com.kodama.ai.ai.GoogleGenAiClient;
import com.kodama.ai.ai.GoogleGenAiCompletionResult;
import com.kodama.ai.ai.GoogleGenAiMessage;
import com.kodama.ai.ai.RagKnowledgeService;
import com.kodama.ai.ai.RateLimiterService;
import com.kodama.ai.config.ChatProperties;
import com.kodama.ai.dto.request.ChatMessageRequest;
import com.kodama.ai.dto.response.ChatMessageResponse;
import com.kodama.ai.entity.Conversation;
import com.kodama.ai.entity.ConversationStatus;
import com.kodama.ai.entity.Faq;
import com.kodama.ai.entity.Message;
import com.kodama.ai.entity.MessageSender;
import com.kodama.ai.exception.AiServiceException;
import com.kodama.ai.mapper.KodamaMapper;
import com.kodama.ai.repository.ConversationRepository;
import com.kodama.ai.repository.MessageRepository;
import com.kodama.ai.util.TextNormalizationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    private static final List<String> HUMAN_HANDOFF_KEYWORDS = List.of(
            "hablar con una persona", "atencion humana", "asesor humano", "hablar con alguien",
            "instructor", "maestro", "sensei", "sabumnim", "administrador", "recepcion",
            "telefono", "whatsapp", "llamar", "comunicarme con", "contacto humano"
    );

    private static final List<String> LEAD_INTENT_KEYWORDS = List.of(
            "inscribir", "inscripcion", "registrarme", "registro", "quiero empezar",
            "quiero entrar", "clase muestra", "clase de prueba", "para mi hijo", "para mi hija",
            "apuntarme", "unirme", "precio", "costo", "mensualidad", "horario"
    );

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final RagKnowledgeService ragKnowledgeService;
    private final KodamaPromptBuilder promptBuilder;
    private final GoogleGenAiClient googleGenAiClient;
    private final RateLimiterService rateLimiterService;
    private final ChatProperties chatProperties;
    private final KodamaMapper mapper;

    public ChatService(ConversationRepository conversationRepository,
                       MessageRepository messageRepository,
                       RagKnowledgeService ragKnowledgeService,
                       KodamaPromptBuilder promptBuilder,
                       GoogleGenAiClient googleGenAiClient,
                       RateLimiterService rateLimiterService,
                       ChatProperties chatProperties,
                       KodamaMapper mapper) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.ragKnowledgeService = ragKnowledgeService;
        this.promptBuilder = promptBuilder;
        this.googleGenAiClient = googleGenAiClient;
        this.rateLimiterService = rateLimiterService;
        this.chatProperties = chatProperties;
        this.mapper = mapper;
    }

    @Transactional
    public ChatMessageResponse processMessage(ChatMessageRequest request, String clientIdentifier) {
        String rateKey = (request.sessionToken() != null && !request.sessionToken().isBlank())
                ? request.sessionToken()
                : clientIdentifier;
        rateLimiterService.checkLimit(rateKey);

        Conversation conversation = resolveOrCreateConversation(request);

        // Guardar mensaje del usuario
        Message userMessage = new Message();
        userMessage.setConversation(conversation);
        userMessage.setSender(MessageSender.USER);
        userMessage.setContent(request.message().trim());
        userMessage.setAiGenerated(false);
        messageRepository.save(userMessage);

        String normalizedUserMsg = TextNormalizationUtil.normalize(request.message());
        boolean requestedHuman = containsAny(normalizedUserMsg, HUMAN_HANDOFF_KEYWORDS);
        boolean leadIntent = containsAny(normalizedUserMsg, LEAD_INTENT_KEYWORDS);

        // Recuperar conocimiento actualizado de MySQL (RAG)
        RagKnowledgeService.RagContext ragContext = ragKnowledgeService.retrieveContext(request.message());

        // Cargar historial reciente para contexto conversacional
        int historyLimit = Math.max(2, chatProperties.getHistoryLimit());
        List<Message> recentDesc = messageRepository.findByConversationIdOrderByCreatedAtDesc(
                conversation.getId(),
                PageRequest.of(0, historyLimit)
        );
        List<Message> recentAsc = new ArrayList<>(recentDesc);
        Collections.reverse(recentAsc);

        List<GoogleGenAiMessage> genAiMessages = new ArrayList<>();
        genAiMessages.add(new GoogleGenAiMessage("system", promptBuilder.buildSystemPrompt(ragContext)));
        for (Message msg : recentAsc) {
            String role = msg.getSender() == MessageSender.USER ? "user" : "assistant";
            genAiMessages.add(new GoogleGenAiMessage(role, msg.getContent()));
        }

        String assistantText;
        boolean aiGenerated;
        boolean aiAvailable;
        Integer tokensUsed = null;
        boolean humanHandoffRecommended = requestedHuman;

        try {
            GoogleGenAiCompletionResult completion = googleGenAiClient.generateChatCompletion(genAiMessages);
            assistantText = completion.content();
            tokensUsed = completion.totalTokens();
            aiGenerated = true;
            aiAvailable = true;
        } catch (AiServiceException ex) {
            log.warn("Google GenAI unavailable during conversation {}: {}", conversation.getId(), ex.getMessage());
            assistantText = buildControlledFallbackResponse(ragContext, requestedHuman, ex.isRateLimited());
            aiGenerated = false;
            aiAvailable = false;
            humanHandoffRecommended = true;
        }

        if (requestedHuman || humanHandoffRecommended) {
            if (requestedHuman) {
                conversation.setNeedsHumanAttention(true);
                conversation.setStatus(ConversationStatus.ESCALATED);
            }
        }

        if (conversation.getSummary() == null || conversation.getSummary().isBlank()) {
            String preview = request.message().trim();
            conversation.setSummary(preview.length() > 140 ? preview.substring(0, 140) + "..." : preview);
        }
        conversationRepository.save(conversation);

        Message assistantMessage = new Message();
        assistantMessage.setConversation(conversation);
        assistantMessage.setSender(MessageSender.ASSISTANT);
        assistantMessage.setContent(assistantText);
        assistantMessage.setAiGenerated(aiGenerated);
        assistantMessage.setTokensUsed(tokensUsed);
        Message savedAssistant = messageRepository.save(assistantMessage);

        return new ChatMessageResponse(
                conversation.getId(),
                conversation.getSessionToken(),
                conversation.getStatus(),
                mapper.toMessageResponse(savedAssistant),
                aiAvailable,
                humanHandoffRecommended,
                leadIntent,
                ragContext.humanContactChannel(),
                buildSuggestedQuestions(leadIntent, humanHandoffRecommended),
                Instant.now()
        );
    }

    private Conversation resolveOrCreateConversation(ChatMessageRequest request) {
        Conversation conversation = null;

        if (request.conversationId() != null) {
            conversation = conversationRepository.findById(request.conversationId()).orElse(null);
        }
        if (conversation == null && request.sessionToken() != null && !request.sessionToken().isBlank()) {
            conversation = conversationRepository.findBySessionToken(request.sessionToken().trim()).orElse(null);
        }
        if (conversation == null) {
            conversation = new Conversation();
            conversation.setSessionToken(UUID.randomUUID().toString());
            conversation.setStatus(ConversationStatus.ACTIVE);
            conversation.setNeedsHumanAttention(false);
        }
        if (request.visitorName() != null && !request.visitorName().isBlank()) {
            conversation.setVisitorName(request.visitorName().trim());
        }
        return conversationRepository.save(conversation);
    }

    private String buildControlledFallbackResponse(RagKnowledgeService.RagContext ragContext,
                                                   boolean requestedHuman,
                                                   boolean rateLimited) {
        StringBuilder sb = new StringBuilder();

        if (!requestedHuman && ragContext.strongFaqMatch().isPresent()) {
            Faq faq = ragContext.strongFaqMatch().get();
            sb.append(faq.getAnswer()).append("\n\n");
            sb.append("Nota: En este momento el motor de inteligencia artificial de KODAMA AI opera en modo limitado, ")
                    .append("por lo que te comparto nuestra respuesta oficial registrada. ");
        } else {
            if (requestedHuman) {
                sb.append("Con mucho gusto podemos canalizarte con el equipo de la Escuela de Artes Marciales KODAMA. ");
            } else if (rateLimited) {
                sb.append("En este momento estamos atendiendo un volumen alto de consultas y no pude procesar tu pregunta con nuestro motor de inteligencia artificial. ");
            } else {
                sb.append("En este momento nuestro asistente con inteligencia artificial no se encuentra disponible temporalmente. ");
            }
        }

        if (ragContext.humanContactChannel() != null) {
            sb.append("Puedes comunicarte directamente a través de nuestro canal oficial configurado: ")
                    .append(ragContext.humanContactChannel())
                    .append(". ");
        } else {
            sb.append("Si deseas confirmar detalles específicos (como horarios, costos o inscripción) o hablar con un instructor o administrador, ");
        }

        sb.append("También puedes registrar una solicitud de atención humana o dejar tus datos de prospecto usando los botones de esta ventana para que el equipo de KODAMA te dé seguimiento.");
        return sb.toString();
    }

    private boolean containsAny(String normalizedText, List<String> keywords) {
        for (String keyword : keywords) {
            if (normalizedText.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private List<String> buildSuggestedQuestions(boolean leadIntent, boolean humanHandoffRecommended) {
        if (humanHandoffRecommended) {
            return List.of(
                    "¿Qué disciplinas imparten en KODAMA?",
                    "¿Cómo funciona el proceso de inscripción?",
                    "¿Cuál es la diferencia entre Taekwondo y Karate-Do?"
            );
        }
        if (leadIntent) {
            return List.of(
                    "¿Necesito experiencia previa para empezar?",
                    "¿Qué beneficios ofrecen para niños y adultos?",
                    "Quiero hablar con una persona de KODAMA"
            );
        }
        return List.of(
                "¿Cuál es la diferencia entre Taekwondo y Karate-Do?",
                "Busco clases para mi hijo, ¿cómo puedo orientarme?",
                "¿Qué necesito para comenzar a entrenar?"
        );
    }
}
