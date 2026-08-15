package com.robotdigitaltwin.model;

import java.util.List;

public class RobotState {

    private List<Joint> joints;
    private String status;

    public RobotState() {}

    public RobotState(List<Joint> joints, String status) {
        this.joints = joints;
        this.status = status;
    }

    public List<Joint> getJoints() { return joints; }
    public void setJoints(List<Joint> joints) { this.joints = joints; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}