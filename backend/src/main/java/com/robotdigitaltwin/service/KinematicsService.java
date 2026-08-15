package com.robotdigitaltwin.service;

import com.robotdigitaltwin.kinematics.ForwardKinematics;
import com.robotdigitaltwin.model.EndEffectorPose;
import com.robotdigitaltwin.model.Joint;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Application-layer service for kinematics operations.
 *
 * Wraps ForwardKinematics and exposes it to the REST controller.
 * Delegates current joint state retrieval to RobotService.
 */
@Service
public class KinematicsService {

    private final RobotService robotService;
    private final ForwardKinematics forwardKinematics;

    public KinematicsService(RobotService robotService) {
        this.robotService     = robotService;
        this.forwardKinematics = new ForwardKinematics();
    }

    /**
     * Computes FK from the robot's current joint state.
     *
     * @return EndEffectorPose based on current joint angles
     */
    public EndEffectorPose computeFromCurrentState() {
        List<Joint> joints = robotService.getState().getJoints();
        return forwardKinematics.compute(joints);
    }

    /**
     * Computes FK from a provided array of joint angles.
     *
     * @param anglesDeg array of 6 angles in degrees
     * @return EndEffectorPose
     */
    public EndEffectorPose computeFromAngles(double[] anglesDeg) {
        return forwardKinematics.computeFromDegrees(anglesDeg);
    }
}