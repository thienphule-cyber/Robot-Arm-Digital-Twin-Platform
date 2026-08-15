package com.robotdigitaltwin.sensor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AccelerationSensorTest {

    private AccelerationSensor sensor;

    @BeforeEach
    void setUp() {
        sensor = new AccelerationSensor(50);  // 50ms tick
    }

    @Test
    void firstUpdate_returnsZero() {
        assertEquals(0.0, sensor.update(0.0), 1e-9);
    }

    @Test
    void secondUpdate_noVelocityChange_returnsNearZero() {
        sensor.update(50.0);
        double acc = sensor.update(50.0);
        assertEquals(0.0, acc, 1e-6);
    }

    @Test
    void secondUpdate_increasingVelocity_returnsPositiveAcceleration() {
        sensor.update(0.0);
        double acc = sensor.update(100.0);
        assertTrue(acc > 0,
                "Positive velocity change should produce positive acceleration");
    }

    @Test
    void secondUpdate_decreasingVelocity_returnsNegativeAcceleration() {
        sensor.update(100.0);
        double acc = sensor.update(0.0);
        assertTrue(acc < 0,
                "Decreasing velocity should produce negative acceleration");
    }

    @Test
    void reset_clearsHistory() {
        sensor.update(0.0);
        sensor.update(100.0);
        sensor.reset();
        assertEquals(0.0, sensor.update(0.0), 1e-9);
    }

    @Test
    void getSmoothedAcc_matchesLastUpdate() {
        sensor.update(0.0);
        double acc = sensor.update(50.0);
        assertEquals(acc, sensor.getSmoothedAccDps2(), 1e-9);
    }

    @Test
    void tickIntervalSec_correctConversion() {
        assertEquals(0.05, sensor.getTickIntervalSec(), 1e-9);
    }

    @Test
    void smoothing_reducesAccelerationSpike() {
        sensor.update(0.0);
        // Large velocity jump
        double acc = sensor.update(1000.0);
        // Raw would be 1000 / 0.05 = 20000 deg/s²; smoothed should be less
        assertTrue(Math.abs(acc) < 20000.0,
                "Smoothed acceleration should be less than raw spike");
    }
}