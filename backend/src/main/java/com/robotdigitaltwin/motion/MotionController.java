package com.robotdigitaltwin.motion;

import com.robotdigitaltwin.model.Joint;
import com.robotdigitaltwin.model.Robot;
import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryPoint;

import java.util.List;

/**
 * Executes a planned Trajectory by stepping through its points
 * and applying joint angles to the robot on each tick.
 *
 * Designed to be called by SimulationService on every simulation tick.
 * Each call to tick() advances to the next TrajectoryPoint.
 *
 * Lifecycle:
 *   load(trajectory) → EXECUTING
 *   tick() × N       → joint angles updated each call
 *   tick() at end    → COMPLETED
 *   abort()          → ABORTED
 */
public class MotionController {

    private final Robot robot;

    private Trajectory   trajectory;
    private int          currentIndex;
    private MotionStatus status;

    public MotionController(Robot robot) {
        this.robot        = robot;
        this.status       = MotionStatus.IDLE;
        this.currentIndex = 0;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /**
     * Loads a trajectory and prepares for execution.
     *
     * @param trajectory planned trajectory to execute
     * @throws IllegalArgumentException if trajectory is null or empty
     */
    public void load(Trajectory trajectory) {
        if (trajectory == null || trajectory.getPoints() == null
                || trajectory.getPoints().isEmpty()) {
            throw new IllegalArgumentException("Trajectory is null or empty.");
        }
        this.trajectory   = trajectory;
        this.currentIndex = 0;
        this.status       = MotionStatus.EXECUTING;
        robot.setStatus("MOVING");
    }

    /**
     * Advances the motion by one step.
     *
     * Applies the current TrajectoryPoint angles to the robot joints,
     * then increments the index. When the last point is reached,
     * status transitions to COMPLETED.
     *
     * @throws IllegalStateException if not in EXECUTING state
     */
    public void tick() {
        if (status != MotionStatus.EXECUTING) {
            throw new IllegalStateException(
                    "Cannot tick: motion is not executing (status=" + status + ").");
        }

        List<TrajectoryPoint> points = trajectory.getPoints();
        TrajectoryPoint point = points.get(currentIndex);
        applyPoint(point);

        if (currentIndex >= points.size() - 1) {
            status = MotionStatus.COMPLETED;
            robot.setStatus("IDLE");
        } else {
            currentIndex++;
        }
    }

    /**
     * Aborts the ongoing motion immediately.
     * The robot holds its current joint angles.
     */
    public void abort() {
        status = MotionStatus.ABORTED;
        robot.setStatus("IDLE");
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public MotionStatus getStatus()       { return status; }
    public int          getCurrentIndex() { return currentIndex; }

    public boolean isExecuting()  { return status == MotionStatus.EXECUTING; }
    public boolean isCompleted()  { return status == MotionStatus.COMPLETED; }
    public boolean isIdle()       { return status == MotionStatus.IDLE; }

    /**
     * Returns motion progress as a percentage (0.0–100.0).
     */
    public double getProgressPct() {
        if (trajectory == null || trajectory.getPoints().isEmpty()) return 0.0;
        return 100.0 * currentIndex / (trajectory.getPoints().size() - 1);
    }

    public MotionState getMotionState() {
        return new MotionState(
                status,
                currentIndex,
                trajectory,
                getProgressPct()
        );
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private void applyPoint(TrajectoryPoint point) {
        List<Joint> joints  = robot.getJoints();
        double[]    angles  = point.getAngles();
        for (int i = 0; i < Math.min(joints.size(), angles.length); i++) {
            joints.get(i).setAngleDeg(angles[i]);
        }
    }
}