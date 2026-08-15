package com.robotdigitaltwin.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketSession;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the set of active WebSocket sessions.
 *
 * Thread-safe: sessions are added/removed from concurrent connection
 * and disconnection events while being iterated by the broadcast thread.
 */
@Component
public class WebSocketSessionManager {

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    public void add(WebSocketSession session) {
        sessions.add(session);
    }

    public void remove(WebSocketSession session) {
        sessions.remove(session);
    }

    public Set<WebSocketSession> getSessions() {
        return sessions;
    }

    public int getSessionCount() {
        return sessions.size();
    }
}