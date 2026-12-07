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
class SecurityAndAuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void publicEndpointsShouldBeAccessibleWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/faqs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].question").isNotEmpty());

        mockMvc.perform(get("/api/school/info"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/programs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].discipline").isNotEmpty());
    }

    @Test
    void adminEndpointsShouldRejectUnauthenticatedRequests() throws Exception {
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/leads"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/conversations"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void loginShouldRejectInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "WrongPassword!"
                        ))))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void roleBasedAccessControlShouldDistinguishAdminAndStaff() throws Exception {
        String staffToken = loginAndGetToken("staff", "TestStaffPassword123!");
        String adminToken = loginAndGetToken("admin", "TestAdminPassword123!");

        assertThat(staffToken).isNotBlank();
        assertThat(adminToken).isNotBlank();

        // STAFF puede consultar dashboard y perfil
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeFaqs").isNumber());

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ROLE_STAFF"));

        // STAFF no puede modificar información institucional ni eliminar recursos (403 Forbidden)
        mockMvc.perform(put("/api/admin/school/info")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "infoKey", "LOCATION_ADDRESS",
                                "title", "Dirección",
                                "content", "Dirección de prueba",
                                "category", "CONTACTO",
                                "configured", true
                        ))))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/admin/faqs/1")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());

        // ADMIN sí puede actualizar información institucional
        mockMvc.perform(put("/api/admin/school/info")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "infoKey", "HUMAN_CONTACT_CHANNEL",
                                "title", "Canal oficial de atención humana",
                                "content", "Atención presencial en recepción de la escuela",
                                "category", "CONTACTO",
                                "configured", true,
                                "displayOrder", 7
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.configured").value(true));
    }

    private String loginAndGetToken(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "password", password
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("token").asText();
    }
}
