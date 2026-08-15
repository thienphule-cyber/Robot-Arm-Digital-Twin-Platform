package com.robotdigitaltwin.model;

/**
 * A single point on a planned trajectory.
 *
 * Fields:
 *   timestampMs — time offset from motion start in milliseconds
 *   angles      — joint angles at this point in degrees (length 6, J1–J6)
 *   velocities  — joint velocities at this point in degrees/second (length 6)
 *   accelerations — joint accelerations in degrees/second² (length 6)
 */
public class TrajectoryPoint {

    private long     timestampMs;
    private double[] angles;
    private double[] velocities;
    private double[] accelerations;

    public TrajectoryPoint() {}

    public TrajectoryPoint(long timestampMs,
                        double[] angles,
                        double[] velocities,
                        double[] accelerations) {
        this.timestampMs    = timestampMs;
        this.angles         = angles;
        this.velocities     = velocities;
        this.accelerations  = accelerations;
    }

    public long     getTimestampMs()    { return timestampMs; }
    public double[] getAngles()         { return angles; }
    public double[] getVelocities()     { return velocities; }
    public double[] getAccelerations()  { return accelerations; }

    public void setTimestampMs(long timestampMs)          { this.timestampMs = timestampMs; }
    public void setAngles(double[] angles)                { this.angles = angles; }
    public void setVelocities(double[] velocities)        { this.velocities = velocities; }
    public void setAccelerations(double[] accelerations)  { this.accelerations = accelerations; }

    @Override
    public String toString() {
        return String.format("TrajectoryPoint[t=%dms, J1=%.2f°]",
                timestampMs, angles != null ? angles[0] : 0.0);
    }
}