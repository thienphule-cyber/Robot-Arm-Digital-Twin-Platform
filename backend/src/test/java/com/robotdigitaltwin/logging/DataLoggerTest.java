package com.robotdigitaltwin.logging;

import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.TelemetrySnapshot;
import com.robotdigitaltwin.repository.MeasurementStore;
import com.robotdigitaltwin.repository.SessionStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DataLoggerTest {

    private DataLogger       logger;
    private MeasurementStore measurementStore;
    private SessionManager   sessionManager;

    @BeforeEach
    void setUp() {
        measurementStore = new MeasurementStore();
        sessionManager   = new SessionManager(new SessionStore());
        logger           = new DataLogger(measurementStore, sessionManager);
    }

    private TelemetrySnapshot makeSnapshot() {
        List<JointTelemetry> joints = List.of(
            new JointTelemetry(1, "J1", 10, 5, 1, 27, 0.5),
            new JointTelemetry(2, "J2", 20, 8, 2, 28, 0.6),
            new JointTelemetry(3, "J3", 30, 6, 1, 26, 0.4),
            new JointTelemetry(4, "J4",  0, 0, 0, 25, 0.2),
            new JointTelemetry(5, "J5",  0, 0, 0, 25, 0.2),
            new JointTelemetry(6, "J6",  0, 0, 0, 25, 0.2)
        );
        return new TelemetrySnapshot(System.currentTimeMillis(), 1, joints, "IDLE");
    }

    @Test
    void log_withNoActiveSession_doesNotStore() {
        logger.log(makeSnapshot());
        assertTrue(measurementStore.isEmpty());
    }

    @Test
    void log_withActiveSession_storesSixMeasurements() {
        sessionManager.start();
        logger.log(makeSnapshot());
        assertEquals(6, measurementStore.size());
    }

    @Test
    void log_withActiveSession_incrementsTickCount() {
        sessionManager.start();
        long before = sessionManager.getCurrentSession().getTotalTicks();
        logger.log(makeSnapshot());
        assertEquals(before + 1,
                sessionManager.getCurrentSession().getTotalTicks());
    }

    @Test
    void log_nullSnapshot_doesNotThrow() {
        sessionManager.start();
        assertDoesNotThrow(() -> logger.log(null));
    }

    @Test
    void log_afterSessionStopped_doesNotStore() {
        sessionManager.start();
        sessionManager.stop();
        logger.log(makeSnapshot());
        assertTrue(measurementStore.isEmpty());
    }

    @Test
    void getCurrentMeasurements_withActiveSession_returnsMeasurements() {
        sessionManager.start();
        logger.log(makeSnapshot());
        assertFalse(logger.getCurrentMeasurements().isEmpty());
    }

    @Test
    void getCurrentMeasurements_withNoSession_returnsEmpty() {
        assertTrue(logger.getCurrentMeasurements().isEmpty());
    }

    @Test
    void log_multipleSnapshots_accumulatesMeasurements() {
        sessionManager.start();
        logger.log(makeSnapshot());
        logger.log(makeSnapshot());
        logger.log(makeSnapshot());
        assertEquals(18, measurementStore.size()); // 3 ticks × 6 joints
    }
}