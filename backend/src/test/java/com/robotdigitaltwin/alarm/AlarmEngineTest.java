package com.robotdigitaltwin.alarm;

import com.robotdigitaltwin.model.Alarm;
import com.robotdigitaltwin.model.SafetyViolation;
import com.robotdigitaltwin.safety.AlarmLevel;
import com.robotdigitaltwin.safety.ViolationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlarmEngineTest {

    private AlarmEngine engine;

    @BeforeEach
    void setUp() {
        engine = new AlarmEngine();
    }

    private SafetyViolation violation(ViolationType type) {
        return new SafetyViolation(type, 1, "J1", 10.0, 8.0, "Test violation");
    }

    // ── process ───────────────────────────────────────────────────────────────

    @Test
    void process_emptyList_noAlarms() {
        assertTrue(engine.process(List.of()).isEmpty());
        assertEquals(0, engine.getActiveAlarmCount());
    }

    @Test
    void process_nullList_noAlarms() {
        assertTrue(engine.process(null).isEmpty());
    }

    @Test
    void process_oneViolation_createsOneAlarm() {
        engine.process(List.of(violation(ViolationType.VELOCITY_LIMIT)));
        assertEquals(1, engine.getActiveAlarmCount());
    }

    @Test
    void process_multipleViolations_createsMultipleAlarms() {
        engine.process(List.of(
                violation(ViolationType.VELOCITY_LIMIT),
                violation(ViolationType.TEMPERATURE_LIMIT)
        ));
        assertEquals(2, engine.getActiveAlarmCount());
    }

    // ── Alarm level mapping ───────────────────────────────────────────────────

    @Test
    void process_currentLimitViolation_createsCriticalAlarm() {
        engine.process(List.of(violation(ViolationType.CURRENT_LIMIT)));
        assertEquals(AlarmLevel.CRITICAL, engine.getActiveAlarms().get(0).getLevel());
    }

    @Test
    void process_collisionViolation_createsCriticalAlarm() {
        engine.process(List.of(violation(ViolationType.COLLISION)));
        assertEquals(AlarmLevel.CRITICAL, engine.getActiveAlarms().get(0).getLevel());
    }

    @Test
    void process_jointLimitViolation_createsHighAlarm() {
        engine.process(List.of(violation(ViolationType.JOINT_LIMIT)));
        assertEquals(AlarmLevel.HIGH, engine.getActiveAlarms().get(0).getLevel());
    }

    @Test
    void process_workspaceLimitViolation_createsMediumAlarm() {
        engine.process(List.of(violation(ViolationType.WORKSPACE_LIMIT)));
        assertEquals(AlarmLevel.MEDIUM, engine.getActiveAlarms().get(0).getLevel());
    }

    // ── hasCriticalAlarm ──────────────────────────────────────────────────────

    @Test
    void hasCriticalAlarm_noAlarms_returnsFalse() {
        assertFalse(engine.hasCriticalAlarm());
    }

    @Test
    void hasCriticalAlarm_afterCriticalViolation_returnsTrue() {
        engine.process(List.of(violation(ViolationType.CURRENT_LIMIT)));
        assertTrue(engine.hasCriticalAlarm());
    }

    @Test
    void hasCriticalAlarm_onlyMediumAlarms_returnsFalse() {
        engine.process(List.of(violation(ViolationType.WORKSPACE_LIMIT)));
        assertFalse(engine.hasCriticalAlarm());
    }

    // ── acknowledgeAll ────────────────────────────────────────────────────────

    @Test
    void acknowledgeAll_clearsActiveAlarms() {
        engine.process(List.of(violation(ViolationType.VELOCITY_LIMIT)));
        engine.acknowledgeAll();
        assertEquals(0, engine.getActiveAlarmCount());
    }

    @Test
    void acknowledgeAll_returnsCountOfAcknowledged() {
        engine.process(List.of(
                violation(ViolationType.VELOCITY_LIMIT),
                violation(ViolationType.TEMPERATURE_LIMIT)
        ));
        assertEquals(2, engine.acknowledgeAll());
    }

    @Test
    void acknowledgeAll_historyRetained() {
        engine.process(List.of(violation(ViolationType.VELOCITY_LIMIT)));
        engine.acknowledgeAll();
        assertEquals(1, engine.getHistoryAlarmCount());
    }

    // ── clearActive ───────────────────────────────────────────────────────────

    @Test
    void clearActive_removesAllActiveAlarms() {
        engine.process(List.of(violation(ViolationType.VELOCITY_LIMIT)));
        engine.clearActive();
        assertEquals(0, engine.getActiveAlarmCount());
    }

    // ── Alarm fields ──────────────────────────────────────────────────────────

    @Test
    void alarm_hasPositiveId() {
        engine.process(List.of(violation(ViolationType.VELOCITY_LIMIT)));
        assertTrue(engine.getActiveAlarms().get(0).getId() > 0);
    }

    @Test
    void alarm_isNotAcknowledgedInitially() {
        engine.process(List.of(violation(ViolationType.VELOCITY_LIMIT)));
        assertFalse(engine.getActiveAlarms().get(0).isAcknowledged());
    }

    @Test
    void alarm_messageNotEmpty() {
        engine.process(List.of(violation(ViolationType.VELOCITY_LIMIT)));
        assertFalse(engine.getActiveAlarms().get(0).getMessage().isEmpty());
    }
}