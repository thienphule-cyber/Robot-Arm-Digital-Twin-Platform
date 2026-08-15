package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryRequest;
import com.robotdigitaltwin.motion.MotionStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrajectoryServiceTest {

    private TrajectoryService service;

    @BeforeEach
    void setUp() { service = new TrajectoryService(); }

    // ── plan ──────────────────────────────────────────────────────────────────

    @Test
    void plan_validRequest_returnsTrajectory() {
        TrajectoryRequest req = new TrajectoryRequest(
                new double[]{30,-20,45,0,0,0}, 5000);
        assertNotNull(service.plan(req));
    }

    @Test
    void plan_validRequest_trajectoryHasPoints() {
        TrajectoryRequest req = new TrajectoryRequest(
                new double[]{30,0,0,0,0,0}, 3000);
        assertTrue(service.plan(req).getPoints().size() > 0);
    }

    @Test
    void plan_nullRequest_throws() {
        assertThrows(IllegalArgumentException.class, () -> service.plan(null));
    }

    @Test
    void plan_nullAngles_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                service.plan(new TrajectoryRequest(null, 5000)));
    }

    @Test
    void plan_zeroDuration_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                service.plan(new TrajectoryRequest(
                        new double[]{0,0,0,0,0,0}, 0)));
    }

    // ── execute ───────────────────────────────────────────────────────────────

    @Test
    void execute_validRequest_returnsTrajectory() {
        TrajectoryRequest req = new TrajectoryRequest(
                new double[]{30,0,0,0,0,0}, 2000);
        Trajectory t = service.execute(req);
        assertNotNull(t);
        service.abort();
    }

    @Test
    void execute_statusBecomesExecuting() {
        service.execute(new TrajectoryRequest(
                new double[]{30,0,0,0,0,0}, 5000));
        assertEquals(MotionStatus.EXECUTING, service.getMotionStatus());
        service.abort();
    }

    // ── abort ─────────────────────────────────────────────────────────────────

    @Test
    void abort_afterExecute_statusBecomesAborted() {
        service.execute(new TrajectoryRequest(
                new double[]{30,0,0,0,0,0}, 5000));
        service.abort();
        assertEquals(MotionStatus.ABORTED, service.getMotionStatus());
    }

    @Test
    void abort_whenIdle_doesNotThrow() {
        assertDoesNotThrow(() -> service.abort());
    }

    // ── getMotionState ────────────────────────────────────────────────────────

    @Test
    void getMotionState_returnsNonNull() {
        assertNotNull(service.getMotionState());
    }

    @Test
    void getLastPlannedTrajectory_afterPlan_isNotNull() {
        service.plan(new TrajectoryRequest(
                new double[]{30,0,0,0,0,0}, 3000));
        assertNotNull(service.getLastPlannedTrajectory());
    }
}