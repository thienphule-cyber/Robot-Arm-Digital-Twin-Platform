package com.robotdigitaltwin.model;

import java.util.List;

/**
 * Full analytics report for one simulation session.
 *
 * Fields:
 *   session          — session metadata
 *   jointAnalytics   — per-joint statistics (6 entries)
 *   simulationTimeSec — total recorded time in seconds
 *   maxTemperatureC  — highest temperature observed across all joints
 *   maxCurrentA      — highest current observed across all joints
 *   maxVelocityDps   — highest velocity observed across all joints
 */
public class AnalyticsReport {

    private SimulationSession  session;
    private List<JointAnalytics> jointAnalytics;
    private double             simulationTimeSec;
    private double             maxTemperatureC;
    private double             maxCurrentA;
    private double             maxVelocityDps;

    public AnalyticsReport() {}

    public AnalyticsReport(SimulationSession session,
                            List<JointAnalytics> jointAnalytics,
                            double simulationTimeSec,
                            double maxTemperatureC,
                            double maxCurrentA,
                            double maxVelocityDps) {
        this.session           = session;
        this.jointAnalytics    = jointAnalytics;
        this.simulationTimeSec = simulationTimeSec;
        this.maxTemperatureC   = maxTemperatureC;
        this.maxCurrentA       = maxCurrentA;
        this.maxVelocityDps    = maxVelocityDps;
    }

    public SimulationSession    getSession()           { return session; }
    public List<JointAnalytics> getJointAnalytics()    { return jointAnalytics; }
    public double               getSimulationTimeSec() { return simulationTimeSec; }
    public double               getMaxTemperatureC()   { return maxTemperatureC; }
    public double               getMaxCurrentA()       { return maxCurrentA; }
    public double               getMaxVelocityDps()    { return maxVelocityDps; }

    public void setSession(SimulationSession v)              { this.session = v; }
    public void setJointAnalytics(List<JointAnalytics> v)   { this.jointAnalytics = v; }
    public void setSimulationTimeSec(double v)               { this.simulationTimeSec = v; }
    public void setMaxTemperatureC(double v)                 { this.maxTemperatureC = v; }
    public void setMaxCurrentA(double v)                     { this.maxCurrentA = v; }
    public void setMaxVelocityDps(double v)                  { this.maxVelocityDps = v; }
}