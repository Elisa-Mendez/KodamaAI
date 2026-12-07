package com.kodama.ai.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.kodama.ai.config.OpenAiProperties;
import com.kodama.ai.exception.AiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class OpenAiClient {

    private static final Logger log = LoggerFactory.getLogger(OpenAiClient.class);

    private final OpenAiProperties properties;
    private final RestClient restClient;

    public OpenAiClient(OpenAiProperties properties) {
        this.properties = properties;
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        int timeoutMs = (int) Duration.ofSeconds(Math.max(5, properties.getTimeoutSeconds())).toMillis();
        requestFactory.setConnectTimeout(timeoutMs);
        requestFactory.setReadTimeout(timeoutMs);

        String baseUrl = properties.getBaseUrl() != null ? properties.getBaseUrl().replaceAll("/+$", "") : "https://api.openai.com/v1";
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    public boolean isConfigured() {
        return properties.isConfigured();
    }

    public OpenAiCompletionResult generateChatCompletion(List<OpenAiMessage> messages) {
        if (!properties.isConfigured()) {
            throw new AiServiceException("La integración con OpenAI no está configurada en el servidor.");
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", properties.getModel());
        body.put("messages", messages);
        body.put("max_tokens", properties.getMaxTokens());
        body.put("temperature", properties.getTemperature());

        try {
            JsonNode response = restClient.post()
                    .uri("/chat/completions")
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + properties.getApiKey().trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null || !response.has("choices") || response.get("choices").isEmpty()) {
                throw new AiServiceException("OpenAI devolvió una respuesta vacía.");
            }

            String content = response.path("choices").get(0).path("message").path("content").asText("").trim();
            if (content.isEmpty()) {
                throw new AiServiceException("OpenAI no generó contenido textual.");
            }

            Integer totalTokens = response.has("usage") && response.get("usage").has("total_tokens")
                    ? response.get("usage").get("total_tokens").asInt()
                    : null;

            return new OpenAiCompletionResult(content, totalTokens);

        } catch (HttpClientErrorException.TooManyRequests ex) {
            log.warn("OpenAI rate limit / quota exceeded (429)");
            throw new AiServiceException("Límite de consumo de OpenAI alcanzado temporalmente.", true, ex);
        } catch (HttpClientErrorException ex) {
            log.error("OpenAI client error ({}): {}", ex.getStatusCode(), ex.getStatusText());
            throw new AiServiceException("Error de comunicación o credenciales con OpenAI.", ex);
        } catch (HttpServerErrorException ex) {
            log.error("OpenAI server error ({}): {}", ex.getStatusCode(), ex.getStatusText());
            throw new AiServiceException("El servicio de OpenAI presenta una interrupción temporal.", ex);
        } catch (ResourceAccessException ex) {
            log.error("OpenAI connection/timeout error: {}", ex.getMessage());
            throw new AiServiceException("Tiempo de espera agotado al contactar OpenAI.", ex);
        } catch (AiServiceException ex) {
            throw ex;
        } catch (Exception ex) {
            log.error("Unexpected OpenAI integration error: {}", ex.getMessage(), ex);
            throw new AiServiceException("Error inesperado al procesar la respuesta con IA.", ex);
        }
    }
}
