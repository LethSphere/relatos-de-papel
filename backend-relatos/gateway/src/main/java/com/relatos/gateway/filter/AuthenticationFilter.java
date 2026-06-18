package com.relatos.gateway.filter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.relatos.gateway.dto.AuthValidateRequest;
import com.relatos.gateway.dto.AuthValidateResponse;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class AuthenticationFilter implements GlobalFilter, Ordered {
    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    public AuthenticationFilter(WebClient.Builder webClientBuilder, ObjectMapper objectMapper) {
        this.webClient = webClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        if (isPublic(request)) {
            return chain.filter(exchange);
        }

        String authorization = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return unauthorized(exchange, "Debe enviar Authorization: Bearer <opaqueToken>");
        }

        String opaqueToken = authorization.substring(7).trim();
        if (opaqueToken.isBlank()) {
            return unauthorized(exchange, "El token opaco no puede estar vacío");
        }

        return webClient.post()
                .uri("http://users-service/auth/validate")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(new AuthValidateRequest(opaqueToken))
                .retrieve()
                .bodyToMono(AuthValidateResponse.class)
                .flatMap(validation -> {
                    if (!validation.isValid() || validation.getJwt() == null || validation.getJwt().isBlank()) {
                        return unauthorized(exchange, "El token opaco no es válido");
                    }

                    ServerHttpRequest mutatedRequest = request.mutate()
                            .header("accessToken", validation.getJwt())
                            .build();
                    return chain.filter(exchange.mutate().request(mutatedRequest).build());
                })
                .onErrorResume(exception -> unauthorized(exchange, "No fue posible validar el token opaco"));
    }

    private boolean isPublic(ServerHttpRequest request) {
        String path = request.getURI().getPath();
        HttpMethod method = request.getMethod();

        if (method == HttpMethod.OPTIONS) {
            return true;
        }

        if (path.startsWith("/actuator") || path.startsWith("/api/auth/") || path.equals("/ws/support")) {
            return true;
        }

        if (method == HttpMethod.GET && path.equals("/api/comms/health")) {
            return true;
        }

        return method == HttpMethod.GET && path.startsWith("/api/catalogue/");
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        byte[] payload = toJson(message);
        return exchange.getResponse()
                .writeWith(Mono.just(exchange.getResponse().bufferFactory().wrap(payload)));
    }

    private byte[] toJson(String message) {
        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("timestamp", Instant.now().toString());
            body.put("status", HttpStatus.UNAUTHORIZED.value());
            body.put("error", HttpStatus.UNAUTHORIZED.getReasonPhrase());
            body.put("message", message);
            return objectMapper.writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
        } catch (JsonProcessingException exception) {
            return "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"No autorizado\"}".getBytes(StandardCharsets.UTF_8);
        }
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
