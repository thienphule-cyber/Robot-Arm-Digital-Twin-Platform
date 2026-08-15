package com.robotdigitaltwin.model;

import com.robotdigitaltwin.fault.FaultType;

/**
 * Represents one injected fault event.
 *
 * Fields:
 *   id          — unique fault event identifier
 *   faultType   — category of fault (e.g. OVERCURRENT, OVERTEMPERATURE)
 *   jointId     — affected joint id (1–6)
 *   jointName   — affected joint label
 *   timestampMs — wall-clock time of injection
 *   active      — true while fault is actively affecting the simulation
 */
public class FaultEvent {

    private long      id;
    private FaultType faultType;
    private int       jointId;
    private String    jointName;
    private long      timestampMs;
    private boolean   active;

    public FaultEvent() {}

    public FaultEvent(long id,
                    FaultType faultType,
                    int jointId,
                    String jointName) {
        this.id          = id;
        this.faultType   = faultType;
        this.jointId     = jointId;
        this.jointName   = jointName;
        this.timestampMs = System.currentTimeMillis();
        this.active      = true;
    }

    public long      getId()          { return id; }
    public FaultType getFaultType()   { return faultType; }
    public int       getJointId()     { return jointId; }
    public String    getJointName()   { return jointName; }
    public long      getTimestampMs() { return timestampMs; }
    public boolean   isActive()       { return active; }

    public void setId(long id)               { this.id = id; }
    public void setFaultType(FaultType ft)   { this.faultType = ft; }
    public void setJointId(int jointId)      { this.jointId = jointId; }
    public void setJointName(String name)    { this.jointName = name; }
    public void setTimestampMs(long ts)      { this.timestampMs = ts; }
    public void setActive(boolean active)    { this.active = active; }

    @Override
    public String toString() {
        return String.format("FaultEvent[%d %s %s active=%s]",
                id, faultType, jointName, active);
    }
}