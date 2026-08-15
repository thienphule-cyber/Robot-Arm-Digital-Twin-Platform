package com.robotdigitaltwin.simulation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SimulationClockTest {

    private SimulationClock clock;

    @BeforeEach
    void setUp() {
        clock = new SimulationClock(50);
    }

    @Test
    void initialElapsedMsIsZero() {
        assertEquals(0, clock.getElapsedMs());
    }

    @Test
    void initialTickCountIsZero() {
        assertEquals(0, clock.getTickCount());
    }

    @Test
    void tick_incrementsTickCount() {
        clock.tick();
        assertEquals(1, clock.getTickCount());
    }

    @Test
    void tick_incrementsElapsedMs() {
        clock.tick();
        assertEquals(50, clock.getElapsedMs());
    }

    @Test
    void tick_multipleTicksAccumulate() {
        clock.tick();
        clock.tick();
        clock.tick();
        assertEquals(150, clock.getElapsedMs());
        assertEquals(3, clock.getTickCount());
    }

    @Test
    void reset_setsElapsedMsToZero() {
        clock.tick();
        clock.tick();
        clock.reset();
        assertEquals(0, clock.getElapsedMs());
    }

    @Test
    void reset_setsTickCountToZero() {
        clock.tick();
        clock.reset();
        assertEquals(0, clock.getTickCount());
    }

    @Test
    void getElapsedSeconds_correctConversion() {
        clock.tick();
        clock.tick();
        assertEquals(0.1, clock.getElapsedSeconds(), 1e-9);
    }

    @Test
    void invalidTickInterval_throws() {
        assertThrows(IllegalArgumentException.class, () -> new SimulationClock(0));
        assertThrows(IllegalArgumentException.class, () -> new SimulationClock(-1));
    }

    @Test
    void getTickIntervalMs_returnsConfiguredValue() {
        assertEquals(50, clock.getTickIntervalMs());
    }
}