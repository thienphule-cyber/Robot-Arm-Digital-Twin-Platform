package com.robotdigitaltwin.logging;

import com.robotdigitaltwin.model.JointMeasurement;
import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.SimulationSession;
import com.robotdigitaltwin.model.TelemetrySnapshot;
import com.robotdigitaltwin.repository.MeasurementStore;

import java.util.List;

/**
 * Converts TelemetrySnapshots into JointMeasurements and persists them.
 *
 * Called by AnalyticsService on every tick when a session is active.
 * Each snapshot produces 6 JointMeasurements (one per joint).
 */
public class DataLogger {

    private final MeasurementStore measurementStore;
    private final SessionManager   sessionManager;

    public DataLogger(MeasurementStore measurementStore,
                      SessionManager sessionManager) {
        this.measurementStore = measurementStore;
        this.sessionManager   = sessionManager;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Logs all joint measurements from a TelemetrySnapshot.
     * No-op if no session is active.
     *
     * @param snapshot TelemetrySnapshot from the sensor hub
     */
    public void log(TelemetrySnapshot snapshot) {
        if (snapshot == null) return;
        SimulationSession session = sessionManager.getCurrentSession();
        if (session == null || !"ACTIVE".equals(session.getStatus())) return;

        List<JointTelemetry> joints = snapshot.getJoints();
        if (joints == null) return;

        for (JointTelemetry jt : joints) {
            JointMeasurement m = new JointMeasurement(
                    session.getId(),
                    snapshot.getTickCount(),
                    snapshot.getTimestampMs(),
                    jt.getJointId(),
                    jt.getName(),
                    jt.getPositionDeg(),
                    jt.getVelocityDps(),
                    jt.getAccelerationDps2(),
                    jt.getTemperatureC(),
                    jt.getCurrentA(),
                    snapshot.getRobotStatus()
            );
            measurementStore.save(m);
        }

        session.incrementTicks();
    }

    /**
     * Returns all measurements stored for the current session.
     *
     * @return list of JointMeasurements, empty if no session
     */
    public List<JointMeasurement> getCurrentMeasurements() {
        SimulationSession session = sessionManager.getCurrentSession();
        if (session == null) return List.of();
        return measurementStore.findBySessionId(session.getId());
    }

    public MeasurementStore getMeasurementStore() { return measurementStore; }
}