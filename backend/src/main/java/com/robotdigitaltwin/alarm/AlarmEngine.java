package com.robotdigitaltwin.alarm;

import com.robotdigitaltwin.model.Alarm;
import com.robotdigitaltwin.model.SafetyViolation;
import com.robotdigitaltwin.safety.AlarmLevel;
import com.robotdigitaltwin.safety.ViolationType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Converts SafetyViolations into Alarms and maintains alarm history.
 *
 * Alarm level mapping:
 *   JOINT_LIMIT        → HIGH
 *   VELOCITY_LIMIT     → HIGH
 *   ACCELERATION_LIMIT → MEDIUM
 *   TEMPERATURE_LIMIT  → HIGH
 *   CURRENT_LIMIT      → CRITICAL
 *   WORKSPACE_LIMIT    → MEDIUM
 *   COLLISION          → CRITICAL
 *
 * Active alarms remain until acknowledged.
 * History retains the last 100 alarms.
 */
public class AlarmEngine {

    private static final int MAX_HISTORY = 100;

    private final List<Alarm> activeAlarms;
    private final List<Alarm> alarmHistory;
    private final AtomicLong  idCounter;

    public AlarmEngine() {
        this.activeAlarms = new ArrayList<>();
        this.alarmHistory = new ArrayList<>();
        this.idCounter    = new AtomicLong(1);
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Processes a list of SafetyViolations and creates Alarms for each.
     *
     * @param violations violations from SafetyEngine.check()
     * @return list of newly created Alarms
     */
    public List<Alarm> process(List<SafetyViolation> violations) {
        List<Alarm> newAlarms = new ArrayList<>();
        if (violations == null || violations.isEmpty()) return newAlarms;

        for (SafetyViolation violation : violations) {
            Alarm alarm = new Alarm(
                    idCounter.getAndIncrement(),
                    mapToAlarmLevel(violation.getViolationType()),
                    violation.getMessage(),
                    violation.getJointId(),
                    violation.getJointName()
            );
            activeAlarms.add(alarm);
            newAlarms.add(alarm);
            addToHistory(alarm);
        }

        return newAlarms;
    }

    /**
     * Acknowledges all active alarms and moves them out of the active list.
     *
     * @return number of alarms acknowledged
     */
    public int acknowledgeAll() {
        int count = activeAlarms.size();
        activeAlarms.forEach(a -> a.setAcknowledged(true));
        activeAlarms.clear();
        return count;
    }

    /**
     * Returns true when any active alarm is at CRITICAL level.
     */
    public boolean hasCriticalAlarm() {
        return activeAlarms.stream()
                .anyMatch(a -> a.getLevel() == AlarmLevel.CRITICAL);
    }

    /**
     * Clears all active alarms without acknowledging (used after fault clear).
     */
    public void clearActive() {
        activeAlarms.clear();
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public List<Alarm> getActiveAlarms() {
        return Collections.unmodifiableList(activeAlarms);
    }

    public List<Alarm> getAlarmHistory() {
        return Collections.unmodifiableList(alarmHistory);
    }

    public int getActiveAlarmCount()  { return activeAlarms.size(); }
    public int getHistoryAlarmCount() { return alarmHistory.size(); }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private AlarmLevel mapToAlarmLevel(ViolationType type) {
        return switch (type) {
            case CURRENT_LIMIT, COLLISION       -> AlarmLevel.CRITICAL;
            case JOINT_LIMIT, VELOCITY_LIMIT,
                TEMPERATURE_LIMIT              -> AlarmLevel.HIGH;
            case ACCELERATION_LIMIT,
                WORKSPACE_LIMIT                -> AlarmLevel.MEDIUM;
        };
    }

    private void addToHistory(Alarm alarm) {
        if (alarmHistory.size() >= MAX_HISTORY) {
            alarmHistory.remove(0);
        }
        alarmHistory.add(alarm);
    }
}