package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryRequest;
import com.robotdigitaltwin.motion.MotionState;
import com.robotdigitaltwin.motion.MotionStatus;
import com.robotdigitaltwin.service.TrajectoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class TrajectoryControllerTest {

    private TrajectoryController controller;
    private TrajectoryService    service;

    @BeforeEach
    void setUp() {
        service    = new TrajectoryService();
        controller = new TrajectoryController(service);
    }

    private TrajectoryRequest validRequest() {
        return new TrajectoryRequest(new double[]{30,-20,45,0,0,0}, 5000);
    }

    // ── POST /api/trajectory/plan ─────────────────────────────────────────────

    @Test
    void plan_validRequest_returns200() {
        assertEquals(HttpStatus.OK,
                controller.plan(validRequest()).getStatusCode());
    }

    @Test
    void plan_validRequest_bodyNotNull() {
        assertNotNull(controller.plan(validRequest()).getBody());
    }

    @Test
    void plan_validRequest_trajectoryHasPoints() {
        Trajectory t = controller.plan(validRequest()).getBody();
        assertNotNull(t);
        assertFalse(t.getPoints().isEmpty());
    }

    @Test
    void plan_nullAngles_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.plan(new TrajectoryRequest(null, 5000))
                        .getStatusCode());
    }

    @Test
    void plan_zeroDuration_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.plan(new TrajectoryRequest(
                        new double[]{0,0,0,0,0,0}, 0))
                        .getStatusCode());
    }

    // ── POST /api/trajectory/execute ──────────────────────────────────────────

    @Test
    void execute_validRequest_returns200() {
        ResponseEntity<Trajectory> res = controller.execute(validRequest());
        assertEquals(HttpStatus.OK, res.getStatusCode());
        service.abort();
    }

    @Test
    void execute_validRequest_statusBecomesExecuting() {
        controller.execute(validRequest());
        assertEquals(MotionStatus.EXECUTING, service.getMotionStatus());
        service.abort();
    }

    @Test
    void execute_nullAngles_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.execute(new TrajectoryRequest(null, 5000))
                        .getStatusCode());
    }

    // ── GET /api/trajectory/state ─────────────────────────────────────────────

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
        MotionState state = controller.getState().getBody();
        assertNotNull(state);
        assertEquals(MotionStatus.IDLE, state.getStatus());
    }

    // ── POST /api/trajectory/abort ────────────────────────────────────────────

    @Test
    void abort_returns200() {
        controller.execute(validRequest());
        assertEquals(HttpStatus.OK, controller.abort().getStatusCode());
    }

    @Test
    void abort_afterExecute_statusIsAborted() {
        controller.execute(validRequest());
        MotionState state = controller.abort().getBody();
        assertNotNull(state);
        assertEquals(MotionStatus.ABORTED, state.getStatus());
    }

    @Test
    void abort_whenIdle_returns200() {
        assertEquals(HttpStatus.OK, controller.abort().getStatusCode());
    }
}