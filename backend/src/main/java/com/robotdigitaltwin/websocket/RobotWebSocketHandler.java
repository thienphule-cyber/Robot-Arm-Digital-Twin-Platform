package com.robotdigitaltwin.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.robotdigitaltwin.service.SimulationService;
import com.robotdigitaltwin.simulation.SimulationState;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;

/**
 * WebSocket handler that broadcasts SimulationState to all connected clients.
 *
 * On connection: registers the session and sends the current state immediately.
 * On each simulation tick: receives the state via the listener registered in
 *   SimulationService and broadcasts JSON to all open sessions.
 * On disconnection: removes the session.
 *
 * Message format (JSON):
 * {
 *   "status":    "RUNNING",
 *   "elapsedMs": 1500,
 *   "tickCount": 30,
 *   "progress":  0.30,
 *   "joints": [
 *     { "id": 1, "name": "J1", "angleDeg": 15.0, ... },
 *     ...
 *   ]
 * }
 */
@Component
public class RobotWebSocketHandler extends TextWebSocketHandler {

    private final WebSocketSessionManager sessionManager;
    private final SimulationService       simulationService;
    private final ObjectMapper            objectMapper;

    public RobotWebSocketHandler(WebSocketSessionManager sessionManager,
                                SimulationService simulationService) {
        this.sessionManager    = sessionManager;
        this.simulationService = simulationService;
        this.objectMapper      = new ObjectMapper();

        // Register as simulation tick listener
        simulationService.addStateListener(this::broadcast);
    }

    // ── Connection lifecycle ──────────────────────────────────────────────────

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessionManager.add(session);
        // Send current state immediately on connect
        sendToSession(session, simulationService.getState());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session,
                                    CloseStatus status) {
        sessionManager.remove(session);
    }

    @Override
    public void handleTransportError(WebSocketSession session,
                                    Throwable exception) {
        sessionManager.remove(session);
    }

    // ── Broadcast ─────────────────────────────────────────────────────────────

    /**
     * Sends the SimulationState to all connected sessions.
     * Called by SimulationEngine on every tick via the registered listener.
     *
     * @param state current SimulationState snapshot
     */
    public void broadcast(SimulationState state) {
        if (sessionManager.getSessionCount() == 0) return;

        String json = toJson(state);
        if (json == null) return;

        TextMessage message = new TextMessage(json);

        sessionManager.getSessions().forEach(session -> {
            if (session.isOpen()) {
                sendMessage(session, message);
            } else {
                sessionManager.remove(session);
            }
        });
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void sendToSession(WebSocketSession session, SimulationState state) {
        String json = toJson(state);
        if (json != null) sendMessage(session, new TextMessage(json));
    }

    private void sendMessage(WebSocketSession session, TextMessage message) {
        try {
            synchronized (session) {
                if (session.isOpen()) session.sendMessage(message);
            }
        } catch (IOException e) {
            sessionManager.remove(session);
        }
    }

    private String toJson(SimulationState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            return null;
        }
    }
}