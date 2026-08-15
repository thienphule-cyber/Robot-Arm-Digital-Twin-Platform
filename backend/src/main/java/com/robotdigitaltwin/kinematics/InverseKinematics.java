package com.robotdigitaltwin.kinematics;

import com.robotdigitaltwin.model.EndEffectorPose;

/**
 * Inverse Kinematics engine — stub for Phase 2.
 *
 * Full implementation is deferred to Phase 4 (Trajectory Planning).
 * Returns zeros for all joints until implemented.
 */
public class InverseKinematics {

    public InverseKinematics() {}

    /**
     * Computes joint angles from a target end-effector pose.
     *
     * @param target desired EndEffectorPose
     * @return array of 6 joint angles in degrees (stub: all zeros)
     */
    public double[] compute(EndEffectorPose target) {
        // TODO: implement analytical or numerical IK in Phase 4
        return new double[]{ 0, 0, 0, 0, 0, 0 };
    }
}