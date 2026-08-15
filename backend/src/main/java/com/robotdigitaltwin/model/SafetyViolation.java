package com.robotdigitaltwin.model;

import com.robotdigitaltwin.safety.ViolationType;

/**
 * Represents one safety rule violation detected by SafetyEngine.
 *
 * Fields:
 *   type        — category of violation (e.g. JOINT_LIMIT, TEMPERATURE_LIMIT)
 *   jointId     — affected joint id (1–6), 0 if not joint-specific
 *   jointName   — affected joint label e.g. "J3"
 *   actualValue — the measured value that caused the violation
 *   limitValue  — the threshold that was exceeded
 *   message     — human-readable description
 *   timestampMs — wall-clock time of detection in milliseconds
 */
public class SafetyViolation {

    private ViolationType violationType;
    private int           jointId;
    private String        jointName;
    private double        actualValue;
    private double        limitValue;
    private String        message;
    private long          timestampMs;

    public SafetyViolation() {}

    public SafetyViolation(ViolationType violationType,
                            int jointId,
                            String jointName,
                            double actualValue,
                            double limitValue,
                            String message) {
        this.violationType = violationType;
        this.jointId       = jointId;
        this.jointName     = jointName;
        this.actualValue   = actualValue;
        this.limitValue    = limitValue;
        this.message       = message;
        this.timestampMs   = System.currentTimeMillis();
    }

    public ViolationType getViolationType() { return violationType; }
    public int           getJointId()       { return jointId; }
    public String        getJointName()     { return jointName; }
    public double        getActualValue()   { return actualValue; }
    public double        getLimitValue()    { return limitValue; }
    public String        getMessage()       { return message; }
    public long          getTimestampMs()   { return timestampMs; }

    public void setViolationType(ViolationType v)  { this.violationType = v; }
    public void setJointId(int jointId)            { this.jointId = jointId; }
    public void setJointName(String jointName)     { this.jointName = jointName; }
    public void setActualValue(double actualValue) { this.actualValue = actualValue; }
    public void setLimitValue(double limitValue)   { this.limitValue = limitValue; }
    public void setMessage(String message)         { this.message = message; }
    public void setTimestampMs(long timestampMs)   { this.timestampMs = timestampMs; }

    @Override
    public String toString() {
        return String.format("SafetyViolation[%s %s actual=%.2f limit=%.2f]",
                violationType, jointName, actualValue, limitValue);
    }
}