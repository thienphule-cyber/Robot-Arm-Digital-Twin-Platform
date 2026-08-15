package com.robotdigitaltwin.safety;

import com.robotdigitaltwin.model.EndEffectorPose;
import com.robotdigitaltwin.model.SafetyViolation;

import java.util.ArrayList;
import java.util.List;

/**
 * Checks whether the end-effector position violates workspace boundaries.
 *
 * Uses the configured SafetyZone to detect:
 *   - WORKSPACE_LIMIT: EE outside the outer cylinder
 *   - COLLISION:       EE inside the forbidden inner zone
 */
public class CollisionChecker {

    private final SafetyZone safetyZone;

    public CollisionChecker() {
        this.safetyZone = new SafetyZone();
    }

    public CollisionChecker(SafetyZone safetyZone) {
        this.safetyZone = safetyZone;
    }

    /**
     * Checks the end-effector pose against workspace limits.
     *
     * @param pose current end-effector pose (mm)
     * @return list of SafetyViolations (empty if all clear)
     */
    public List<SafetyViolation> check(EndEffectorPose pose) {
        List<SafetyViolation> violations = new ArrayList<>();
        if (pose == null) return violations;

        double x = pose.getX();
        double y = pose.getY();
        double z = pose.getZ();

        if (safetyZone.isInCollisionZone(x, y)) {
            violations.add(new SafetyViolation(
                    ViolationType.COLLISION,
                    0, "EE",
                    Math.sqrt(x * x + y * y),
                    safetyZone.getMinReachMm(),
                    String.format("End-effector in collision zone: reach=%.1fmm < min=%.1fmm",
                            Math.sqrt(x * x + y * y), safetyZone.getMinReachMm())
            ));
        } else if (!safetyZone.isWithinWorkspace(x, y, z)) {
            violations.add(new SafetyViolation(
                    ViolationType.WORKSPACE_LIMIT,
                    0, "EE",
                    Math.sqrt(x * x + y * y),
                    safetyZone.getMaxReachMm(),
                    String.format("End-effector outside workspace: reach=%.1fmm, z=%.1fmm",
                            Math.sqrt(x * x + y * y), z)
            ));
        }

        return violations;
    }

    public SafetyZone getSafetyZone() { return safetyZone; }
}