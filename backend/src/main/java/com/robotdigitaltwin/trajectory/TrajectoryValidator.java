package com.robotdigitaltwin.trajectory;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryPoint;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates a planned trajectory against joint limits,
 * velocity caps, and acceleration caps.
 *
 * Joint limits (degrees):
 *   J1: ±170   J2: ±90    J3: ±120
 *   J4: ±170   J5: ±120   J6: ±170
 *
 * Default velocity cap:    90  deg/s per joint
 * Default acceleration cap: 180 deg/s² per joint
 */
public class TrajectoryValidator {

    // Joint position limits [min, max] in degrees
    private static final double[][] JOINT_LIMITS = {
        { -170, 170 },
        {  -90,  90 },
        { -120, 120 },
        { -170, 170 },
        { -120, 120 },
        { -170, 170 }
    };

    private final double maxVelocity;
    private final double maxAcceleration;

    public TrajectoryValidator() {
        this.maxVelocity     = 90.0;
        this.maxAcceleration = 180.0;
    }

    public TrajectoryValidator(double maxVelocity, double maxAcceleration) {
        this.maxVelocity     = maxVelocity;
        this.maxAcceleration = maxAcceleration;
    }

    // ── Result ────────────────────────────────────────────────────────────────

    public static class ValidationResult {
        private final boolean      valid;
        private final List<String> violations;

        public ValidationResult(boolean valid, List<String> violations) {
            this.valid      = valid;
            this.violations = violations;
        }

        public boolean      isValid()      { return valid; }
        public List<String> getViolations() { return violations; }
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Validates all points in a trajectory.
     *
     * @param trajectory planned trajectory to validate
     * @return           ValidationResult with list of any violations found
     */
    public ValidationResult validate(Trajectory trajectory) {
        List<String> violations = new ArrayList<>();

        if (trajectory == null || trajectory.getPoints() == null
                || trajectory.getPoints().isEmpty()) {
            violations.add("Trajectory is null or empty.");
            return new ValidationResult(false, violations);
        }

        for (TrajectoryPoint point : trajectory.getPoints()) {
            checkJointLimits(point, violations);
            checkVelocityLimits(point, violations);
            checkAccelerationLimits(point, violations);
        }

        return new ValidationResult(violations.isEmpty(), violations);
    }

    // ── Checks ────────────────────────────────────────────────────────────────

    private void checkJointLimits(TrajectoryPoint point,
                                List<String> violations) {
        double[] angles = point.getAngles();
        if (angles == null) return;

        for (int i = 0; i < Math.min(angles.length, 6); i++) {
            double min = JOINT_LIMITS[i][0];
            double max = JOINT_LIMITS[i][1];
            if (angles[i] < min - 1e-6 || angles[i] > max + 1e-6) {
                violations.add(String.format(
                        "t=%dms J%d angle %.2f° outside limits [%.1f, %.1f]",
                        point.getTimestampMs(), i + 1, angles[i], min, max));
            }
        }
    }

    private void checkVelocityLimits(TrajectoryPoint point,
                                    List<String> violations) {
        double[] vels = point.getVelocities();
        if (vels == null) return;

        for (int i = 0; i < Math.min(vels.length, 6); i++) {
            if (Math.abs(vels[i]) > maxVelocity + 1e-6) {
                violations.add(String.format(
                        "t=%dms J%d velocity %.2f°/s exceeds limit %.1f°/s",
                        point.getTimestampMs(), i + 1, vels[i], maxVelocity));
            }
        }
    }

    private void checkAccelerationLimits(TrajectoryPoint point,
                                        List<String> violations) {
        double[] accs = point.getAccelerations();
        if (accs == null) return;

        for (int i = 0; i < Math.min(accs.length, 6); i++) {
            if (Math.abs(accs[i]) > maxAcceleration + 1e-6) {
                violations.add(String.format(
                        "t=%dms J%d acceleration %.2f°/s² exceeds limit %.1f°/s²",
                        point.getTimestampMs(), i + 1,
                        accs[i], maxAcceleration));
            }
        }
    }

    public double getMaxVelocity()     { return maxVelocity; }
    public double getMaxAcceleration() { return maxAcceleration; }
}