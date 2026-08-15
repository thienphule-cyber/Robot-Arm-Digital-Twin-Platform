package com.robotdigitaltwin.sensor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CurrentSensorTest {

    private CurrentSensor sensor;

    @BeforeEach
    void setUp() {
        sensor = new CurrentSensor();
    }

    @Test
    void update_atRest_returnsNearIdleCurrent() {
        double current = sensor.update(0.0, 0.0);
        // Idle current + small noise
        assertTrue(current >= 0.0,
                "Current should be non-negative at rest");
        assertTrue(current < 1.0,
                "Current should be near idle value at rest");
    }

    @Test
    void update_highVelocity_returnsHigherCurrent() {
        double restCurrent  = sensor.update(0.0, 0.0);
        double activeCurrent = sensor.update(180.0, 0.0);
        assertTrue(activeCurrent > restCurrent,
                "Current should increase with velocity");
    }

    @Test
    void update_highAcceleration_returnsHigherCurrent() {
        double baseCurrent  = sensor.update(10.0, 0.0);
        double spikeCurrent = sensor.update(10.0, 500.0);
        assertTrue(spikeCurrent >= baseCurrent,
                "Acceleration spike should increase current");
    }

    @Test
    void update_neverExceedsMaxCurrent() {
        // Extreme velocity and acceleration
        double current = sensor.update(10000.0, 10000.0);
        assertTrue(current <= sensor.getMaxCurrentA(),
                "Current must not exceed max limit");
    }

    @Test
    void update_neverBelowZero() {
        double current = sensor.update(-360.0, -720.0);
        assertTrue(current >= 0.0,
                "Current must not be negative");
    }

    @Test
    void getIdleCurrentA_returnsPositiveValue() {
        assertTrue(sensor.getIdleCurrentA() > 0,
                "Idle current must be positive");
    }

    @Test
    void getMaxCurrentA_returns10() {
        assertEquals(10.0, sensor.getMaxCurrentA(), 1e-9);
    }
}