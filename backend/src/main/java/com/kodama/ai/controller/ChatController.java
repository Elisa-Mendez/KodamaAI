package com.kodama.ai.controller;

import com.kodama.ai.dto.request.ChatMessageRequest;
import com.kodama.ai.dto.response.ChatMessageResponse;
import com.kodama.ai.dto.response.ConversationDetailResponse;
import com.kodama.ai.dto.response.MessageResponse;
import com.kodama.ai.service.ChatService;
import com.kodama.ai.service.ConversationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@Tag(name = "Chatbot KODAMA AI", description = "Interacción conversacional inteligente con contexto y RAG")
public class ChatController {

    private final ChatService chatService;
    private final ConversationService conversationService;

    public ChatController(ChatService chatService, ConversationService conversationService) {
        this.chatService = chatService;
        this.conversationService = conversationService;
    }

    @PostMapping("/message")
    @Operation(summary = "Enviar un mensaje al asistente KODAMA AI y recibir respuesta")
    public ChatMessageResponse sendMessage(@Valid @RequestBody ChatMessageRequest payload,
                                           HttpServletRequest httpRequest) {
        String clientIp = extractClientIp(httpRequest);
        return chatService.processMessage(payload, clientIp);
    }

    @GetMapping("/conversations/{id}")
    @Operation(summary = "Obtener detalle de una conversación por ID")
    public ConversationDetailResponse getConversation(@PathVariable Long id) {
        return conversationService.getConversationDetail(id);
    }

    @GetMapping("/conversations/{id}/messages")
    @Operation(summary = "Obtener historial de mensajes de una conversación")
    public List<MessageResponse> getConversationMessages(@PathVariable Long id) {
        return conversationService.getConversationMessages(id);
    }

    private String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }
}
