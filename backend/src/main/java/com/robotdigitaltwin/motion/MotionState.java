package com.robotdigitaltwin.motion;

import com.robotdigitaltwin.model.Trajectory;

/**
 * Snapshot of the motion controller at a given instant.
 *
 * Fields:
 *   status        — current MotionStatus
 *   currentPointIndex — index of the trajectory point being executed
 *   trajectory    — the planned trajectory (null if IDLE)
 *   progressPct   — motion completion 0.0–100.0
 */
public class MotionState {

    private MotionStatus status;
    private int          currentPointIndex;
    private Trajectory   trajectory;
    private double       progressPct;

    public MotionState() {}

    public MotionState(MotionStatus status,
                    int currentPointIndex,
                    Trajectory trajectory,
                    double progressPct) {
        this.status            = status;
        this.currentPointIndex = currentPointIndex;
        this.trajectory        = trajectory;
        this.progressPct       = progressPct;
    }

    public MotionStatus getStatus()            { return status; }
    public int          getCurrentPointIndex() { return currentPointIndex; }
    public Trajectory   getTrajectory()        { return trajectory; }
    public double       getProgressPct()       { return progressPct; }

    public void setStatus(MotionStatus status)                    { this.status = status; }
    public void setCurrentPointIndex(int currentPointIndex)       { this.currentPointIndex = currentPointIndex; }
    public void setTrajectory(Trajectory trajectory)              { this.trajectory = trajectory; }
    public void setProgressPct(double progressPct)                { this.progressPct = progressPct; }
}