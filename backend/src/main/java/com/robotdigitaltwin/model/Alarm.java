package com.robotdigitaltwin.model;

import com.robotdigitaltwin.safety.AlarmLevel;

/**
 * Represents one triggered alarm.
 *
 * Fields:
 *   id             — unique alarm identifier
 *   level          — severity (LOW, MEDIUM, HIGH, CRITICAL)
 *   message        — human-readable alarm description
 *   jointId        — affected joint (0 = system-level)
 *   jointName      — affected joint label
 *   timestampMs    — wall-clock time of alarm creation
 *   acknowledged   — true once operator has acknowledged the alarm
 */
public class Alarm {

    private long       id;
    private AlarmLevel level;
    private String     message;
    private int        jointId;
    private String     jointName;
    private long       timestampMs;
    private boolean    acknowledged;

    public Alarm() {}

    public Alarm(long id,
                AlarmLevel level,
                String message,
                int jointId,
                String jointName) {
        this.id           = id;
        this.level        = level;
        this.message      = message;
        this.jointId      = jointId;
        this.jointName    = jointName;
        this.timestampMs  = System.currentTimeMillis();
        this.acknowledged = false;
    }

    public long       getId()           { return id; }
    public AlarmLevel getLevel()        { return level; }
    public String     getMessage()      { return message; }
    public int        getJointId()      { return jointId; }
    public String     getJointName()    { return jointName; }
    public long       getTimestampMs()  { return timestampMs; }
    public boolean    isAcknowledged()  { return acknowledged; }

    public void setId(long id)                     { this.id = id; }
    public void setLevel(AlarmLevel level)         { this.level = level; }
    public void setMessage(String message)         { this.message = message; }
    public void setJointId(int jointId)            { this.jointId = jointId; }
    public void setJointName(String jointName)     { this.jointName = jointName; }
    public void setTimestampMs(long timestampMs)   { this.timestampMs = timestampMs; }
    public void setAcknowledged(boolean ack)       { this.acknowledged = ack; }

    @Override
    public String toString() {
        return String.format("Alarm[%d %s %s '%s' ack=%s]",
                id, level, jointName, message, acknowledged);
    }
}