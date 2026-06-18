package com.relatos.comms.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.relatos.comms.dto.SupportClientMessage;
import com.relatos.comms.dto.SupportServerMessage;
import com.relatos.comms.service.GeminiSupportService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class SupportChatHandler extends TextWebSocketHandler {
    private final ObjectMapper objectMapper;
    private final GeminiSupportService geminiSupportService;

    public SupportChatHandler(ObjectMapper objectMapper, GeminiSupportService geminiSupportService) {
        this.objectMapper = objectMapper;
        this.geminiSupportService = geminiSupportService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        session.sendMessage(asMessage(SupportServerMessage.assistant("Conexión establecida con soporte. Cuéntame qué necesitas.")));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            SupportClientMessage clientMessage = objectMapper.readValue(message.getPayload(), SupportClientMessage.class);
            if (clientMessage.getMessage() == null || clientMessage.getMessage().isBlank()) {
                session.sendMessage(asMessage(SupportServerMessage.error("Debes enviar un mensaje no vacío.")));
                return;
            }

            String reply = geminiSupportService.replyTo(clientMessage.getMessage().trim());
            session.sendMessage(asMessage(SupportServerMessage.assistant(reply)));
        } catch (Exception exception) {
            session.sendMessage(asMessage(SupportServerMessage.error("No fue posible procesar tu mensaje en este momento.")));
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        if (session.isOpen()) {
            session.sendMessage(asMessage(SupportServerMessage.error("La conexión del chat presentó un problema.")));
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        // No cleanup required for the current chat handler.
    }

    private TextMessage asMessage(SupportServerMessage payload) throws Exception {
        return new TextMessage(objectMapper.writeValueAsString(payload));
    }
}
