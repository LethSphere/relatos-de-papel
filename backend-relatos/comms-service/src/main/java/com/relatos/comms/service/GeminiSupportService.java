package com.relatos.comms.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.relatos.comms.dto.BookContextResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiSupportService {
    private static final Logger LOGGER = LoggerFactory.getLogger(GeminiSupportService.class);

    private final RestTemplate internalRestTemplate;
    private final RestTemplate externalRestTemplate;
    private final String apiKey;
    private final String model;

    public GeminiSupportService(
            @Qualifier("internalRestTemplate") RestTemplate internalRestTemplate,
            @Qualifier("externalRestTemplate") RestTemplate externalRestTemplate,
            @Value("${app.gemini.api-key}") String apiKey,
            @Value("${app.gemini.model}") String model
    ) {
        this.internalRestTemplate = internalRestTemplate;
        this.externalRestTemplate = externalRestTemplate;
        this.apiKey = apiKey;
        this.model = model;
    }

    public String replyTo(String userMessage) {
        List<BookContextResponse> books = fetchCatalogueContext(userMessage);
        if (apiKey == null || apiKey.isBlank()) {
            return buildFallbackResponse(books);
        }

        try {
            String prompt = buildPrompt(userMessage, books);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("contents", List.of(Map.of("parts", List.of(Map.of("text", prompt)))));
            payload.put("generationConfig", Map.of("temperature", 0.4, "maxOutputTokens", 350));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<JsonNode> response = externalRestTemplate.exchange(
                    "https://generativelanguage.googleapis.com/v1beta/models/" + model + ":generateContent?key=" + apiKey,
                    HttpMethod.POST,
                    new HttpEntity<>(payload, headers),
                    JsonNode.class
            );

            JsonNode root = response.getBody();
            String text = root == null ? null : root.path("candidates").path(0).path("content").path("parts").path(0).path("text").asText();
            if (text == null || text.isBlank()) {
                return "No pude generar una respuesta útil en este momento. Intenta reformular tu consulta.";
            }
            return text.trim();
        } catch (Exception exception) {
            LOGGER.error("Gemini support request failed", exception);
            return "No fue posible consultar al asistente en este momento. Intenta de nuevo en unos minutos.";
        }
    }

    private List<BookContextResponse> fetchCatalogueContext(String userMessage) {
        try {
            ResponseEntity<List<BookContextResponse>> response = internalRestTemplate.exchange(
                    "http://catalogue-service/books/search?title={title}",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {},
                    userMessage
            );
            List<BookContextResponse> books = response.getBody();
            if (books != null && !books.isEmpty()) {
                return books.stream().limit(3).toList();
            }
        } catch (Exception exception) {
            LOGGER.warn("Could not fetch title-matched catalogue context", exception);
        }

        try {
            ResponseEntity<List<BookContextResponse>> response = internalRestTemplate.exchange(
                    "http://catalogue-service/books",
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<>() {}
            );
            List<BookContextResponse> books = response.getBody();
            return books == null ? List.of() : books.stream().limit(3).toList();
        } catch (Exception exception) {
            LOGGER.warn("Could not fetch fallback catalogue context", exception);
            return List.of();
        }
    }

    private String buildPrompt(String userMessage, List<BookContextResponse> books) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Actúa como agente de atención al cliente de la librería Relatos de Papel. ");
        prompt.append("Responde en español, con tono claro y breve. ");
        prompt.append("Si no sabes algo, dilo y ofrece una alternativa.\n\n");
        prompt.append("Consulta del usuario: ").append(userMessage).append("\n\n");
        prompt.append("Contexto de catálogo disponible:\n");
        if (books.isEmpty()) {
            prompt.append("- No hay coincidencias directas disponibles.\n");
        } else {
            books.forEach(book -> prompt
                    .append("- ")
                    .append(book.getTitle())
                    .append(" | ")
                    .append(book.getAuthor())
                    .append(" | ")
                    .append(book.getCategory())
                    .append(" | ")
                    .append(book.getPrice())
                    .append(" EUR\n"));
        }
        return prompt.toString();
    }

    private String buildFallbackResponse(List<BookContextResponse> books) {
        if (books.isEmpty()) {
            return "El chat está operativo, pero Gemini no está configurado y no encontré coincidencias de catálogo para tu consulta.";
        }

        StringBuilder response = new StringBuilder("Gemini no está configurado. Como referencia rápida, estos títulos podrían interesarte:\n");
        books.forEach(book -> response
                .append("- ")
                .append(book.getTitle())
                .append(" por ")
                .append(book.getAuthor())
                .append(" (")
                .append(book.getCategory())
                .append(", ")
                .append(book.getPrice())
                .append(" EUR)\n"));
        return response.toString().trim();
    }
}
