package com.kodama.ai.ai;

import com.google.genai.Client;
import com.google.genai.errors.ApiException;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.HttpOptions;
import com.google.genai.types.Part;
import com.kodama.ai.config.GoogleGenAiProperties;
import com.kodama.ai.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;
import java.util.ArrayList;
import java.util.List;

@Service
public class GoogleGenAiClient {

    private static final Logger log = LoggerFactory.getLogger(GoogleGenAiClient.class);

    private final GoogleGenAiProperties properties;
    private final Client client;

    public GoogleGenAiClient(GoogleGenAiProperties properties) {
        this.properties = properties;
        this.client = properties.isConfigured()
                ? Client.builder()
                        .apiKey(properties.getApiKey().trim())
                        .httpOptions(HttpOptions.builder()
                                .timeout(Math.max(5, properties.getTimeoutSeconds()) * 1000)
                                .build())
                        .build()
                : null;
    }

    public boolean isConfigured() {
        return properties.isConfigured();
    }

    public GoogleGenAiCompletionResult generateChatCompletion(List<GoogleGenAiMessage> messages) {
        if (!properties.isConfigured()) {
            throw new AiServiceException("La integración con Google GenAI no está configurada en el servidor.");
        }

        try {
            String systemInstruction = messages.stream()
                    .filter(message -> "system".equals(message.role()))
                    .map(GoogleGenAiMessage::content)
                    .findFirst()
                    .orElse(null);
            List<Content> contents = new ArrayList<>();
            for (GoogleGenAiMessage message : messages) {
                if (!"system".equals(message.role())) {
                    String role = "assistant".equals(message.role()) ? "model" : "user";
                    contents.add(Content.builder()
                            .role(role)
                            .parts(Part.fromText(message.content()))
                            .build());
                }
            }

            GenerateContentConfig.Builder configBuilder = GenerateContentConfig.builder()
                    .maxOutputTokens(properties.getMaxOutputTokens())
                    .temperature((float) properties.getTemperature());
            if (systemInstruction != null && !systemInstruction.isBlank()) {
                configBuilder.systemInstruction(Content.builder()
                        .parts(Part.fromText(systemInstruction))
                        .build());
            }

            GenerateContentResponse response = client.models.generateContent(
                    properties.getModel(), contents, configBuilder.build());
            String content = response.text() == null ? "" : response.text().trim();
            if (content.isEmpty()) {
                throw new AiServiceException("Google GenAI no generó contenido textual.");
            }

            Integer totalTokens = response.usageMetadata()
                    .flatMap(usage -> usage.totalTokenCount())
                    .orElse(null);

            return new GoogleGenAiCompletionResult(content, totalTokens);
        } catch (ApiException ex) {
            if (ex.code() == 429) {
                log.warn("Google GenAI rate limit / quota exceeded ({})", ex.code());
                throw new AiServiceException("Límite de consumo de Google GenAI alcanzado temporalmente.", true, ex);
            }
            log.error("Google GenAI API error ({}): {}", ex.code(), ex.message());
            throw new AiServiceException("Error de comunicación o credenciales con Google GenAI.", ex);
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected Google GenAI integration error: {}", ex.getMessage(), ex);
            throw new AiServiceException("Error inesperado al procesar la respuesta con IA.", ex);
        }
    }

    @PreDestroy
    public void close() {
        if (client != null) {
            client.close();
        }
    }
}
