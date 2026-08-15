package com.robotdigitaltwin.simulation;

import com.robotdigitaltwin.model.Joint;

import java.util.List;

/**
 * Immutable snapshot of the simulation at a single point in time.
 *
 * Serialised as JSON and sent to the browser via WebSocket on every tick.
 *
 * Fields:
 *   status      — current SimulationStatus
 *   elapsedMs   — total elapsed simulation time in milliseconds
 *   tickCount   — number of ticks since last reset
 *   joints      — current joint angles (copy of robot state)
 *   progress    — motion completion 0.0–1.0 (1.0 = target reached)
 */
public class SimulationState {

    private SimulationStatus status;
    private long             elapsedMs;
    private long             tickCount;
    private List<Joint>      joints;
    private double           progress;

    public SimulationState() {}

    public SimulationState(SimulationStatus status,
                        long elapsedMs,
                        long tickCount,
                        List<Joint> joints,
                        double progress) {
        this.status    = status;
        this.elapsedMs = elapsedMs;
        this.tickCount = tickCount;
        this.joints    = joints;
        this.progress  = progress;
    }

    // ── Getters & Setters ────────────────────────────────────────────────────

    public SimulationStatus getStatus()    { return status; }
    public long             getElapsedMs() { return elapsedMs; }
    public long             getTickCount() { return tickCount; }
    public List<Joint>      getJoints()    { return joints; }
    public double           getProgress()  { return progress; }

    public void setStatus(SimulationStatus status)    { this.status = status; }
    public void setElapsedMs(long elapsedMs)          { this.elapsedMs = elapsedMs; }
    public void setTickCount(long tickCount)          { this.tickCount = tickCount; }
    public void setJoints(List<Joint> joints)         { this.joints = joints; }
    public void setProgress(double progress)          { this.progress = progress; }

    @Override
    public String toString() {
        return String.format("SimulationState[status=%s, elapsed=%dms, progress=%.2f]",
                status, elapsedMs, progress);
    }
}