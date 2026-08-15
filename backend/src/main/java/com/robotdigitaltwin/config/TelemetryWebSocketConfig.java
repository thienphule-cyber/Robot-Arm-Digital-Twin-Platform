package com.robotdigitaltwin.config;

import com.robotdigitaltwin.websocket.TelemetryWebSocketHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * Registers the telemetry WebSocket endpoint at /ws/telemetry.
 *
 * The frontend connects via:
 *   const ws = new WebSocket('ws://localhost:8080/ws/telemetry');
 *
 * Note: Spring supports multiple WebSocketConfigurer beans.
 * This config registers /ws/telemetry independently of
 * WebSocketConfig which registers /ws/simulation.
 */
@Configuration
@EnableWebSocket
public class TelemetryWebSocketConfig implements WebSocketConfigurer {

    private final TelemetryWebSocketHandler telemetryWebSocketHandler;

    public TelemetryWebSocketConfig(
            TelemetryWebSocketHandler telemetryWebSocketHandler) {
        this.telemetryWebSocketHandler = telemetryWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(telemetryWebSocketHandler, "/ws/telemetry")
                .setAllowedOrigins("*");
    }
}