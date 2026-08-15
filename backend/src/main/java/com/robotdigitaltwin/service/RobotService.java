package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.Joint;
import com.robotdigitaltwin.model.Robot;
import com.robotdigitaltwin.model.RobotState;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class RobotService {

    private final Robot robot;

    public RobotService() {
        this.robot = new Robot();
    }

    public RobotState getState() {
        return robot.toState();
    }

    public RobotState setJointAngles(Map<Integer, Double> angles) {
        angles.forEach((id, angle) -> {
            Joint joint = robot.getJoint(id);
            joint.setAngleDeg(angle);
        });
        return robot.toState();
    }

    public RobotState reset() {
        robot.resetToHome();
        return robot.toState();
    }
}