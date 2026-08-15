package com.robotdigitaltwin.repository;

import com.robotdigitaltwin.model.JointMeasurement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * In-memory store for JointMeasurements.
 *
 * Thread-safe: all mutations are synchronised.
 * Designed to be swapped for a Spring Data JPA repository
 * when PostgreSQL is introduced.
 *
 * Memory management:
 *   Maximum MAX_SIZE measurements are retained (oldest discarded).
 */
public class MeasurementStore {

    private static final int MAX_SIZE = 100_000;

    private final List<JointMeasurement> store;

    public MeasurementStore() {
        this.store = new ArrayList<>();
    }

    // ── Write ─────────────────────────────────────────────────────────────────

    /**
     * Saves one measurement. Evicts the oldest if MAX_SIZE is reached.
     *
     * @param measurement the measurement to persist
     */
    public synchronized void save(JointMeasurement measurement) {
        if (store.size() >= MAX_SIZE) {
            store.remove(0);
        }
        store.add(measurement);
    }

    /**
     * Removes all measurements belonging to the given session.
     *
     * @param sessionId session to clear
     */
    public synchronized void deleteBySessionId(long sessionId) {
        store.removeIf(m -> m.getSessionId() == sessionId);
    }

    /**
     * Removes all measurements.
     */
    public synchronized void clear() {
        store.clear();
    }

    // ── Read ──────────────────────────────────────────────────────────────────

    /**
     * Returns all measurements for a given session, ordered by tickCount.
     *
     * @param sessionId session identifier
     * @return unmodifiable list of matching measurements
     */
    public synchronized List<JointMeasurement> findBySessionId(long sessionId) {
        return store.stream()
                .filter(m -> m.getSessionId() == sessionId)
                .sorted((a, b) -> Long.compare(a.getTickCount(), b.getTickCount()))
                .collect(Collectors.toUnmodifiableList());
    }

    /**
     * Returns all measurements for a given session and joint.
     *
     * @param sessionId session identifier
     * @param jointId   joint index 1–6
     * @return unmodifiable list
     */
    public synchronized List<JointMeasurement> findBySessionAndJoint(
            long sessionId, int jointId) {
        return store.stream()
                .filter(m -> m.getSessionId() == sessionId
                        && m.getJointId() == jointId)
                .sorted((a, b) -> Long.compare(a.getTickCount(), b.getTickCount()))
                .collect(Collectors.toUnmodifiableList());
    }

    public synchronized int  size()    { return store.size(); }
    public synchronized boolean isEmpty() { return store.isEmpty(); }
}