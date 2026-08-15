package com.robotdigitaltwin.simulation;

import com.robotdigitaltwin.model.Joint;

import java.util.List;

/**
 * Simple physics model for joint motion.
 *
 * Phase 3 implementation: linear interpolation (LERP) between
 * the start angles and target angles over a fixed duration.
 *
 * Phase 4 will replace this with a trapezoidal velocity profile.
 *
 * Usage per tick:
 *   double t = elapsedMs / durationMs;          // 0.0 → 1.0
 *   double angle = lerp(startAngle, targetAngle, t);
 */
public class PhysicsModel {

    /**
     * Computes interpolated joint angles at progress t ∈ [0.0, 1.0].
     *
     * @param startAngles  angles at the beginning of the motion (degrees)
     * @param targetAngles desired final angles (degrees)
     * @param t            interpolation factor, clamped to [0.0, 1.0]
     * @return             interpolated angles in degrees
     */
    public double[] interpolate(double[] startAngles,
                                double[] targetAngles,
                                double t) {
        if (startAngles.length != targetAngles.length) {
            throw new IllegalArgumentException(
                    "startAngles and targetAngles must have the same length.");
        }

        double clampedT = Math.max(0.0, Math.min(1.0, t));
        double[] result = new double[startAngles.length];

        for (int i = 0; i < startAngles.length; i++) {
            result[i] = lerp(startAngles[i], targetAngles[i], clampedT);
        }

        return result;
    }

    /**
     * Applies interpolated angles to the joint list in-place.
     *
     * @param joints       robot joints to update
     * @param startAngles  angles at motion start (degrees)
     * @param targetAngles desired final angles (degrees)
     * @param t            interpolation factor [0.0, 1.0]
     */
    public void applyToJoints(List<Joint> joints,
                            double[] startAngles,
                            double[] targetAngles,
                            double t) {
        double[] interpolated = interpolate(startAngles, targetAngles, t);
        for (int i = 0; i < joints.size(); i++) {
            joints.get(i).setAngleDeg(interpolated[i]);
        }
    }

    /**
     * Linear interpolation between a and b at factor t.
     *
     * @param a start value
     * @param b end value
     * @param t factor [0.0, 1.0]
     * @return  a + t * (b - a)
     */
    public double lerp(double a, double b, double t) {
        return a + t * (b - a);
    }

    /**
     * Returns true when all joints are within tolerance of their targets.
     *
     * @param joints      current joint list
     * @param targetAngles target angles in degrees
     * @param toleranceDeg acceptable error in degrees
     */
    public boolean hasReachedTarget(List<Joint> joints,
                                    double[] targetAngles,
                                    double toleranceDeg) {
        for (int i = 0; i < joints.size(); i++) {
            if (Math.abs(joints.get(i).getAngleDeg() - targetAngles[i]) > toleranceDeg) {
                return false;
            }
        }
        return true;
    }
}