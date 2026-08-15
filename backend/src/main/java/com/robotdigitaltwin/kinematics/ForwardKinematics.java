package com.robotdigitaltwin.kinematics;

import com.robotdigitaltwin.model.DHParameters;
import com.robotdigitaltwin.model.EndEffectorPose;
import com.robotdigitaltwin.model.Joint;

import java.util.List;

/**
 * Forward Kinematics engine for the 6-DOF robot arm.
 *
 * Uses the modified Denavit-Hartenberg (Craig) convention.
 *
 * DH table (approximate values for a generic 6-DOF arm, units: mm / radians):
 *
 *   Joint | a      | d      | alpha       | theta offset
 *   ------|--------|--------|-------------|-------------
 *   J1    |   0    | 400    |  0          |  0
 *   J2    | 250    |   0    | -π/2        | -π/2
 *   J3    | 300    |   0    |  0          |  0
 *   J4    |   0    | 300    | -π/2        |  0
 *   J5    |   0    |   0    |  π/2        |  0
 *   J6    |   0    | 100    | -π/2        |  0
 *
 * These values produce a plausible arm reaching ~500–600 mm from the base.
 * Replace with actual robot specs for a real deployment.
 */
public class ForwardKinematics {

    private final List<DHParameters> dhTable;

    public ForwardKinematics() {
        dhTable = buildDHTable();
    }

    // ── DH table ──────────────────────────────────────────────────────────────

    /**
     * Builds the DH parameter table for all 6 joints.
     * Order matches joint ids J1–J6.
     */
    private List<DHParameters> buildDHTable() {
        return List.of(
            new DHParameters(  0, 400,  0,                        0),
            new DHParameters(250,   0, -Math.PI / 2, -Math.PI / 2),
            new DHParameters(300,   0,  0,                        0),
            new DHParameters(  0, 300, -Math.PI / 2,              0),
            new DHParameters(  0,   0,  Math.PI / 2,              0),
            new DHParameters(  0, 100, -Math.PI / 2,              0)
        );
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Computes the end-effector pose from a list of joint objects.
     *
     * @param joints ordered list of 6 joints (J1 first)
     * @return EndEffectorPose with position (mm) and orientation (degrees)
     */
    public EndEffectorPose compute(List<Joint> joints) {
        if (joints == null || joints.size() != 6) {
            throw new IllegalArgumentException("Exactly 6 joints required.");
        }

        double[] anglesDeg = joints.stream()
                .mapToDouble(Joint::getAngleDeg)
                .toArray();

        return computeFromDegrees(anglesDeg);
    }

    /**
     * Computes the end-effector pose from an array of joint angles in degrees.
     *
     * @param anglesDeg array of 6 angles in degrees, index 0 = J1
     * @return EndEffectorPose
     */
    public EndEffectorPose computeFromDegrees(double[] anglesDeg) {
        if (anglesDeg == null || anglesDeg.length != 6) {
            throw new IllegalArgumentException("Exactly 6 joint angles required.");
        }

        TransformationMatrix t = TransformationMatrix.identity();

        for (int i = 0; i < 6; i++) {
            DHParameters dh = dhTable.get(i);
            double theta = KinematicsUtils.toRadians(anglesDeg[i]) + dh.getTheta();
            TransformationMatrix ti = TransformationMatrix.fromDH(
                    dh.getA(), dh.getD(), dh.getAlpha(), theta
            );
            t = t.multiply(ti);
        }

        return new EndEffectorPose(
                t.getX(),
                t.getY(),
                t.getZ(),
                t.getRollDeg(),
                t.getPitchDeg(),
                t.getYawDeg()
        );
    }

    /**
     * Returns the intermediate transformation matrix up to joint n (1-based).
     * Useful for visualising partial chain transforms.
     *
     * @param anglesDeg array of 6 angles in degrees
     * @param n         joint index, 1–6
     * @return transformation matrix T0_n
     */
    public TransformationMatrix computePartial(double[] anglesDeg, int n) {
        if (n < 1 || n > 6) {
            throw new IllegalArgumentException("Joint index must be 1–6.");
        }

        TransformationMatrix t = TransformationMatrix.identity();

        for (int i = 0; i < n; i++) {
            DHParameters dh = dhTable.get(i);
            double theta = KinematicsUtils.toRadians(anglesDeg[i]) + dh.getTheta();
            t = t.multiply(TransformationMatrix.fromDH(
                    dh.getA(), dh.getD(), dh.getAlpha(), theta));
        }

        return t;
    }

    public List<DHParameters> getDHTable() {
        return dhTable;
    }
}