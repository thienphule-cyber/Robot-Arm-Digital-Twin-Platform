package com.robotdigitaltwin.safety;

import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.SafetyViolation;

import java.util.ArrayList;
import java.util.List;

/**
 * Safety engine that checks all joint telemetry values against
 * configured limits on every simulation tick.
 *
 * Checks performed per joint:
 *   - Joint position within [minLimitDeg, maxLimitDeg]
 *   - Velocity within maxVelocityDps
 *   - Acceleration within maxAccelerationDps2
 *   - Temperature within maxTemperatureC
 *   - Current within maxCurrentA
 *
 * Returns a list of SafetyViolations (empty = all clear).
 */
public class SafetyEngine {

    // ── Default limits ────────────────────────────────────────────────────────

    private static final double MAX_VELOCITY_DPS      = 180.0;
    private static final double MAX_ACCELERATION_DPS2 = 360.0;
    private static final double MAX_TEMPERATURE_C     = 85.0;
    private static final double MAX_CURRENT_A         = 8.0;

    // Joint position limits [min, max] in degrees
    private static final double[][] JOINT_LIMITS = {
        { -170, 170 },
        {  -90,  90 },
        { -120, 120 },
        { -170, 170 },
        { -120, 120 },
        { -170, 170 }
    };

    private final double maxVelocityDps;
    private final double maxAccelerationDps2;
    private final double maxTemperatureC;
    private final double maxCurrentA;

    public SafetyEngine() {
        this.maxVelocityDps      = MAX_VELOCITY_DPS;
        this.maxAccelerationDps2 = MAX_ACCELERATION_DPS2;
        this.maxTemperatureC     = MAX_TEMPERATURE_C;
        this.maxCurrentA         = MAX_CURRENT_A;
    }

    public SafetyEngine(double maxVelocityDps,
                        double maxAccelerationDps2,
                        double maxTemperatureC,
                        double maxCurrentA) {
        this.maxVelocityDps      = maxVelocityDps;
        this.maxAccelerationDps2 = maxAccelerationDps2;
        this.maxTemperatureC     = maxTemperatureC;
        this.maxCurrentA         = maxCurrentA;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Checks all joints and returns any violations found.
     *
     * @param telemetryList JointTelemetry list for all 6 joints
     * @return list of SafetyViolations, empty if all clear
     */
    public List<SafetyViolation> check(List<JointTelemetry> telemetryList) {
        List<SafetyViolation> violations = new ArrayList<>();
        if (telemetryList == null) return violations;

        for (int i = 0; i < Math.min(telemetryList.size(), 6); i++) {
            JointTelemetry jt = telemetryList.get(i);
            checkJointLimits(jt, i, violations);
            checkVelocity(jt, violations);
            checkAcceleration(jt, violations);
            checkTemperature(jt, violations);
            checkCurrent(jt, violations);
        }

        return violations;
    }

    // ── Checks ────────────────────────────────────────────────────────────────

    private void checkJointLimits(JointTelemetry jt, int index,
                                List<SafetyViolation> violations) {
        double min = JOINT_LIMITS[index][0];
        double max = JOINT_LIMITS[index][1];
        double pos = jt.getPositionDeg();

        if (pos < min - 1e-6 || pos > max + 1e-6) {
            violations.add(new SafetyViolation(
                    ViolationType.JOINT_LIMIT,
                    jt.getJointId(), jt.getName(),
                    pos, pos < min ? min : max,
                    String.format("%s position %.2f° outside limits [%.1f, %.1f]",
                            jt.getName(), pos, min, max)
            ));
        }
    }

    private void checkVelocity(JointTelemetry jt,
                                List<SafetyViolation> violations) {
        double vel = Math.abs(jt.getVelocityDps());
        if (vel > maxVelocityDps + 1e-6) {
            violations.add(new SafetyViolation(
                    ViolationType.VELOCITY_LIMIT,
                    jt.getJointId(), jt.getName(),
                    vel, maxVelocityDps,
                    String.format("%s velocity %.2f°/s exceeds limit %.1f°/s",
                            jt.getName(), vel, maxVelocityDps)
            ));
        }
    }

    private void checkAcceleration(JointTelemetry jt,
                                    List<SafetyViolation> violations) {
        double acc = Math.abs(jt.getAccelerationDps2());
        if (acc > maxAccelerationDps2 + 1e-6) {
            violations.add(new SafetyViolation(
                    ViolationType.ACCELERATION_LIMIT,
                    jt.getJointId(), jt.getName(),
                    acc, maxAccelerationDps2,
                    String.format("%s acceleration %.2f°/s² exceeds limit %.1f°/s²",
                            jt.getName(), acc, maxAccelerationDps2)
            ));
        }
    }

    private void checkTemperature(JointTelemetry jt,
                                List<SafetyViolation> violations) {
        if (jt.getTemperatureC() > maxTemperatureC + 1e-6) {
            violations.add(new SafetyViolation(
                    ViolationType.TEMPERATURE_LIMIT,
                    jt.getJointId(), jt.getName(),
                    jt.getTemperatureC(), maxTemperatureC,
                    String.format("%s temperature %.1f°C exceeds limit %.1f°C",
                            jt.getName(), jt.getTemperatureC(), maxTemperatureC)
            ));
        }
    }

    private void checkCurrent(JointTelemetry jt,
                            List<SafetyViolation> violations) {
        if (jt.getCurrentA() > maxCurrentA + 1e-6) {
            violations.add(new SafetyViolation(
                    ViolationType.CURRENT_LIMIT,
                    jt.getJointId(), jt.getName(),
                    jt.getCurrentA(), maxCurrentA,
                    String.format("%s current %.2fA exceeds limit %.1fA",
                            jt.getName(), jt.getCurrentA(), maxCurrentA)
            ));
        }
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public double getMaxVelocityDps()      { return maxVelocityDps; }
    public double getMaxAccelerationDps2() { return maxAccelerationDps2; }
    public double getMaxTemperatureC()     { return maxTemperatureC; }
    public double getMaxCurrentA()         { return maxCurrentA; }
}