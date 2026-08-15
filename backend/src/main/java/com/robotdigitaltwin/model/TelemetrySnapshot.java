package com.robotdigitaltwin.model;

import java.util.List;

/**
 * Full telemetry snapshot for all 6 joints at one tick.
 *
 * Serialised as JSON and broadcast via WebSocket on every tick.
 *
 * Fields:
 *   timestampMs  — wall-clock milliseconds since epoch
 *   tickCount    — simulation tick index
 *   joints       — ordered list of JointTelemetry (J1–J6)
 *   robotStatus  — e.g. "IDLE", "MOVING", "FAULT"
 */
public class TelemetrySnapshot {

    private long              timestampMs;
    private long              tickCount;
    private List<JointTelemetry> joints;
    private String            robotStatus;

    public TelemetrySnapshot() {}

    public TelemetrySnapshot(long timestampMs,
                            long tickCount,
                            List<JointTelemetry> joints,
                            String robotStatus) {
        this.timestampMs = timestampMs;
        this.tickCount   = tickCount;
        this.joints      = joints;
        this.robotStatus = robotStatus;
    }

    public long                 getTimestampMs() { return timestampMs; }
    public long                 getTickCount()   { return tickCount; }
    public List<JointTelemetry> getJoints()      { return joints; }
    public String               getRobotStatus() { return robotStatus; }

    public void setTimestampMs(long timestampMs)           { this.timestampMs = timestampMs; }
    public void setTickCount(long tickCount)               { this.tickCount = tickCount; }
    public void setJoints(List<JointTelemetry> joints)    { this.joints = joints; }
    public void setRobotStatus(String robotStatus)         { this.robotStatus = robotStatus; }

    @Override
    public String toString() {
        return String.format("TelemetrySnapshot[t=%dms tick=%d status=%s joints=%d]",
                timestampMs, tickCount, robotStatus,
                joints != null ? joints.size() : 0);
    }
}