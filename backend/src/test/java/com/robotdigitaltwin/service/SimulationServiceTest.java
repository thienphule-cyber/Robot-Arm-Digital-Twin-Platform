package com.robotdigitaltwin.service;

import com.robotdigitaltwin.simulation.SimulationState;
import com.robotdigitaltwin.simulation.SimulationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SimulationServiceTest {

    private SimulationService service;

    @BeforeEach
    void setUp() {
        service = new SimulationService();
    }

    @Test
    void initialStatus_isIdle() {
        assertEquals(SimulationStatus.IDLE, service.getStatus());
    }

    @Test
    void getState_returnsNonNull() {
        assertNotNull(service.getState());
    }

    @Test
    void start_statusBecomesRunning() {
        service.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        assertEquals(SimulationStatus.RUNNING, service.getStatus());
        service.stop();
    }

    @Test
    void pause_statusBecomesPaused() {
        service.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        service.pause();
        assertEquals(SimulationStatus.PAUSED, service.getStatus());
        service.stop();
    }

    @Test
    void resume_statusBecomesRunning() {
        service.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        service.pause();
        service.resume();
        assertEquals(SimulationStatus.RUNNING, service.getStatus());
        service.stop();
    }

    @Test
    void stop_statusBecomesStopped() {
        service.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        service.stop();
        assertEquals(SimulationStatus.STOPPED, service.getStatus());
    }

    @Test
    void reset_statusBecomesIdle() {
        service.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        service.stop();
        service.reset();
        assertEquals(SimulationStatus.IDLE, service.getStatus());
    }

    @Test
    void reset_allJointsReturnToZero() {
        service.start(new double[]{ 90, 45, 0, 0, 0, 0 }, 5000);
        service.stop();
        service.reset();
        service.getRobot().getJoints().forEach(j ->
                assertEquals(0.0, j.getAngleDeg(), 1e-9));
    }

    @Test
    void getState_afterStart_statusIsRunning() {
        service.start(new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        SimulationState state = service.getState();
        assertEquals(SimulationStatus.RUNNING, state.getStatus());
        service.stop();
    }

    @Test
    void addStateListener_doesNotThrow() {
        assertDoesNotThrow(() -> service.addStateListener(state -> {}));
    }
}