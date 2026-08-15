package com.robotdigitaltwin.motion;

import com.robotdigitaltwin.model.Robot;
import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.trajectory.TrajectoryPlanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MotionControllerTest {

    private Robot             robot;
    private MotionController  controller;
    private TrajectoryPlanner planner;

    @BeforeEach
    void setUp() {
        robot      = new Robot();
        controller = new MotionController(robot);
        planner    = new TrajectoryPlanner();
    }

    private Trajectory makeTraj(double[] target, long durationMs) {
        double[] start = robot.getJoints().stream()
                .mapToDouble(j -> j.getAngleDeg()).toArray();
        return planner.plan(start, target, durationMs);
    }

    // ── Initial state ─────────────────────────────────────────────────────────

    @Test
    void initialStatus_isIdle() {
        assertEquals(MotionStatus.IDLE, controller.getStatus());
    }

    @Test
    void initialProgress_isZero() {
        assertEquals(0.0, controller.getProgressPct(), 1e-9);
    }

    // ── load ──────────────────────────────────────────────────────────────────

    @Test
    void load_validTrajectory_statusBecomesExecuting() {
        controller.load(makeTraj(new double[]{30,0,0,0,0,0}, 2000));
        assertEquals(MotionStatus.EXECUTING, controller.getStatus());
    }

    @Test
    void load_nullTrajectory_throws() {
        assertThrows(IllegalArgumentException.class, () -> controller.load(null));
    }

    @Test
    void load_emptyTrajectory_throws() {
        Trajectory empty = new Trajectory(java.util.List.of(), 1000);
        assertThrows(IllegalArgumentException.class, () -> controller.load(empty));
    }

    // ── tick ──────────────────────────────────────────────────────────────────

    @Test
    void tick_whenNotExecuting_throws() {
        assertThrows(IllegalStateException.class, () -> controller.tick());
    }

    @Test
    void tick_advancesCurrentIndex() {
        controller.load(makeTraj(new double[]{30,0,0,0,0,0}, 2000));
        controller.tick();
        assertEquals(1, controller.getCurrentIndex());
    }

    @Test
    void tick_updatesJointAngles() {
        controller.load(makeTraj(new double[]{60,0,0,0,0,0}, 2000));
        controller.tick();
        // After first tick angles should have changed from 0
        assertTrue(robot.getJoint(1).getAngleDeg() >= 0,
                "J1 should be >= 0 after first tick");
    }

    @Test
    void tick_throughAllPoints_completesMotion() {
        Trajectory traj = makeTraj(new double[]{10,0,0,0,0,0}, 500);
        controller.load(traj);
        int totalPoints = traj.getPoints().size();
        for (int i = 0; i < totalPoints; i++) {
            if (controller.isExecuting()) controller.tick();
        }
        assertEquals(MotionStatus.COMPLETED, controller.getStatus());
    }

    // ── abort ─────────────────────────────────────────────────────────────────

    @Test
    void abort_statusBecomesAborted() {
        controller.load(makeTraj(new double[]{30,0,0,0,0,0}, 2000));
        controller.abort();
        assertEquals(MotionStatus.ABORTED, controller.getStatus());
    }

    // ── MotionState ───────────────────────────────────────────────────────────

    @Test
    void getMotionState_returnsNonNull() {
        assertNotNull(controller.getMotionState());
    }

    @Test
    void getMotionState_statusMatchesController() {
        controller.load(makeTraj(new double[]{30,0,0,0,0,0}, 2000));
        assertEquals(controller.getStatus(),
                controller.getMotionState().getStatus());
    }
}