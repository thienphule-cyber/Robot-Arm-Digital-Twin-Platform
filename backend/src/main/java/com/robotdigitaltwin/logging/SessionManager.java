package com.robotdigitaltwin.logging;

import com.robotdigitaltwin.model.SimulationSession;
import com.robotdigitaltwin.repository.SessionStore;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Manages the lifecycle of SimulationSessions.
 *
 * One session is active at a time.
 * start() creates a new session.
 * stop()  finalises the current session.
 * reset() clears the current session and starts fresh.
 */
public class SessionManager {

    private final SessionStore   sessionStore;
    private final AtomicLong     idCounter;
    private volatile SimulationSession currentSession;

    public SessionManager(SessionStore sessionStore) {
        this.sessionStore   = sessionStore;
        this.idCounter      = new AtomicLong(1);
        this.currentSession = null;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /**
     * Starts a new logging session.
     * If a session is already active it is stopped first.
     *
     * @return the new SimulationSession
     */
    public synchronized SimulationSession start() {
        if (currentSession != null
                && "ACTIVE".equals(currentSession.getStatus())) {
            stop();
        }
        SimulationSession session = new SimulationSession(
                idCounter.getAndIncrement(),
                System.currentTimeMillis()
        );
        currentSession = session;
        sessionStore.save(session);
        return session;
    }

    /**
     * Stops and finalises the current session.
     *
     * @return the stopped session, or null if none was active
     */
    public synchronized SimulationSession stop() {
        if (currentSession == null) return null;
        currentSession.setEndTimeMs(System.currentTimeMillis());
        currentSession.setStatus("STOPPED");
        return currentSession;
    }

    /**
     * Resets the current session (clears without saving a new one).
     */
    public synchronized void reset() {
        if (currentSession != null) {
            currentSession.setStatus("RESET");
            currentSession = null;
        }
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public SimulationSession getCurrentSession() { return currentSession; }
    public boolean           hasActiveSession()  {
        return currentSession != null
                && "ACTIVE".equals(currentSession.getStatus());
    }
}