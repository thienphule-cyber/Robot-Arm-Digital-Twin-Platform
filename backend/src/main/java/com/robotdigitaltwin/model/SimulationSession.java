package com.robotdigitaltwin.model;

/**
 * A recorded simulation session.
 *
 * Fields:
 *   id             — unique session identifier
 *   startTimeMs    — wall-clock time when logging started
 *   endTimeMs      — wall-clock time when session was stopped (0 if active)
 *   status         — ACTIVE | STOPPED | RESET
 *   totalTicks     — total number of ticks recorded
 *   motionCycles   — number of motion commands recorded
 *   totalAlarms    — total alarms generated during session
 *   emergencyStops — number of emergency stops during session
 */
public class SimulationSession {

    private long   id;
    private long   startTimeMs;
    private long   endTimeMs;
    private String status;
    private long   totalTicks;
    private int    motionCycles;
    private int    totalAlarms;
    private int    emergencyStops;

    public SimulationSession() {}

    public SimulationSession(long id, long startTimeMs) {
        this.id           = id;
        this.startTimeMs  = startTimeMs;
        this.endTimeMs    = 0;
        this.status       = "ACTIVE";
        this.totalTicks   = 0;
        this.motionCycles = 0;
        this.totalAlarms  = 0;
        this.emergencyStops = 0;
    }

    public long   getId()             { return id; }
    public long   getStartTimeMs()    { return startTimeMs; }
    public long   getEndTimeMs()      { return endTimeMs; }
    public String getStatus()         { return status; }
    public long   getTotalTicks()     { return totalTicks; }
    public int    getMotionCycles()   { return motionCycles; }
    public int    getTotalAlarms()    { return totalAlarms; }
    public int    getEmergencyStops() { return emergencyStops; }

    public void setId(long id)                     { this.id = id; }
    public void setStartTimeMs(long v)             { this.startTimeMs = v; }
    public void setEndTimeMs(long v)               { this.endTimeMs = v; }
    public void setStatus(String v)                { this.status = v; }
    public void setTotalTicks(long v)              { this.totalTicks = v; }
    public void setMotionCycles(int v)             { this.motionCycles = v; }
    public void setTotalAlarms(int v)              { this.totalAlarms = v; }
    public void setEmergencyStops(int v)           { this.emergencyStops = v; }

    public void incrementTicks()         { this.totalTicks++; }
    public void incrementMotionCycles()  { this.motionCycles++; }
    public void incrementAlarms()        { this.totalAlarms++; }
    public void incrementEmergencyStops(){ this.emergencyStops++; }

    /**
     * Returns session duration in milliseconds.
     * If session is still active, uses current time.
     */
    public long getDurationMs() {
        long end = endTimeMs > 0 ? endTimeMs : System.currentTimeMillis();
        return end - startTimeMs;
    }

    @Override
    public String toString() {
        return String.format("SimulationSession[id=%d status=%s ticks=%d]",
                id, status, totalTicks);
    }
}