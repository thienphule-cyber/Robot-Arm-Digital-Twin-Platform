package com.robotdigitaltwin.kinematics;

/**
 * Shared math utilities for the kinematics engine.
 */
public final class KinematicsUtils {

    private KinematicsUtils() {}

    public static double toRadians(double degrees) {
        return Math.toRadians(degrees);
    }

    public static double toDegrees(double radians) {
        return Math.toDegrees(radians);
    }

    /**
     * Clamps value to [min, max].
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Normalises an angle in degrees to [-180, 180).
     */
    public static double normalizeAngleDeg(double degrees) {
        double result = degrees % 360.0;
        if (result >= 180.0)  result -= 360.0;
        if (result < -180.0)  result += 360.0;
        return result;
    }

    /**
     * Returns true when two doubles are equal within the given tolerance.
     */
    public static boolean approxEqual(double a, double b, double tolerance) {
        return Math.abs(a - b) <= tolerance;
    }
}