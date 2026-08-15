package com.robotdigitaltwin.sensor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TemperatureSensorTest {

    private TemperatureSensor sensor;

    @BeforeEach
    void setUp() {
        sensor = new TemperatureSensor(50);  // 50ms tick
    }

    @Test
    void initialTemperature_isAmbient() {
        assertEquals(25.0, sensor.getCurrentTempC(), 1e-9);
    }

    @Test
    void update_atRest_staysNearAmbient() {
        for (int i = 0; i < 100; i++) sensor.update(0.0);
        // At rest with no load, temperature should stay near ambient
        assertEquals(25.0, sensor.getCurrentTempC(), 2.0);
    }

    @Test
    void update_underLoad_temperatureRises() {
        double initial = sensor.getCurrentTempC();
        for (int i = 0; i < 50; i++) sensor.update(90.0);
        assertTrue(sensor.getCurrentTempC() > initial,
                "Temperature should rise under load");
    }

    @Test
    void update_neverExceedsMaxTemp() {
        for (int i = 0; i < 10000; i++) sensor.update(360.0);
        assertTrue(sensor.getCurrentTempC() <= sensor.getMaxTempC(),
                "Temperature must not exceed max limit");
    }

    @Test
    void update_neverBelowAmbient() {
        for (int i = 0; i < 100; i++) sensor.update(0.0);
        assertTrue(sensor.getCurrentTempC() >= sensor.getAmbientTempC(),
                "Temperature must not drop below ambient");
    }

    @Test
    void reset_returnsToAmbient() {
        for (int i = 0; i < 50; i++) sensor.update(90.0);
        sensor.reset();
        assertEquals(sensor.getAmbientTempC(), sensor.getCurrentTempC(), 1e-9);
    }

    @Test
    void getAmbientTempC_returns25() {
        assertEquals(25.0, sensor.getAmbientTempC(), 1e-9);
    }

    @Test
    void getMaxTempC_returns100() {
        assertEquals(100.0, sensor.getMaxTempC(), 1e-9);
    }

    @Test
    void customInitialTemp_usedCorrectly() {
        TemperatureSensor warm = new TemperatureSensor(50, 60.0);
        assertEquals(60.0, warm.getCurrentTempC(), 0.5);
    }
}