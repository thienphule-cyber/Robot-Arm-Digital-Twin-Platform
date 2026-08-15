package com.robotdigitaltwin.sensor;

import com.robotdigitaltwin.model.Joint;
import com.robotdigitaltwin.model.JointTelemetry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VirtualSensorHubTest {

    private VirtualSensorHub hub;
    private List<Joint>      joints;

    @BeforeEach
    void setUp() {
        hub = new VirtualSensorHub();
        joints = List.of(
            new Joint(1, "J1", -170, 170),
            new Joint(2, "J2",  -90,  90),
            new Joint(3, "J3", -120, 120),
            new Joint(4, "J4", -170, 170),
            new Joint(5, "J5", -120, 120),
            new Joint(6, "J6", -170, 170)
        );
    }

    // ── tick ─────────────────────────────────────────────────────────────────

    @Test
    void tick_returnsSixTelemetryEntries() {
        List<JointTelemetry> result = hub.tick(joints);
        assertEquals(6, result.size());
    }

    @Test
    void tick_jointIdsMatchInputJoints() {
        List<JointTelemetry> result = hub.tick(joints);
        for (int i = 0; i < 6; i++) {
            assertEquals(joints.get(i).getId(), result.get(i).getJointId());
        }
    }

    @Test
    void tick_jointNamesMatchInputJoints() {
        List<JointTelemetry> result = hub.tick(joints);
        for (int i = 0; i < 6; i++) {
            assertEquals(joints.get(i).getName(), result.get(i).getName());
        }
    }

    @Test
    void tick_positionMatchesJointAngle() {
        joints.get(0).setAngleDeg(45.0);
        List<JointTelemetry> result = hub.tick(joints);
        assertEquals(45.0, result.get(0).getPositionDeg(), 1e-9);
    }

    @Test
    void tick_allTemperaturesAboveAmbient() {
        List<JointTelemetry> result = hub.tick(joints);
        result.forEach(jt ->
                assertTrue(jt.getTemperatureC() >= 25.0,
                        jt.getName() + " temperature below ambient"));
    }

    @Test
    void tick_allCurrentsNonNegative() {
        List<JointTelemetry> result = hub.tick(joints);
        result.forEach(jt ->
                assertTrue(jt.getCurrentA() >= 0.0,
                        jt.getName() + " current is negative"));
    }

    @Test
    void tick_allValuesAreFinite() {
        List<JointTelemetry> result = hub.tick(joints);
        result.forEach(jt -> {
            assertTrue(Double.isFinite(jt.getPositionDeg()),    jt.getName() + " position NaN");
            assertTrue(Double.isFinite(jt.getVelocityDps()),    jt.getName() + " velocity NaN");
            assertTrue(Double.isFinite(jt.getAccelerationDps2()), jt.getName() + " acc NaN");
            assertTrue(Double.isFinite(jt.getTemperatureC()),   jt.getName() + " temp NaN");
            assertTrue(Double.isFinite(jt.getCurrentA()),       jt.getName() + " current NaN");
        });
    }

    @Test
    void tick_incrementsTickCount() {
        hub.tick(joints);
        hub.tick(joints);
        assertEquals(2, hub.getTickCount());
    }

    @Test
    void tick_nullJoints_throws() {
        assertThrows(IllegalArgumentException.class, () -> hub.tick(null));
    }

    @Test
    void tick_wrongJointCount_throws() {
        List<Joint> tooFew = List.of(new Joint(1, "J1", -170, 170));
        assertThrows(IllegalArgumentException.class, () -> hub.tick(tooFew));
    }

    // ── reset ─────────────────────────────────────────────────────────────────

    @Test
    void reset_tickCountBecomesZero() {
        hub.tick(joints);
        hub.tick(joints);
        hub.reset();
        assertEquals(0, hub.getTickCount());
    }

    @Test
    void reset_velocityReturnsZeroOnNextFirstTick() {
        hub.tick(joints);
        hub.tick(joints);
        hub.reset();
        List<JointTelemetry> result = hub.tick(joints);
        // After reset, first tick velocity should be 0
        assertEquals(0.0, result.get(0).getVelocityDps(), 1e-9);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    @Test
    void getJointCount_returnsSix() {
        assertEquals(6, hub.getJointCount());
    }

    @Test
    void getTickIntervalMs_returnsFifty() {
        assertEquals(50.0, hub.getTickIntervalMs(), 1e-9);
    }

    @Test
    void getSensors_returnNonNull() {
        assertNotNull(hub.getVelocitySensor(0));
        assertNotNull(hub.getAccelerationSensor(0));
        assertNotNull(hub.getTemperatureSensor(0));
        assertNotNull(hub.getCurrentSensor(0));
    }
}