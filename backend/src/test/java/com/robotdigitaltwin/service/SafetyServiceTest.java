package com.robotdigitaltwin.service;

import com.robotdigitaltwin.fault.FaultType;
import com.robotdigitaltwin.model.Alarm;
import com.robotdigitaltwin.model.FaultEvent;
import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.safety.AlarmLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SafetyServiceTest {

    private SafetyService     safetyService;
    private SimulationService simulationService;

    @BeforeEach
    void setUp() {
        simulationService = new SimulationService();
        safetyService     = new SafetyService(simulationService);
    }

    private List<JointTelemetry> normalTelemetry() {
        List<JointTelemetry> list = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            list.add(new JointTelemetry(i, "J" + i, 0, 0, 0, 25, 0.2));
        }
        return list;
    }

    // ── processTick ───────────────────────────────────────────────────────────

    @Test
    void processTick_normalTelemetry_noAlarms() {
        safetyService.processTick(normalTelemetry());
        assertTrue(safetyService.getActiveAlarms().isEmpty());
    }

    @Test
    void processTick_highCurrent_createsAlarm() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);  // above 8A limit
        safetyService.processTick(list);
        assertFalse(safetyService.getActiveAlarms().isEmpty());
    }

    @Test
    void processTick_highCurrent_triggersCriticalAlarm() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        assertTrue(safetyService.hasCriticalAlarm());
    }

    @Test
    void processTick_criticalAlarm_triggersEmergencyStop() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        assertTrue(safetyService.isEmergencyStopActive());
    }

    // ── Fault injection ───────────────────────────────────────────────────────

    @Test
    void injectFault_createsFaultEvent() {
        FaultEvent event = safetyService.injectFault(FaultType.OVERCURRENT, 1, "J1");
        assertNotNull(event);
        assertEquals(FaultType.OVERCURRENT, event.getFaultType());
    }

    @Test
    void injectFault_faultAppliedOnNextTick() {
        safetyService.injectFault(FaultType.OVERCURRENT, 1, "J1");
        List<JointTelemetry> list = normalTelemetry();
        safetyService.processTick(list);
        // After applying overcurrent fault, J1 current should be elevated
        assertTrue(safetyService.hasCriticalAlarm());
    }

    @Test
    void clearFaults_removesActiveFaults() {
        safetyService.injectFault(FaultType.OVERCURRENT, 1, "J1");
        safetyService.clearFaults();
        assertFalse(safetyService.hasActiveFaults());
    }

    @Test
    void clearFaults_resetsEmergencyStop() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        safetyService.clearFaults();
        assertFalse(safetyService.isEmergencyStopActive());
    }

    // ── Alarm management ──────────────────────────────────────────────────────

    @Test
    void acknowledgeAlarms_clearsActiveAlarms() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        safetyService.acknowledgeAlarms();
        assertTrue(safetyService.getActiveAlarms().isEmpty());
    }

    @Test
    void acknowledgeAlarms_returnsCorrectCount() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        int count = safetyService.acknowledgeAlarms();
        assertTrue(count > 0);
    }

    // ── Emergency stop ────────────────────────────────────────────────────────

    @Test
    void initialEmergencyStop_isFalse() {
        assertFalse(safetyService.isEmergencyStopActive());
    }

    @Test
    void resetEmergencyStop_clearsFlagAfterSet() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        safetyService.resetEmergencyStop();
        assertFalse(safetyService.isEmergencyStopActive());
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @Test
    void getFaultHistory_afterInject_containsEvent() {
        safetyService.injectFault(FaultType.OVERTEMPERATURE, 2, "J2");
        assertEquals(1, safetyService.getFaultHistory().size());
    }

    @Test
    void getLastViolations_initiallyEmpty() {
        assertTrue(safetyService.getLastViolations().isEmpty());
    }
}