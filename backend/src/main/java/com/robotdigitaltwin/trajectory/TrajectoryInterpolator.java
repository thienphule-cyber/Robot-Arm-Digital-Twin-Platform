package com.robotdigitaltwin.trajectory;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryPoint;

/**
 * Interpolates between two adjacent TrajectoryPoints
 * to find the robot state at any arbitrary timestamp.
 *
 * Uses linear interpolation between the bracketing points.
 */
public class TrajectoryInterpolator {

    /**
     * Returns the interpolated TrajectoryPoint at the given timestamp.
     *
     * If timestampMs is before the first point, the first point is returned.
     * If timestampMs is after the last point, the last point is returned.
     *
     * @param trajectory  planned trajectory
     * @param timestampMs query time in milliseconds from motion start
     * @return            interpolated TrajectoryPoint
     */
    public TrajectoryPoint interpolate(Trajectory trajectory, long timestampMs) {
        if (trajectory == null || trajectory.getPoints() == null
                || trajectory.getPoints().isEmpty()) {
            throw new IllegalArgumentException("Trajectory is null or empty.");
        }

        var points = trajectory.getPoints();

        // Before start
        if (timestampMs <= points.get(0).getTimestampMs()) {
            return points.get(0);
        }

        // After end
        if (timestampMs >= points.get(points.size() - 1).getTimestampMs()) {
            return points.get(points.size() - 1);
        }

        // Find bracketing points
        for (int i = 0; i < points.size() - 1; i++) {
            TrajectoryPoint p0 = points.get(i);
            TrajectoryPoint p1 = points.get(i + 1);

            if (timestampMs >= p0.getTimestampMs()
                    && timestampMs <= p1.getTimestampMs()) {
                double span = p1.getTimestampMs() - p0.getTimestampMs();
                double t    = span > 0
                        ? (timestampMs - p0.getTimestampMs()) / span
                        : 0.0;
                return lerp(p0, p1, t, timestampMs);
            }
        }

        // Fallback: return last point
        return points.get(points.size() - 1);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private TrajectoryPoint lerp(TrajectoryPoint p0,
                                TrajectoryPoint p1,
                                double t,
                                long timestampMs) {
        double[] angles        = lerpArray(p0.getAngles(),        p1.getAngles(),        t);
        double[] velocities    = lerpArray(p0.getVelocities(),    p1.getVelocities(),    t);
        double[] accelerations = lerpArray(p0.getAccelerations(), p1.getAccelerations(), t);

        return new TrajectoryPoint(timestampMs, angles, velocities, accelerations);
    }

    private double[] lerpArray(double[] a, double[] b, double t) {
        if (a == null || b == null) return null;
        double[] result = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            result[i] = a[i] + t * (b[i] - a[i]);
        }
        return result;
    }
}