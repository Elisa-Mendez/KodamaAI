package com.kodama.ai.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class KodamaApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void chatShouldWorkGracefullyWhenGoogleGenAiIsUnavailableAndPersistHistory() throws Exception {
        // En el perfil test, GOOGLE_API_KEY está vacío, simulando indisponibilidad de Google GenAI
        MvcResult chatResult = mockMvc.perform(post("/api/chat/message")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "message", "¿Cuál es la diferencia entre Taekwondo y Karate-Do?"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conversationId").isNumber())
                .andExpect(jsonPath("$.aiAvailable").value(false))
                .andExpect(jsonPath("$.humanHandoffRecommended").value(true))
                .andExpect(jsonPath("$.assistantMessage.content").isNotEmpty())
                .andReturn();

        JsonNode chatJson = objectMapper.readTree(chatResult.getResponse().getContentAsString());
        long conversationId = chatJson.get("conversationId").asLong();
        assertThat(chatJson.get("assistantMessage").get("content").asText()).contains("Taekwondo");

        // Verificar que los mensajes quedaron persistidos en el historial
        mockMvc.perform(get("/api/chat/conversations/" + conversationId + "/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].sender").value("USER"))
                .andExpect(jsonPath("$[1].sender").value("ASSISTANT"));

        // Registrar solicitud de atención humana vinculada a la conversación
        mockMvc.perform(post("/api/chat/contact-requests")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "conversationId", conversationId,
                                "requesterName", "Sofía Mendoza",
                                "contactInfo", "5500112233",
                                "preferredChannel", "Teléfono",
                                "reason", "Deseo confirmar horarios disponibles"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"));

        // Verificar que la conversación pasó a estado ESCALATED
        mockMvc.perform(get("/api/chat/conversations/" + conversationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ESCALATED"))
                .andExpect(jsonPath("$.needsHumanAttention").value(true));
    }

    @Test
    void leadEndpointsShouldValidateConsentAndGuardianAndAllowAdminManagement() throws Exception {
        // Sin consentimiento -> 400 Validation Error
        mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Luis Gómez",
                                "phone", "5512345678",
                                "disciplineInterest", "Taekwondo",
                                "consentGiven", false
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.consentGiven").isNotEmpty());

        // Menor de edad sin tutor -> 400 Business Error
        mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Diego Ruiz",
                                "interestedAge", 9,
                                "phone", "5512345678",
                                "disciplineInterest", "Karate-Do",
                                "consentGiven", true
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("tutor")));

        // Prospecto válido -> 201 Created
        MvcResult createdResult = mockMvc.perform(post("/api/leads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Diego Ruiz",
                                "interestedAge", 9,
                                "guardianName", "Elena Ruiz",
                                "phone", "5512345678",
                                "disciplineInterest", "Karate-Do",
                                "previousExperience", "Ninguna",
                                "consentGiven", true
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEW"))
                .andReturn();

        long leadId = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();
        String adminToken = loginAsAdmin();

        // Admin puede consultar, actualizar y eliminar el prospecto
        mockMvc.perform(get("/api/admin/leads/" + leadId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.guardianName").value("Elena Ruiz"));

        mockMvc.perform(put("/api/admin/leads/" + leadId)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "CONTACTED",
                                "comments", "Contactada la madre del interesado"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONTACTED"));

        mockMvc.perform(delete("/api/admin/leads/" + leadId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    @Test
    void adminCrudForFaqsProgramsSchedulesAndKnowledgeShouldWorkEndToEnd() throws Exception {
        String adminToken = loginAsAdmin();

        // Crear FAQ
        MvcResult faqRes = mockMvc.perform(post("/api/admin/faqs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "question", "¿Qué ropa debo llevar a mi primera clase?",
                                "answer", "Ropa deportiva cómoda y disposición para aprender.",
                                "category", "PRINCIPIANTES",
                                "keywords", "ropa,uniforme,primera clase",
                                "priority", 7,
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long faqId = objectMapper.readTree(faqRes.getResponse().getContentAsString()).get("id").asLong();

        // Eliminar FAQ creada
        mockMvc.perform(delete("/api/admin/faqs/" + faqId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // Crear Programa + Horario
        MvcResult progRes = mockMvc.perform(post("/api/admin/programs")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Taekwondo Juvenil (Demo)",
                                "discipline", "TAEKWONDO",
                                "description", "Programa configurable de demostración",
                                "targetAudience", "Jóvenes",
                                "modality", "Presencial",
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long programId = objectMapper.readTree(progRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/admin/programs/" + programId + "/schedules")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "dayOfWeek", "Martes y Jueves",
                                "startTime", "18:00:00",
                                "endTime", "19:00:00",
                                "modality", "Presencial",
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.dayOfWeek").value("Martes y Jueves"));

        mockMvc.perform(delete("/api/admin/programs/" + programId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // Crear y eliminar Documento de Conocimiento
        MvcResult docRes = mockMvc.perform(post("/api/admin/knowledge")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Etiqueta del Dojo (Demo)",
                                "category", "REGLAMENTO",
                                "content", "Saludar respetuosamente al entrar y salir del área de entrenamiento.",
                                "tags", "etiqueta,respeto,saludo",
                                "active", true
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        long docId = objectMapper.readTree(docRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(delete("/api/admin/knowledge/" + docId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
    }

    private String loginAsAdmin() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "TestAdminPassword123!"
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }
}
