package com.robotdigitaltwin.model;

import java.util.ArrayList;
import java.util.List;

public class Robot {

    private List<Joint> joints;
    private String status;

    public Robot() {
        joints = new ArrayList<>();
        joints.add(new Joint(1, "J1", -170, 170));
        joints.add(new Joint(2, "J2",  -90,  90));
        joints.add(new Joint(3, "J3", -120, 120));
        joints.add(new Joint(4, "J4", -170, 170));
        joints.add(new Joint(5, "J5", -120, 120));
        joints.add(new Joint(6, "J6", -170, 170));
        status = "IDLE";
    }

    public List<Joint> getJoints() { return joints; }

    public Joint getJoint(int id) {
        return joints.stream()
                .filter(j -> j.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Joint not found: " + id));
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void resetToHome() {
        joints.forEach(j -> j.setAngleDeg(0.0));
        status = "IDLE";
    }

    public RobotState toState() {
        return new RobotState(new ArrayList<>(joints), status);
    }
}