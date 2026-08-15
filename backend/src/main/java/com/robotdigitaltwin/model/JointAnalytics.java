package com.robotdigitaltwin.model;

/**
 * Aggregated analytics for a single joint over a session.
 *
 * Fields per metric: min, max, avg
 * Metrics: position (deg), velocity (deg/s), temperature (°C), current (A)
 */
public class JointAnalytics {

    private int    jointId;
    private String jointName;
    private long   sampleCount;

    // Position (degrees)
    private double minPositionDeg;
    private double maxPositionDeg;
    private double avgPositionDeg;

    // Velocity (degrees/second)
    private double minVelocityDps;
    private double maxVelocityDps;
    private double avgVelocityDps;

    // Temperature (Celsius)
    private double minTemperatureC;
    private double maxTemperatureC;
    private double avgTemperatureC;

    // Current (Amperes)
    private double minCurrentA;
    private double maxCurrentA;
    private double avgCurrentA;

    public JointAnalytics() {}

    public JointAnalytics(int jointId, String jointName) {
        this.jointId   = jointId;
        this.jointName = jointName;
        this.sampleCount = 0;
    }

    public int    getJointId()        { return jointId; }
    public String getJointName()      { return jointName; }
    public long   getSampleCount()    { return sampleCount; }

    public double getMinPositionDeg() { return minPositionDeg; }
    public double getMaxPositionDeg() { return maxPositionDeg; }
    public double getAvgPositionDeg() { return avgPositionDeg; }

    public double getMinVelocityDps() { return minVelocityDps; }
    public double getMaxVelocityDps() { return maxVelocityDps; }
    public double getAvgVelocityDps() { return avgVelocityDps; }

    public double getMinTemperatureC() { return minTemperatureC; }
    public double getMaxTemperatureC() { return maxTemperatureC; }
    public double getAvgTemperatureC() { return avgTemperatureC; }

    public double getMinCurrentA() { return minCurrentA; }
    public double getMaxCurrentA() { return maxCurrentA; }
    public double getAvgCurrentA() { return avgCurrentA; }

    public void setJointId(int v)            { this.jointId = v; }
    public void setJointName(String v)       { this.jointName = v; }
    public void setSampleCount(long v)       { this.sampleCount = v; }
    public void setMinPositionDeg(double v)  { this.minPositionDeg = v; }
    public void setMaxPositionDeg(double v)  { this.maxPositionDeg = v; }
    public void setAvgPositionDeg(double v)  { this.avgPositionDeg = v; }
    public void setMinVelocityDps(double v)  { this.minVelocityDps = v; }
    public void setMaxVelocityDps(double v)  { this.maxVelocityDps = v; }
    public void setAvgVelocityDps(double v)  { this.avgVelocityDps = v; }
    public void setMinTemperatureC(double v) { this.minTemperatureC = v; }
    public void setMaxTemperatureC(double v) { this.maxTemperatureC = v; }
    public void setAvgTemperatureC(double v) { this.avgTemperatureC = v; }
    public void setMinCurrentA(double v)     { this.minCurrentA = v; }
    public void setMaxCurrentA(double v)     { this.maxCurrentA = v; }
    public void setAvgCurrentA(double v)     { this.avgCurrentA = v; }
}