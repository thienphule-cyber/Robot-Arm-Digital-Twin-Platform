package com.robotdigitaltwin.fault;

import com.robotdigitaltwin.model.FaultEvent;
import com.robotdigitaltwin.model.JointTelemetry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FaultInjectorTest {

    private FaultInjector injector;

    @BeforeEach
    void setUp() {
        injector = new FaultInjector();
    }

    private List<JointTelemetry> normalTelemetry() {
        List<JointTelemetry> list = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            list.add(new JointTelemetry(i, "J" + i, 0, 0, 0, 25, 0.2));
        }
        return list;
    }

    // ── inject ────────────────────────────────────────────────────────────────

    @Test
    void inject_createsActiveFaultEvent() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        assertEquals(1, injector.getActiveFaultCount());
    }

    @Test
    void inject_faultEventIsActive() {
        FaultEvent event = injector.inject(FaultType.OVERCURRENT, 1, "J1");
        assertTrue(event.isActive());
    }

    @Test
    void inject_addedToHistory() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        assertEquals(1, injector.getFaultHistory().size());
    }

    @Test
    void inject_multipleFaults_allActive() {
        injector.inject(FaultType.OVERCURRENT,     1, "J1");
        injector.inject(FaultType.OVERTEMPERATURE, 2, "J2");
        assertEquals(2, injector.getActiveFaultCount());
    }

    // ── applyFaults ───────────────────────────────────────────────────────────

    @Test
    void applyFaults_overcurrent_setsCurrentAboveLimit() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        List<JointTelemetry> list = normalTelemetry();
        injector.applyFaults(list);
        assertEquals(injector.getOvercurrentValue(),
                list.get(0).getCurrentA(), 1e-9);
    }

    @Test
    void applyFaults_overtemperature_setsTemperatureAboveLimit() {
        injector.inject(FaultType.OVERTEMPERATURE, 1, "J1");
        List<JointTelemetry> list = normalTelemetry();
        injector.applyFaults(list);
        assertEquals(injector.getOvertemperatureValue(),
                list.get(0).getTemperatureC(), 1e-9);
    }

    @Test
    void applyFaults_onlyAffectsTargetJoint() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        List<JointTelemetry> list = normalTelemetry();
        double originalCurrent = list.get(1).getCurrentA();
        injector.applyFaults(list);
        assertEquals(originalCurrent, list.get(1).getCurrentA(), 1e-9);
    }

    @Test
    void applyFaults_noActiveFaults_doesNotModifyTelemetry() {
        List<JointTelemetry> list = normalTelemetry();
        double originalCurrent = list.get(0).getCurrentA();
        injector.applyFaults(list);
        assertEquals(originalCurrent, list.get(0).getCurrentA(), 1e-9);
    }

    @Test
    void applyFaults_nullList_doesNotThrow() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        assertDoesNotThrow(() -> injector.applyFaults(null));
    }

    @Test
    void applyFaults_communicationFailure_setsVelocityToZero() {
        injector.inject(FaultType.COMMUNICATION_FAILURE, 2, "J2");
        List<JointTelemetry> list = normalTelemetry();
        list.get(1).setVelocityDps(50.0);
        injector.applyFaults(list);
        assertEquals(0.0, list.get(1).getVelocityDps(), 1e-9);
    }

    // ── clearAll ──────────────────────────────────────────────────────────────

    @Test
    void clearAll_removesActiveFaults() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        injector.clearAll();
        assertEquals(0, injector.getActiveFaultCount());
    }

    @Test
    void clearAll_historyRetained() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        injector.clearAll();
        assertEquals(1, injector.getFaultHistory().size());
    }

    @Test
    void clearAll_faultEventsMarkedInactive() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        injector.clearAll();
        injector.getFaultHistory().forEach(f ->
                assertFalse(f.isActive()));
    }

    // ── hasActiveFaults ───────────────────────────────────────────────────────

    @Test
    void hasActiveFaults_initially_returnsFalse() {
        assertFalse(injector.hasActiveFaults());
    }

    @Test
    void hasActiveFaults_afterInject_returnsTrue() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        assertTrue(injector.hasActiveFaults());
    }

    @Test
    void hasActiveFaults_afterClear_returnsFalse() {
        injector.inject(FaultType.OVERCURRENT, 1, "J1");
        injector.clearAll();
        assertFalse(injector.hasActiveFaults());
    }
}