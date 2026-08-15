package com.robotdigitaltwin.analytics;

import com.robotdigitaltwin.model.AnalyticsReport;
import com.robotdigitaltwin.model.JointMeasurement;
import com.robotdigitaltwin.model.JointAnalytics;
import com.robotdigitaltwin.model.SimulationSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsEngineTest {

    private static final double TOL = 1e-6;

    private AnalyticsEngine   engine;
    private SimulationSession session;

    @BeforeEach
    void setUp() {
        engine  = new AnalyticsEngine();
        session = new SimulationSession(1, System.currentTimeMillis());
    }

    private JointMeasurement measurement(int jointId, double pos,
                                          double vel, double temp, double curr) {
        return new JointMeasurement(
                session.getId(), 1, System.currentTimeMillis(),
                jointId, "J" + jointId,
                pos, vel, 0, temp, curr, "IDLE"
        );
    }

    private List<JointMeasurement> sixJointMeasurements(double pos,
                                                         double vel,
                                                         double temp,
                                                         double curr) {
        List<JointMeasurement> list = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            list.add(measurement(i, pos, vel, temp, curr));
        }
        return list;
    }

    // ── Empty / null ──────────────────────────────────────────────────────────

    @Test
    void compute_emptyMeasurements_returnsEmptyReport() {
        AnalyticsReport report = engine.compute(session, List.of());
        assertNotNull(report);
        assertTrue(report.getJointAnalytics().isEmpty());
    }

    @Test
    void compute_nullMeasurements_returnsEmptyReport() {
        AnalyticsReport report = engine.compute(session, null);
        assertNotNull(report);
    }

    // ── Basic statistics ──────────────────────────────────────────────────────

    @Test
    void compute_singleMeasurement_minMaxAvgEqual() {
        List<JointMeasurement> list = List.of(
                measurement(1, 45.0, 10.0, 30.0, 1.5)
        );
        AnalyticsReport report = engine.compute(session, list);
        JointAnalytics ja = report.getJointAnalytics().get(0);

        assertEquals(45.0, ja.getMinPositionDeg(), TOL);
        assertEquals(45.0, ja.getMaxPositionDeg(), TOL);
        assertEquals(45.0, ja.getAvgPositionDeg(), TOL);
    }

    @Test
    void compute_multipleMeasurements_correctMinMaxAvg() {
        List<JointMeasurement> list = List.of(
                measurement(1, 10.0, 5.0, 25.0, 0.5),
                measurement(1, 20.0, 15.0, 35.0, 1.5),
                measurement(1, 30.0, 10.0, 30.0, 1.0)
        );
        AnalyticsReport report = engine.compute(session, list);
        JointAnalytics ja = report.getJointAnalytics().get(0);

        assertEquals(10.0, ja.getMinPositionDeg(), TOL);
        assertEquals(30.0, ja.getMaxPositionDeg(), TOL);
        assertEquals(20.0, ja.getAvgPositionDeg(), TOL);
    }

    @Test
    void compute_sixJoints_allPresent() {
        AnalyticsReport report = engine.compute(session,
                sixJointMeasurements(0, 0, 25, 0.2));
        assertEquals(6, report.getJointAnalytics().size());
    }

    @Test
    void compute_sixJoints_sortedByJointId() {
        AnalyticsReport report = engine.compute(session,
                sixJointMeasurements(0, 0, 25, 0.2));
        List<JointAnalytics> list = report.getJointAnalytics();
        for (int i = 0; i < list.size() - 1; i++) {
            assertTrue(list.get(i).getJointId() < list.get(i + 1).getJointId());
        }
    }

    // ── Session-level summary ─────────────────────────────────────────────────

    @Test
    void compute_maxTemperatureAcrossJoints() {
        List<JointMeasurement> list = List.of(
                measurement(1, 0, 0, 40.0, 0.5),
                measurement(2, 0, 0, 70.0, 0.5),
                measurement(3, 0, 0, 55.0, 0.5),
                measurement(4, 0, 0, 30.0, 0.5),
                measurement(5, 0, 0, 45.0, 0.5),
                measurement(6, 0, 0, 35.0, 0.5)
        );
        AnalyticsReport report = engine.compute(session, list);
        assertEquals(70.0, report.getMaxTemperatureC(), TOL);
    }

    @Test
    void compute_maxCurrentAcrossJoints() {
        List<JointMeasurement> list = List.of(
                measurement(1, 0, 0, 25, 2.0),
                measurement(2, 0, 0, 25, 5.0),
                measurement(3, 0, 0, 25, 1.0),
                measurement(4, 0, 0, 25, 3.0),
                measurement(5, 0, 0, 25, 4.0),
                measurement(6, 0, 0, 25, 0.5)
        );
        AnalyticsReport report = engine.compute(session, list);
        assertEquals(5.0, report.getMaxCurrentA(), TOL);
    }

    @Test
    void compute_sessionAttachedToReport() {
        AnalyticsReport report = engine.compute(session,
                sixJointMeasurements(0, 0, 25, 0.2));
        assertSame(session, report.getSession());
    }

    @Test
    void compute_sampleCountCorrect() {
        List<JointMeasurement> list = new ArrayList<>();
        for (int tick = 0; tick < 10; tick++) {
            list.add(measurement(1, tick, 0, 25, 0.2));
        }
        AnalyticsReport report = engine.compute(session, list);
        assertEquals(10, report.getJointAnalytics().get(0).getSampleCount());
    }
}