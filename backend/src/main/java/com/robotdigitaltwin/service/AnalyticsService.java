package com.robotdigitaltwin.service;

import com.robotdigitaltwin.analytics.AnalyticsEngine;
import com.robotdigitaltwin.logging.DataLogger;
import com.robotdigitaltwin.logging.SessionManager;
import com.robotdigitaltwin.model.AnalyticsReport;
import com.robotdigitaltwin.model.JointMeasurement;
import com.robotdigitaltwin.model.SimulationSession;
import com.robotdigitaltwin.model.TelemetrySnapshot;
import com.robotdigitaltwin.repository.MeasurementStore;
import com.robotdigitaltwin.repository.SessionStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Application-layer service for Phase 7 data logging and analytics.
 *
 * Orchestrates:
 *   SessionManager  — session lifecycle
 *   DataLogger      — snapshot → JointMeasurement persistence
 *   AnalyticsEngine — raw measurements → AnalyticsReport
 *
 * Called by TelemetryService on every tick via snapshot listener.
 */
@Service
public class AnalyticsService {

    private final SessionManager   sessionManager;
    private final DataLogger       dataLogger;
    private final AnalyticsEngine  analyticsEngine;
    private final SessionStore     sessionStore;
    private final MeasurementStore measurementStore;

    public AnalyticsService(TelemetryService telemetryService) {
        this.measurementStore = new MeasurementStore();
        this.sessionStore     = new SessionStore();
        this.sessionManager   = new SessionManager(sessionStore);
        this.dataLogger       = new DataLogger(measurementStore, sessionManager);
        this.analyticsEngine  = new AnalyticsEngine();

        // Register as telemetry listener
        telemetryService.setSnapshotListener(this::onSnapshot);
    }

    // ── Snapshot listener ─────────────────────────────────────────────────────

    private void onSnapshot(TelemetrySnapshot snapshot) {
        dataLogger.log(snapshot);
    }

    // ── Session lifecycle ─────────────────────────────────────────────────────

    /**
     * Starts a new logging session.
     *
     * @return the created SimulationSession
     */
    public SimulationSession startSession() {
        return sessionManager.start();
    }

    /**
     * Stops the current logging session.
     *
     * @return the stopped session, or null if none was active
     */
    public SimulationSession stopSession() {
        return sessionManager.stop();
    }

    /**
     * Resets the current session and clears its measurements.
     */
    public void resetSession() {
        SimulationSession session = sessionManager.getCurrentSession();
        if (session != null) {
            measurementStore.deleteBySessionId(session.getId());
        }
        sessionManager.reset();
    }

    // ── Analytics queries ─────────────────────────────────────────────────────

    /**
     * Computes and returns an AnalyticsReport for the current session.
     *
     * @return report, or null if no session exists
     */
    public AnalyticsReport getCurrentReport() {
        SimulationSession session = sessionManager.getCurrentSession();
        if (session == null) return null;
        List<JointMeasurement> measurements =
                measurementStore.findBySessionId(session.getId());
        return analyticsEngine.compute(session, measurements);
    }

    /**
     * Computes and returns an AnalyticsReport for a specific session by id.
     *
     * @param sessionId session identifier
     * @return report, or null if session not found
     */
    public AnalyticsReport getReportForSession(long sessionId) {
        Optional<SimulationSession> session = sessionStore.findById(sessionId);
        if (session.isEmpty()) return null;
        List<JointMeasurement> measurements =
                measurementStore.findBySessionId(sessionId);
        return analyticsEngine.compute(session.get(), measurements);
    }

    /**
     * Returns all recorded sessions.
     */
    public List<SimulationSession> getAllSessions() {
        return sessionStore.findAll();
    }

    /**
     * Returns all raw measurements for the current session.
     */
    public List<JointMeasurement> getCurrentMeasurements() {
        return dataLogger.getCurrentMeasurements();
    }

    public SessionManager   getSessionManager()   { return sessionManager; }
    public boolean          hasActiveSession()     { return sessionManager.hasActiveSession(); }
    public SimulationSession getCurrentSession()   { return sessionManager.getCurrentSession(); }
}