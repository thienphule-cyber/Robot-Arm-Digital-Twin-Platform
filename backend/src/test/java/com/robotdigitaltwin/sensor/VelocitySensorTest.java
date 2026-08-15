package com.robotdigitaltwin.sensor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class VelocitySensorTest {

    private VelocitySensor sensor;

    @BeforeEach
    void setUp() {
        sensor = new VelocitySensor(50);  // 50ms tick
    }

    @Test
    void firstUpdate_returnsZero() {
        assertEquals(0.0, sensor.update(0.0), 1e-9);
    }

    @Test
    void firstUpdate_withNonZeroPosition_returnsZero() {
        assertEquals(0.0, sensor.update(45.0), 1e-9);
    }

    @Test
    void secondUpdate_noMovement_returnsNearZero() {
        sensor.update(0.0);
        double vel = sensor.update(0.0);
        assertEquals(0.0, vel, 1e-6);
    }

    @Test
    void secondUpdate_positiveMovement_returnsPositiveVelocity() {
        sensor.update(0.0);
        double vel = sensor.update(5.0);  // 5° in 50ms = 100°/s raw
        assertTrue(vel > 0, "Velocity should be positive for positive movement");
    }

    @Test
    void secondUpdate_negativeMovement_returnsNegativeVelocity() {
        sensor.update(0.0);
        double vel = sensor.update(-5.0);
        assertTrue(vel < 0, "Velocity should be negative for negative movement");
    }

    @Test
    void reset_clearsHistory() {
        sensor.update(0.0);
        sensor.update(10.0);
        sensor.reset();
        // After reset, first update should return 0 again
        assertEquals(0.0, sensor.update(0.0), 1e-9);
    }

    @Test
    void getSmoothedVelocity_matchesLastUpdate() {
        sensor.update(0.0);
        double vel = sensor.update(5.0);
        assertEquals(vel, sensor.getSmoothedVelocityDps(), 1e-9);
    }

    @Test
    void tickIntervalSec_correctConversion() {
        assertEquals(0.05, sensor.getTickIntervalSec(), 1e-9);
    }

    @Test
    void smoothing_reducesRawVelocitySpike() {
        sensor.update(0.0);
        // Large jump: 90° in 50ms = 1800°/s raw
        double vel = sensor.update(90.0);
        // Smoothed value should be less than raw
        assertTrue(vel < 1800.0,
                "Smoothed velocity should be less than raw spike");
        assertTrue(vel > 0, "Smoothed velocity should still be positive");
    }
}