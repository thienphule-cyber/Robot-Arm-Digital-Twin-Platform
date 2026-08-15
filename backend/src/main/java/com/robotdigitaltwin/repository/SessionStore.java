package com.robotdigitaltwin.repository;

import com.robotdigitaltwin.model.SimulationSession;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * In-memory store for SimulationSessions.
 *
 * Thread-safe: all mutations are synchronised.
 * Designed to be swapped for a Spring Data JPA repository
 * when PostgreSQL is introduced.
 */
public class SessionStore {

    private final List<SimulationSession> store;

    public SessionStore() {
        this.store = new ArrayList<>();
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Saves or updates a session.
     * If a session with the same id already exists it is replaced.
     *
     * @param session the session to persist
     */
    public synchronized void save(SimulationSession session) {
        store.removeIf(s -> s.getId() == session.getId());
        store.add(session);
    }

    /**
     * Removes all sessions.
     */
    public synchronized void clear() {
        store.clear();
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    /**
     * Returns all sessions ordered by startTimeMs ascending.
     */
    public synchronized List<SimulationSession> findAll() {
        return store.stream()
                .sorted((a, b) -> Long.compare(a.getStartTimeMs(),
                        b.getStartTimeMs()))
                .collect(java.util.stream.Collectors.toUnmodifiableList());
    }

    /**
     * Returns a session by id.
     *
     * @param id session identifier
     * @return Optional containing the session if found
     */
    public synchronized Optional<SimulationSession> findById(long id) {
        return store.stream()
                .filter(s -> s.getId() == id)
                .findFirst();
    }

    public synchronized int     size()    { return store.size(); }
    public synchronized boolean isEmpty() { return store.isEmpty(); }
}