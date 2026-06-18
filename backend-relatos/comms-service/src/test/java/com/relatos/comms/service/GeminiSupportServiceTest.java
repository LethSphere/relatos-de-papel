package com.relatos.comms.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.relatos.comms.dto.BookContextResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GeminiSupportServiceTest {
    @Mock
    private RestTemplate internalRestTemplate;

    @Mock
    private RestTemplate externalRestTemplate;

    private BookContextResponse sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new BookContextResponse();
        sampleBook.setId(1L);
        sampleBook.setTitle("Relatos de Papel Vol. 1");
        sampleBook.setAuthor("Lucía Martín");
        sampleBook.setCategory("Fantasía");
        sampleBook.setPrice(new BigDecimal("13.35"));
    }

    @Test
    void replyToReturnsFallbackWithCatalogueContextWhenGeminiKeyIsMissing() {
        when(internalRestTemplate.exchange(
                eq("http://catalogue-service/books/search?title={title}"),
                eq(HttpMethod.GET),
                eq(null),
                any(ParameterizedTypeReference.class),
                eq("fantasía")
        )).thenReturn(ResponseEntity.ok(List.of(sampleBook)));

        GeminiSupportService service = new GeminiSupportService(internalRestTemplate, externalRestTemplate, "", "gemini-1.5-flash");

        String response = service.replyTo("fantasía");

        assertThat(response).contains("Gemini no está configurado");
        assertThat(response).contains("Relatos de Papel Vol. 1");
        assertThat(response).contains("Lucía Martín");
    }

    @Test
    void replyToReturnsOperationalFallbackWhenNoCatalogueContextExists() {
        when(internalRestTemplate.exchange(
                eq("http://catalogue-service/books/search?title={title}"),
                eq(HttpMethod.GET),
                eq(null),
                any(ParameterizedTypeReference.class),
                eq("consulta desconocida")
        )).thenReturn(ResponseEntity.ok(List.of()));

        when(internalRestTemplate.exchange(
                eq("http://catalogue-service/books"),
                eq(HttpMethod.GET),
                eq(null),
                any(ParameterizedTypeReference.class)
        )).thenReturn(ResponseEntity.ok(List.of()));

        GeminiSupportService service = new GeminiSupportService(internalRestTemplate, externalRestTemplate, "", "gemini-1.5-flash");

        String response = service.replyTo("consulta desconocida");

        assertThat(response).contains("no encontré coincidencias de catálogo");
    }

    @Test
    void replyToReturnsGeminiTextWhenApiCallSucceeds() throws Exception {
        when(internalRestTemplate.exchange(
                eq("http://catalogue-service/books/search?title={title}"),
                eq(HttpMethod.GET),
                eq(null),
                any(ParameterizedTypeReference.class),
                eq("pedido")
        )).thenReturn(ResponseEntity.ok(List.of(sampleBook)));

        String geminiJson = new ObjectMapper().writeValueAsString(
                java.util.Map.of(
                        "candidates", List.of(
                                java.util.Map.of(
                                        "content", java.util.Map.of(
                                                "parts", List.of(java.util.Map.of("text", "Respuesta de Gemini"))
                                        )
                                )
                        )
                )
        );

        when(externalRestTemplate.exchange(
                eq("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=test-key"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(com.fasterxml.jackson.databind.JsonNode.class)
        )).thenReturn(new ResponseEntity<>(new ObjectMapper().readTree(geminiJson), HttpStatus.OK));

        GeminiSupportService service = new GeminiSupportService(internalRestTemplate, externalRestTemplate, "test-key", "gemini-1.5-flash");

        String response = service.replyTo("pedido");

        assertThat(response).isEqualTo("Respuesta de Gemini");
    }

    @Test
    void replyToReturnsFriendlyErrorWhenGeminiCallFails() {
        when(internalRestTemplate.exchange(
                eq("http://catalogue-service/books/search?title={title}"),
                eq(HttpMethod.GET),
                eq(null),
                any(ParameterizedTypeReference.class),
                eq("pedido")
        )).thenReturn(ResponseEntity.ok(List.of(sampleBook)));

        when(externalRestTemplate.exchange(
                eq("https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=test-key"),
                eq(HttpMethod.POST),
                any(HttpEntity.class),
                eq(com.fasterxml.jackson.databind.JsonNode.class)
        )).thenThrow(new RuntimeException("boom"));

        GeminiSupportService service = new GeminiSupportService(internalRestTemplate, externalRestTemplate, "test-key", "gemini-1.5-flash");

        String response = service.replyTo("pedido");

        assertThat(response).contains("No fue posible consultar al asistente");
    }
}
