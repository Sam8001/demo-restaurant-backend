package com.example.demo_restaurant.config;

import com.example.demo_restaurant.websocket.OrderSocketHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
public class OrderWebSocketConfig implements WebSocketConfigurer {
    private final OrderSocketHandler handler;
    private final String[] allowedOrigins;

    public OrderWebSocketConfig(OrderSocketHandler handler,
            @Value("${app.cors.allowed-origins:http://localhost:5173,http://127.0.0.1:5173}") String[] allowedOrigins) {
        this.handler = handler;
        this.allowedOrigins = allowedOrigins;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/orders").setAllowedOrigins(allowedOrigins);
    }
}