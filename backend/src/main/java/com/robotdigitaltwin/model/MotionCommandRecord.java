package com.robotdigitaltwin.model;

/**
 * A persisted record of one motion command executed during a session.
 *
 * Fields:
 *   sessionId    — owning session identifier
 *   commandIndex — sequential index within the session (0-based)
 *   targetAngles — requested final joint angles in degrees
 *   durationMs   — planned motion duration
 *   startTimeMs  — wall-clock start time
 *   endTimeMs    — wall-clock end time (0 if not yet completed)
 *   completed    — true when motion reached target
 */
public class MotionCommandRecord {

    private long     sessionId;
    private int      commandIndex;
    private double[] targetAngles;
    private long     durationMs;
    private long     startTimeMs;
    private long     endTimeMs;
    private boolean  completed;

    public MotionCommandRecord() {}

    public MotionCommandRecord(long sessionId, int commandIndex,
                                double[] targetAngles, long durationMs) {
        this.sessionId    = sessionId;
        this.commandIndex = commandIndex;
        this.targetAngles = targetAngles;
        this.durationMs   = durationMs;
        this.startTimeMs  = System.currentTimeMillis();
        this.endTimeMs    = 0;
        this.completed    = false;
    }

    public long     getSessionId()    { return sessionId; }
    public int      getCommandIndex() { return commandIndex; }
    public double[] getTargetAngles() { return targetAngles; }
    public long     getDurationMs()   { return durationMs; }
    public long     getStartTimeMs()  { return startTimeMs; }
    public long     getEndTimeMs()    { return endTimeMs; }
    public boolean  isCompleted()     { return completed; }

    public void setSessionId(long v)        { this.sessionId = v; }
    public void setCommandIndex(int v)      { this.commandIndex = v; }
    public void setTargetAngles(double[] v) { this.targetAngles = v; }
    public void setDurationMs(long v)       { this.durationMs = v; }
    public void setStartTimeMs(long v)      { this.startTimeMs = v; }
    public void setEndTimeMs(long v)        { this.endTimeMs = v; }
    public void setCompleted(boolean v)     { this.completed = v; }
}