package com.robotdigitaltwin.websocket;

import com.robotdigitaltwin.service.TelemetryService;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * WebSocket handler for the /ws/telemetry endpoint.
 *
 * Delegates session management and broadcasting to TelemetryService.
 * On each connection, TelemetryService immediately sends the latest
 * snapshot so the client sees data without waiting for the next tick.
 */
@Component
public class TelemetryWebSocketHandler extends TextWebSocketHandler {

    private final TelemetryService telemetryService;

    public TelemetryWebSocketHandler(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        telemetryService.addSession(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session,
                                    CloseStatus status) {
        telemetryService.removeSession(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session,
                                    Throwable exception) {
        telemetryService.removeSession(session);
    }
}