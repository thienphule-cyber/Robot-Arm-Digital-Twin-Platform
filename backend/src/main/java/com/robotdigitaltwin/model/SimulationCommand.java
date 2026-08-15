package com.robotdigitaltwin.model;

/**
 * Command sent to the simulation engine to start a motion.
 *
 * Fields:
 *   targetAngles — desired final joint angles in degrees (length 6)
 *   durationMs   — total motion duration in milliseconds
 */
public class SimulationCommand {

    private double[] targetAngles;
    private long     durationMs;

    public SimulationCommand() {}

    public SimulationCommand(double[] targetAngles, long durationMs) {
        this.targetAngles = targetAngles;
        this.durationMs   = durationMs;
    }

    public double[] getTargetAngles() { return targetAngles; }
    public long     getDurationMs()   { return durationMs; }

    public void setTargetAngles(double[] targetAngles) { this.targetAngles = targetAngles; }
    public void setDurationMs(long durationMs)         { this.durationMs = durationMs; }
}