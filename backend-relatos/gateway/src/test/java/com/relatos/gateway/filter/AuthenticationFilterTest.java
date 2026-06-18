package com.relatos.gateway.filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;

import static org.assertj.core.api.Assertions.assertThat;

class AuthenticationFilterTest {
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void publicCatalogueRequestBypassesAuthentication() {
        AuthenticationFilter filter = new AuthenticationFilter(WebClient.builder(), objectMapper);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/catalogue/books").build()
        );

        AtomicReference<String> accessToken = new AtomicReference<>();
        GatewayFilterChain chain = serverWebExchange -> {
            accessToken.set(serverWebExchange.getRequest().getHeaders().getFirst("accessToken"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isNull();
        assertThat(accessToken.get()).isNull();
    }

    @Test
    void protectedRequestWithoutBearerReturnsUnauthorized() {
        AuthenticationFilter filter = new AuthenticationFilter(WebClient.builder(), objectMapper);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/orders/me").build()
        );

        filter.filter(exchange, serverWebExchange -> Mono.empty()).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void protectedRequestWithValidOpaqueTokenAddsInternalAccessToken() {
        ExchangeFunction exchangeFunction = clientRequest -> Mono.just(
                ClientResponse.create(HttpStatus.OK)
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .body("{\"valid\":true,\"jwt\":\"internal-jwt-token\"}")
                        .build()
        );
        AuthenticationFilter filter = new AuthenticationFilter(WebClient.builder().exchangeFunction(exchangeFunction), objectMapper);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/orders/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer opaque-token")
                        .build()
        );

        AtomicReference<String> accessToken = new AtomicReference<>();
        GatewayFilterChain chain = serverWebExchange -> {
            accessToken.set(serverWebExchange.getRequest().getHeaders().getFirst("accessToken"));
            return Mono.empty();
        };

        filter.filter(exchange, chain).block();

        assertThat(exchange.getResponse().getStatusCode()).isNull();
        assertThat(accessToken.get()).isEqualTo("internal-jwt-token");
    }

    @Test
    void protectedRequestWithInvalidValidationResponseReturnsUnauthorized() {
        ExchangeFunction exchangeFunction = clientRequest -> Mono.just(
                ClientResponse.create(HttpStatus.OK)
                        .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                        .body("{\"valid\":false,\"jwt\":\"\"}")
                        .build()
        );
        AuthenticationFilter filter = new AuthenticationFilter(WebClient.builder().exchangeFunction(exchangeFunction), objectMapper);
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("/api/orders/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer opaque-token")
                        .build()
        );

        filter.filter(exchange, serverWebExchange -> Mono.empty()).block();

        assertThat(exchange.getResponse().getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        String body = DataBufferUtils.join(exchange.getResponse().getBody())
                .map(dataBuffer -> {
                    byte[] bytes = new byte[dataBuffer.readableByteCount()];
                    dataBuffer.read(bytes);
                    DataBufferUtils.release(dataBuffer);
                    return new String(bytes, StandardCharsets.UTF_8);
                })
                .defaultIfEmpty("")
                .block();
        assertThat(body).contains("El token opaco no es válido");
    }
}
