package com.robotdigitaltwin.model;

/**
 * Telemetry data for a single joint at one point in time.
 *
 * Fields:
 *   jointId      — joint index 1–6
 *   name         — joint label e.g. "J1"
 *   positionDeg  — current angle in degrees
 *   velocityDps  — angular velocity in degrees/second
 *   accelerationDps2 — angular acceleration in degrees/second²
 *   temperatureC — motor temperature in degrees Celsius
 *   currentA     — motor current in Amperes
 */
public class JointTelemetry {

    private int    jointId;
    private String name;
    private double positionDeg;
    private double velocityDps;
    private double accelerationDps2;
    private double temperatureC;
    private double currentA;

    public JointTelemetry() {}

    public JointTelemetry(int jointId, String name,
                        double positionDeg,
                        double velocityDps,
                        double accelerationDps2,
                        double temperatureC,
                        double currentA) {
        this.jointId          = jointId;
        this.name             = name;
        this.positionDeg      = positionDeg;
        this.velocityDps      = velocityDps;
        this.accelerationDps2 = accelerationDps2;
        this.temperatureC     = temperatureC;
        this.currentA         = currentA;
    }

    public int    getJointId()          { return jointId; }
    public String getName()             { return name; }
    public double getPositionDeg()      { return positionDeg; }
    public double getVelocityDps()      { return velocityDps; }
    public double getAccelerationDps2() { return accelerationDps2; }
    public double getTemperatureC()     { return temperatureC; }
    public double getCurrentA()         { return currentA; }

    public void setJointId(int jointId)                   { this.jointId = jointId; }
    public void setName(String name)                      { this.name = name; }
    public void setPositionDeg(double positionDeg)        { this.positionDeg = positionDeg; }
    public void setVelocityDps(double velocityDps)        { this.velocityDps = velocityDps; }
    public void setAccelerationDps2(double v)             { this.accelerationDps2 = v; }
    public void setTemperatureC(double temperatureC)      { this.temperatureC = temperatureC; }
    public void setCurrentA(double currentA)              { this.currentA = currentA; }

    @Override
    public String toString() {
        return String.format(
                "JointTelemetry[%s pos=%.2f° vel=%.2f°/s temp=%.1f°C cur=%.2fA]",
                name, positionDeg, velocityDps, temperatureC, currentA);
    }
}