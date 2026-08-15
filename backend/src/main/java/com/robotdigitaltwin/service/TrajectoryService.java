package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.Robot;
import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryRequest;
import com.robotdigitaltwin.motion.MotionController;
import com.robotdigitaltwin.motion.MotionState;
import com.robotdigitaltwin.motion.MotionStatus;
import com.robotdigitaltwin.trajectory.TrajectoryPlanner;
import com.robotdigitaltwin.trajectory.TrajectoryValidator;
import org.springframework.stereotype.Service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * Application-layer service for Phase 4 trajectory operations.
 *
 * Owns the Robot, TrajectoryPlanner, TrajectoryValidator, and MotionController.
 * Exposes plan() and execute() to the REST controller.
 * Runs the MotionController tick loop via a ScheduledExecutorService
 * at the same 50ms rate as the SimulationEngine.
 */
@Service
public class TrajectoryService {

    private static final long TICK_INTERVAL_MS = 50;

    private final Robot                    robot;
    private final TrajectoryPlanner        planner;
    private final TrajectoryValidator      validator;
    private final MotionController         motionController;
    private final ScheduledExecutorService scheduler;

    private ScheduledFuture<?>  tickTask;
    private Trajectory          lastPlannedTrajectory;

    public TrajectoryService() {
        this.robot            = new Robot();
        this.planner          = new TrajectoryPlanner();
        this.validator        = new TrajectoryValidator();
        this.motionController = new MotionController(robot);
        this.scheduler        = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "trajectory-tick");
            t.setDaemon(true);
            return t;
        });
    }

    // ── Plan ─────────────────────────────────────────────────────────────────

    /**
     * Plans a trajectory from the robot's current joint state to the target.
     * Does NOT execute — returns the trajectory for preview.
     *
     * @param request TrajectoryRequest with target angles, duration, constraints
     * @return        planned Trajectory
     * @throws IllegalArgumentException if request is invalid
     */
    public Trajectory plan(TrajectoryRequest request) {
        validateRequest(request);

        double[] startAngles = robot.getJoints().stream()
                .mapToDouble(j -> j.getAngleDeg()).toArray();

        Trajectory trajectory = planner.plan(
                startAngles,
                request.getTargetAngles(),
                request.getDurationMs(),
                request.getMaxVelocity(),
                request.getMaxAcceleration()
        );

        TrajectoryValidator.ValidationResult result = validator.validate(trajectory);
        if (!result.isValid()) {
            throw new IllegalArgumentException(
                    "Trajectory validation failed: " + result.getViolations());
        }

        lastPlannedTrajectory = trajectory;
        return trajectory;
    }

    // ── Execute ───────────────────────────────────────────────────────────────

    /**
     * Plans and immediately begins executing a trajectory.
     *
     * @param request TrajectoryRequest
     * @return        the planned Trajectory being executed
     */
    public synchronized Trajectory execute(TrajectoryRequest request) {
        Trajectory trajectory = plan(request);
        motionController.load(trajectory);
        startTickLoop();
        return trajectory;
    }

    // ── Abort ─────────────────────────────────────────────────────────────────

    /**
     * Aborts the ongoing trajectory execution.
     */
    public synchronized void abort() {
        cancelTickLoop();
        if (motionController.isExecuting()) {
            motionController.abort();
        }
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public MotionState getMotionState() {
        return motionController.getMotionState();
    }

    public MotionStatus getMotionStatus() {
        return motionController.getStatus();
    }

    public Trajectory getLastPlannedTrajectory() {
        return lastPlannedTrajectory;
    }

    public Robot getRobot() { return robot; }

    // ── Tick loop ─────────────────────────────────────────────────────────────

    private void startTickLoop() {
        cancelTickLoop();
        tickTask = scheduler.scheduleAtFixedRate(
                this::tick, 0, TICK_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    private void cancelTickLoop() {
        if (tickTask != null && !tickTask.isCancelled()) {
            tickTask.cancel(false);
        }
    }

    private synchronized void tick() {
        if (!motionController.isExecuting()) {
            cancelTickLoop();
            return;
        }
        motionController.tick();
        if (motionController.isCompleted()) {
            cancelTickLoop();
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void validateRequest(TrajectoryRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("TrajectoryRequest must not be null.");
        }
        if (request.getTargetAngles() == null
                || request.getTargetAngles().length != 6) {
            throw new IllegalArgumentException("targetAngles must have length 6.");
        }
        if (request.getDurationMs() <= 0) {
            throw new IllegalArgumentException("durationMs must be positive.");
        }
    }
}