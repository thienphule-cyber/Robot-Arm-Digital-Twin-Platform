package com.robotdigitaltwin.model;

/**
 * Request body for trajectory planning and execution.
 *
 * Fields:
 *   targetAngles    — desired final joint angles in degrees (length 6)
 *   durationMs      — total motion duration in milliseconds
 *   maxVelocity     — maximum joint velocity in degrees/second (default 90)
 *   maxAcceleration — maximum joint acceleration in degrees/second² (default 180)
 */
public class TrajectoryRequest {

    private double[] targetAngles;
    private long     durationMs;
    private double   maxVelocity     = 90.0;
    private double   maxAcceleration = 180.0;

    public TrajectoryRequest() {}

    public TrajectoryRequest(double[] targetAngles, long durationMs) {
        this.targetAngles = targetAngles;
        this.durationMs   = durationMs;
    }

    public double[] getTargetAngles()    { return targetAngles; }
    public long     getDurationMs()      { return durationMs; }
    public double   getMaxVelocity()     { return maxVelocity; }
    public double   getMaxAcceleration() { return maxAcceleration; }

    public void setTargetAngles(double[] targetAngles)      { this.targetAngles = targetAngles; }
    public void setDurationMs(long durationMs)              { this.durationMs = durationMs; }
    public void setMaxVelocity(double maxVelocity)          { this.maxVelocity = maxVelocity; }
    public void setMaxAcceleration(double maxAcceleration)  { this.maxAcceleration = maxAcceleration; }
}