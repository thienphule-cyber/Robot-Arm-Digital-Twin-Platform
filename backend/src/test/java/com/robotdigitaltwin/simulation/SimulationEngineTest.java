package com.robotdigitaltwin.simulation;

import com.robotdigitaltwin.model.Robot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SimulationEngineTest {

    private Robot            robot;
    private SimulationEngine engine;

    @BeforeEach
    void setUp() {
        robot  = new Robot();
        engine = new SimulationEngine(robot);
    }

    // ── Initial state ─────────────────────────────────────────────────────────

    @Test
    void initialStatus_isIdle() {
        assertEquals(SimulationStatus.IDLE, engine.getStatus());
    }

    @Test
    void initialState_progressIsZero() {
        assertEquals(0.0, engine.getCurrentState().getProgress(), 1e-9);
    }

    // ── start ─────────────────────────────────────────────────────────────────

    @Test
    void start_validCommand_statusBecomesRunning() {
        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        assertEquals(SimulationStatus.RUNNING, engine.getStatus());
        engine.stop();
    }

    @Test
    void start_nullAngles_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.start(null, 5000));
    }

    @Test
    void start_wrongAngleCount_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.start(new double[]{ 0, 0, 0 }, 5000));
    }

    @Test
    void start_zeroDuration_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> engine.start(new double[]{ 0, 0, 0, 0, 0, 0 }, 0));
    }

    @Test
    void start_whenAlreadyRunning_throws() {
        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        assertThrows(IllegalStateException.class,
                () -> engine.start(new double[]{ 60, 0, 0, 0, 0, 0 }, 5000));
        engine.stop();
    }

    // ── pause / resume ────────────────────────────────────────────────────────

    @Test
    void pause_whenRunning_statusBecomesPaused() {
        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        engine.pause();
        assertEquals(SimulationStatus.PAUSED, engine.getStatus());
        engine.stop();
    }

    @Test
    void pause_whenNotRunning_throws() {
        assertThrows(IllegalStateException.class, () -> engine.pause());
    }

    @Test
    void resume_whenPaused_statusBecomesRunning() {
        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        engine.pause();
        engine.resume();
        assertEquals(SimulationStatus.RUNNING, engine.getStatus());
        engine.stop();
    }

    @Test
    void resume_whenNotPaused_throws() {
        assertThrows(IllegalStateException.class, () -> engine.resume());
    }

    // ── stop ──────────────────────────────────────────────────────────────────

    @Test
    void stop_whenRunning_statusBecomesStopped() {
        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        engine.stop();
        assertEquals(SimulationStatus.STOPPED, engine.getStatus());
    }

    // ── reset ─────────────────────────────────────────────────────────────────

    @Test
    void reset_statusBecomesIdle() {
        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        engine.stop();
        engine.reset();
        assertEquals(SimulationStatus.IDLE, engine.getStatus());
    }

    @Test
    void reset_allJointsReturnToZero() {
        engine.start(new double[]{ 90, 45, 0, 0, 0, 0 }, 5000);
        engine.stop();
        engine.reset();
        robot.getJoints().forEach(j ->
                assertEquals(0.0, j.getAngleDeg(), 1e-9));
    }

    // ── Listener ──────────────────────────────────────────────────────────────

    @Test
    void addStateListener_receivesStateOnStart() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<SimulationState> received = new AtomicReference<>();

        engine.addStateListener(state -> {
            received.set(state);
            latch.countDown();
        });

        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertNotNull(received.get());
        engine.stop();
    }

    @Test
    void addStateListener_receivesRunningStatus() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<SimulationStatus> receivedStatus = new AtomicReference<>();

        engine.addStateListener(state -> {
            if (state.getStatus() == SimulationStatus.RUNNING) {
                receivedStatus.set(state.getStatus());
                latch.countDown();
            }
        });

        engine.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertEquals(SimulationStatus.RUNNING, receivedStatus.get());
        engine.stop();
    }

    @Test
    void simulation_completesAndStatusBecomesStopped() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);

        engine.addStateListener(state -> {
            if (state.getStatus() == SimulationStatus.STOPPED) {
                latch.countDown();
            }
        });

        // Short duration so the test completes quickly
        engine.start(new double[]{ 10, 0, 0, 0, 0, 0 }, 200);
        assertTrue(latch.await(3, TimeUnit.SECONDS));
        assertEquals(SimulationStatus.STOPPED, engine.getStatus());
    }
}