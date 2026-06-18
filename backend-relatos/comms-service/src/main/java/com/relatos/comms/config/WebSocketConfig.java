package com.relatos.comms.config;

import com.relatos.comms.websocket.SupportChatHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {
    private final SupportChatHandler supportChatHandler;
    private final String frontendOrigin;

    public WebSocketConfig(SupportChatHandler supportChatHandler, @Value("${app.frontend-origin}") String frontendOrigin) {
        this.supportChatHandler = supportChatHandler;
        this.frontendOrigin = frontendOrigin;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(supportChatHandler, "/ws/support")
                .setAllowedOrigins(frontendOrigin);
    }
}
