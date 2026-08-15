package com.robotdigitaltwin.trajectory;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryPoint;

import java.util.ArrayList;
import java.util.List;

/**
 * Trajectory planner for the 6-DOF robot arm.
 *
 * Generates a time-sampled Trajectory from the current joint angles
 * to the target joint angles using independent trapezoidal profiles
 * on each joint axis.
 *
 * Sampling rate: 50 ms (matches the SimulationEngine tick interval).
 */
public class TrajectoryPlanner {

    private static final long   SAMPLE_INTERVAL_MS  = 50;
    private static final double DEFAULT_MAX_VEL      = 90.0;   // deg/s
    private static final double DEFAULT_MAX_ACC      = 180.0;  // deg/s²

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Plans a trajectory from startAngles to targetAngles over durationMs.
     *
     * @param startAngles  current joint angles in degrees (length 6)
     * @param targetAngles desired final angles in degrees (length 6)
     * @param durationMs   total motion duration in milliseconds
     * @return             Trajectory with time-sampled points
     */
    public Trajectory plan(double[] startAngles,
                        double[] targetAngles,
                        long durationMs) {
        return plan(startAngles, targetAngles, durationMs,
                DEFAULT_MAX_VEL, DEFAULT_MAX_ACC);
    }

    /**
     * Plans a trajectory with explicit velocity and acceleration limits.
     *
     * @param startAngles    current joint angles in degrees (length 6)
     * @param targetAngles   desired final angles in degrees (length 6)
     * @param durationMs     total motion duration in milliseconds
     * @param maxVelocity    maximum joint velocity in degrees/second
     * @param maxAcceleration maximum joint acceleration in degrees/second²
     * @return               Trajectory with time-sampled points
     */
    public Trajectory plan(double[] startAngles,
                        double[] targetAngles,
                        long durationMs,
                        double maxVelocity,
                        double maxAcceleration) {
        validate(startAngles, targetAngles, durationMs);

        // Build one trapezoidal profile per joint
        TrapezoidalProfile[] profiles = new TrapezoidalProfile[6];
        for (int i = 0; i < 6; i++) {
            profiles[i] = new TrapezoidalProfile(
                    startAngles[i], targetAngles[i],
                    durationMs, maxVelocity, maxAcceleration);
        }

        // Sample the profiles at SAMPLE_INTERVAL_MS
        List<TrajectoryPoint> points = new ArrayList<>();
        for (long t = 0; t <= durationMs; t += SAMPLE_INTERVAL_MS) {
            points.add(sampleAt(profiles, t, durationMs));
        }

        // Guarantee the final point is exactly at target
        if (points.isEmpty() ||
                points.get(points.size() - 1).getTimestampMs() < durationMs) {
            points.add(sampleAt(profiles, durationMs, durationMs));
        }

        return new Trajectory(points, durationMs);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private TrajectoryPoint sampleAt(TrapezoidalProfile[] profiles,
                                    long timestampMs,
                                    long durationMs) {
        double tSec = timestampMs / 1000.0;

        double[] angles        = new double[6];
        double[] velocities    = new double[6];
        double[] accelerations = new double[6];

        for (int i = 0; i < 6; i++) {
            angles[i]        = profiles[i].positionAt(tSec);
            velocities[i]    = profiles[i].velocityAt(tSec);
            accelerations[i] = profiles[i].accelerationAt(tSec);
        }

        return new TrajectoryPoint(timestampMs, angles, velocities, accelerations);
    }

    private void validate(double[] startAngles,
                        double[] targetAngles,
                        long durationMs) {
        if (startAngles == null || startAngles.length != 6) {
            throw new IllegalArgumentException("startAngles must have length 6.");
        }
        if (targetAngles == null || targetAngles.length != 6) {
            throw new IllegalArgumentException("targetAngles must have length 6.");
        }
        if (durationMs <= 0) {
            throw new IllegalArgumentException("durationMs must be positive.");
        }
    }

    public long getSampleIntervalMs() { return SAMPLE_INTERVAL_MS; }
}