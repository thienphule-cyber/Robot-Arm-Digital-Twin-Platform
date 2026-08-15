package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.SimulationCommand;
import com.robotdigitaltwin.service.SimulationService;
import com.robotdigitaltwin.simulation.SimulationState;
import com.robotdigitaltwin.simulation.SimulationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class SimulationControllerTest {

    private SimulationController controller;
    private SimulationService    service;

    @BeforeEach
    void setUp() {
        service    = new SimulationService();
        controller = new SimulationController(service);
    }

    // ── GET /api/simulation/state ─────────────────────────────────────────────

    @Test
    void getState_returns200() {
        assertEquals(HttpStatus.OK, controller.getState().getStatusCode());
    }

    @Test
    void getState_bodyNotNull() {
        assertNotNull(controller.getState().getBody());
    }

    @Test
    void getState_initialStatusIsIdle() {
        SimulationState state = controller.getState().getBody();
        assertNotNull(state);
        assertEquals(SimulationStatus.IDLE, state.getStatus());
    }

    // ── POST /api/simulation/start ────────────────────────────────────────────

    @Test
    void start_validCommand_returns200() {
        SimulationCommand cmd = new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        ResponseEntity<SimulationState> res = controller.start(cmd);
        assertEquals(HttpStatus.OK, res.getStatusCode());
        service.stop();
    }

    @Test
    void start_validCommand_statusIsRunning() {
        SimulationCommand cmd = new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        SimulationState state = controller.start(cmd).getBody();
        assertNotNull(state);
        assertEquals(SimulationStatus.RUNNING, state.getStatus());
        service.stop();
    }

    @Test
    void start_nullAngles_returns400() {
        SimulationCommand cmd = new SimulationCommand(null, 5000);
        assertEquals(HttpStatus.BAD_REQUEST, controller.start(cmd).getStatusCode());
    }

    @Test
    void start_wrongAngleCount_returns400() {
        SimulationCommand cmd = new SimulationCommand(new double[]{ 0, 0, 0 }, 5000);
        assertEquals(HttpStatus.BAD_REQUEST, controller.start(cmd).getStatusCode());
    }

    @Test
    void start_zeroDuration_returns400() {
        SimulationCommand cmd = new SimulationCommand(
                new double[]{ 0, 0, 0, 0, 0, 0 }, 0);
        assertEquals(HttpStatus.BAD_REQUEST, controller.start(cmd).getStatusCode());
    }

    @Test
    void start_whenAlreadyRunning_returns400() {
        SimulationCommand cmd = new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000);
        controller.start(cmd);
        assertEquals(HttpStatus.BAD_REQUEST, controller.start(cmd).getStatusCode());
        service.stop();
    }

    // ── POST /api/simulation/pause ────────────────────────────────────────────

    @Test
    void pause_whenRunning_returns200() {
        controller.start(new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000));
        assertEquals(HttpStatus.OK, controller.pause().getStatusCode());
        service.stop();
    }

    @Test
    void pause_whenNotRunning_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST, controller.pause().getStatusCode());
    }

    // ── POST /api/simulation/resume ───────────────────────────────────────────

    @Test
    void resume_whenPaused_returns200() {
        controller.start(new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000));
        controller.pause();
        assertEquals(HttpStatus.OK, controller.resume().getStatusCode());
        service.stop();
    }

    @Test
    void resume_whenNotPaused_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST, controller.resume().getStatusCode());
    }

    // ── POST /api/simulation/stop ─────────────────────────────────────────────

    @Test
    void stop_always_returns200() {
        controller.start(new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000));
        assertEquals(HttpStatus.OK, controller.stop().getStatusCode());
    }

    @Test
    void stop_statusIsStopped() {
        controller.start(new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000));
        SimulationState state = controller.stop().getBody();
        assertNotNull(state);
        assertEquals(SimulationStatus.STOPPED, state.getStatus());
    }

    // ── POST /api/simulation/reset ────────────────────────────────────────────

    @Test
    void reset_always_returns200() {
        assertEquals(HttpStatus.OK, controller.reset().getStatusCode());
    }

    @Test
    void reset_statusIsIdle() {
        controller.start(new SimulationCommand(
                new double[]{ 30, 0, 0, 0, 0, 0 }, 5000));
        controller.stop();
        SimulationState state = controller.reset().getBody();
        assertNotNull(state);
        assertEquals(SimulationStatus.IDLE, state.getStatus());
    }
}