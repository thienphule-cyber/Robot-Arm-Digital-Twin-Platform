package com.robotdigitaltwin.safety;

import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.SafetyViolation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SafetyEngineTest {

    private SafetyEngine engine;

    @BeforeEach
    void setUp() {
        engine = new SafetyEngine();
    }

    private JointTelemetry normal(int id) {
        return new JointTelemetry(id, "J" + id, 0, 0, 0, 25, 0.2);
    }

    private List<JointTelemetry> normalList() {
        return List.of(
            normal(1), normal(2), normal(3),
            normal(4), normal(5), normal(6)
        );
    }

    // ── All clear ─────────────────────────────────────────────────────────────

    @Test
    void check_normalTelemetry_noViolations() {
        assertTrue(engine.check(normalList()).isEmpty());
    }

    @Test
    void check_nullList_returnsEmpty() {
        assertTrue(engine.check(null).isEmpty());
    }

    // ── Joint limits ──────────────────────────────────────────────────────────

    @Test
    void check_j2PositionExceedsMax_jointLimitViolation() {
        List<JointTelemetry> list = List.of(
            normal(1),
            new JointTelemetry(2, "J2", 95, 0, 0, 25, 0.2), // J2 max = 90
            normal(3), normal(4), normal(5), normal(6)
        );
        List<SafetyViolation> violations = engine.check(list);
        assertTrue(violations.stream()
                .anyMatch(v -> v.getViolationType() == ViolationType.JOINT_LIMIT
                        && v.getJointId() == 2));
    }

    @Test
    void check_j1PositionBelowMin_jointLimitViolation() {
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", -180, 0, 0, 25, 0.2), // J1 min = -170
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        assertFalse(engine.check(list).isEmpty());
    }

    // ── Velocity ──────────────────────────────────────────────────────────────

    @Test
    void check_velocityExceedsLimit_velocityViolation() {
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", 0, 200, 0, 25, 0.2), // 200 > 180
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        assertTrue(engine.check(list).stream()
                .anyMatch(v -> v.getViolationType() == ViolationType.VELOCITY_LIMIT));
    }

    @Test
    void check_velocityAtLimit_noViolation() {
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", 0, 180, 0, 25, 0.2),
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        assertTrue(engine.check(list).stream()
                .noneMatch(v -> v.getViolationType() == ViolationType.VELOCITY_LIMIT));
    }

    // ── Temperature ───────────────────────────────────────────────────────────

    @Test
    void check_temperatureExceedsLimit_temperatureViolation() {
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", 0, 0, 0, 90, 0.2), // 90 > 85
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        assertTrue(engine.check(list).stream()
                .anyMatch(v -> v.getViolationType() == ViolationType.TEMPERATURE_LIMIT));
    }

    // ── Current ───────────────────────────────────────────────────────────────

    @Test
    void check_currentExceedsLimit_currentViolation() {
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", 0, 0, 0, 25, 9.0), // 9 > 8
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        assertTrue(engine.check(list).stream()
                .anyMatch(v -> v.getViolationType() == ViolationType.CURRENT_LIMIT));
    }

    // ── Multiple violations ───────────────────────────────────────────────────

    @Test
    void check_multipleViolations_allDetected() {
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", 0, 200, 0, 90, 9.0),
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        List<SafetyViolation> violations = engine.check(list);
        assertTrue(violations.size() >= 3,
                "Should detect velocity, temperature, and current violations");
    }

    // ── Custom limits ─────────────────────────────────────────────────────────

    @Test
    void customLimits_stricterVelocity_detectsLowerVelocity() {
        SafetyEngine strict = new SafetyEngine(50, 100, 70, 5);
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", 0, 60, 0, 25, 0.2), // 60 > 50
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        assertTrue(strict.check(list).stream()
                .anyMatch(v -> v.getViolationType() == ViolationType.VELOCITY_LIMIT));
    }

    // ── Violation content ─────────────────────────────────────────────────────

    @Test
    void violation_hasCorrectJointId() {
        List<JointTelemetry> list = List.of(
            normal(1),
            new JointTelemetry(2, "J2", 95, 0, 0, 25, 0.2),
            normal(3), normal(4), normal(5), normal(6)
        );
        SafetyViolation v = engine.check(list).get(0);
        assertEquals(2, v.getJointId());
    }

    @Test
    void violation_messageIsNotEmpty() {
        List<JointTelemetry> list = List.of(
            new JointTelemetry(1, "J1", 0, 200, 0, 25, 0.2),
            normal(2), normal(3), normal(4), normal(5), normal(6)
        );
        SafetyViolation v = engine.check(list).get(0);
        assertNotNull(v.getMessage());
        assertFalse(v.getMessage().isEmpty());
    }
}