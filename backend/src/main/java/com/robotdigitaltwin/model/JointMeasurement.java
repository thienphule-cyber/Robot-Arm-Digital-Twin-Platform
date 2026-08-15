package com.robotdigitaltwin.model;

/**
 * One persisted telemetry measurement for a single joint at one tick.
 *
 * Fields:
 *   sessionId       — owning session identifier
 *   tickCount       — simulation tick index within the session
 *   timestampMs     — wall-clock time of measurement
 *   jointId         — joint index 1–6
 *   jointName       — joint label e.g. "J3"
 *   positionDeg     — joint angle in degrees
 *   velocityDps     — angular velocity in degrees/second
 *   accelerationDps2 — angular acceleration in degrees/second²
 *   temperatureC    — motor temperature in Celsius
 *   currentA        — motor current in Amperes
 *   robotStatus     — robot status string at time of measurement
 */
public class JointMeasurement {

    private long   sessionId;
    private long   tickCount;
    private long   timestampMs;
    private int    jointId;
    private String jointName;
    private double positionDeg;
    private double velocityDps;
    private double accelerationDps2;
    private double temperatureC;
    private double currentA;
    private String robotStatus;

    public JointMeasurement() {}

    public JointMeasurement(long sessionId, long tickCount, long timestampMs,
                             int jointId, String jointName,
                             double positionDeg, double velocityDps,
                             double accelerationDps2, double temperatureC,
                             double currentA, String robotStatus) {
        this.sessionId        = sessionId;
        this.tickCount        = tickCount;
        this.timestampMs      = timestampMs;
        this.jointId          = jointId;
        this.jointName        = jointName;
        this.positionDeg      = positionDeg;
        this.velocityDps      = velocityDps;
        this.accelerationDps2 = accelerationDps2;
        this.temperatureC     = temperatureC;
        this.currentA         = currentA;
        this.robotStatus      = robotStatus;
    }

    public long   getSessionId()          { return sessionId; }
    public long   getTickCount()          { return tickCount; }
    public long   getTimestampMs()        { return timestampMs; }
    public int    getJointId()            { return jointId; }
    public String getJointName()          { return jointName; }
    public double getPositionDeg()        { return positionDeg; }
    public double getVelocityDps()        { return velocityDps; }
    public double getAccelerationDps2()   { return accelerationDps2; }
    public double getTemperatureC()       { return temperatureC; }
    public double getCurrentA()           { return currentA; }
    public String getRobotStatus()        { return robotStatus; }

    public void setSessionId(long v)         { this.sessionId = v; }
    public void setTickCount(long v)         { this.tickCount = v; }
    public void setTimestampMs(long v)       { this.timestampMs = v; }
    public void setJointId(int v)            { this.jointId = v; }
    public void setJointName(String v)       { this.jointName = v; }
    public void setPositionDeg(double v)     { this.positionDeg = v; }
    public void setVelocityDps(double v)     { this.velocityDps = v; }
    public void setAccelerationDps2(double v){ this.accelerationDps2 = v; }
    public void setTemperatureC(double v)    { this.temperatureC = v; }
    public void setCurrentA(double v)        { this.currentA = v; }
    public void setRobotStatus(String v)     { this.robotStatus = v; }

    @Override
    public String toString() {
        return String.format(
                "JointMeasurement[session=%d tick=%d %s pos=%.2f° temp=%.1f°C]",
                sessionId, tickCount, jointName, positionDeg, temperatureC);
    }
}