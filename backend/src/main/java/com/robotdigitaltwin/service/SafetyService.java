package com.robotdigitaltwin.service;

import com.robotdigitaltwin.alarm.AlarmEngine;
import com.robotdigitaltwin.fault.FaultInjector;
import com.robotdigitaltwin.fault.FaultType;
import com.robotdigitaltwin.model.Alarm;
import com.robotdigitaltwin.model.FaultEvent;
import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.SafetyViolation;
import com.robotdigitaltwin.safety.SafetyEngine;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Application-layer service for Phase 6 safety and fault simulation.
 *
 * Orchestrates:
 *   SafetyEngine   — checks telemetry against limits
 *   AlarmEngine    — converts violations to alarms
 *   FaultInjector  — injects faults and overrides telemetry
 *
 * Called by TelemetryService on every tick via the snapshot listener.
 * Triggers emergency stop via SimulationService when CRITICAL alarm raised.
 */
@Service
public class SafetyService {

    private final SafetyEngine    safetyEngine;
    private final AlarmEngine     alarmEngine;
    private final FaultInjector   faultInjector;
    private final SimulationService simulationService;

    private volatile boolean      emergencyStopActive;
    private volatile List<SafetyViolation> lastViolations;

    public SafetyService(SimulationService simulationService) {
        this.simulationService  = simulationService;
        this.safetyEngine       = new SafetyEngine();
        this.alarmEngine        = new AlarmEngine();
        this.faultInjector      = new FaultInjector();
        this.emergencyStopActive = false;
        this.lastViolations     = new ArrayList<>();
    }

    // ── Per-tick safety check ─────────────────────────────────────────────────

    /**
     * Runs the full safety pipeline for one tick.
     *
     * 1. Apply active faults to telemetry (override sensor readings).
     * 2. Run SafetyEngine checks on the (possibly modified) telemetry.
     * 3. Convert violations to alarms via AlarmEngine.
     * 4. If any CRITICAL alarm → trigger emergency stop.
     *
     * @param telemetryList current JointTelemetry (may be modified by faults)
     */
    public void processTick(List<JointTelemetry> telemetryList) {
        // Step 1: apply faults
        faultInjector.applyFaults(telemetryList);

        // Step 2: safety checks
        List<SafetyViolation> violations = safetyEngine.check(telemetryList);
        lastViolations = violations;

        // Step 3: generate alarms
        if (!violations.isEmpty()) {
            alarmEngine.process(violations);
        }

        // Step 4: emergency stop on critical alarm
        if (alarmEngine.hasCriticalAlarm() && !emergencyStopActive) {
            triggerEmergencyStop();
        }
    }

    // ── Emergency stop ────────────────────────────────────────────────────────

    private void triggerEmergencyStop() {
        emergencyStopActive = true;
        try {
            simulationService.stop();
        } catch (Exception ignored) {
            // Simulation may already be stopped
        }
    }

    /**
     * Resets the emergency stop flag.
     * Call this after faults are cleared and alarms are acknowledged.
     */
    public void resetEmergencyStop() {
        emergencyStopActive = false;
    }

    // ── Fault injection ───────────────────────────────────────────────────────

    /**
     * Injects a fault for a specific joint.
     *
     * @param faultType type of fault to inject
     * @param jointId   affected joint id (1–6)
     * @param jointName affected joint name
     * @return the created FaultEvent
     */
    public FaultEvent injectFault(FaultType faultType,
                                int jointId,
                                String jointName) {
        return faultInjector.inject(faultType, jointId, jointName);
    }

    /**
     * Clears all active faults and resets the emergency stop.
     */
    public void clearFaults() {
        faultInjector.clearAll();
        alarmEngine.clearActive();
        resetEmergencyStop();
    }

    // ── Alarm management ──────────────────────────────────────────────────────

    /**
     * Acknowledges all active alarms.
     *
     * @return number of alarms acknowledged
     */
    public int acknowledgeAlarms() {
        return alarmEngine.acknowledgeAll();
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public List<Alarm>          getActiveAlarms()        { return alarmEngine.getActiveAlarms(); }
    public List<Alarm>          getAlarmHistory()        { return alarmEngine.getAlarmHistory(); }
    public List<FaultEvent>     getActiveFaults()        { return faultInjector.getActiveFaults(); }
    public List<FaultEvent>     getFaultHistory()        { return faultInjector.getFaultHistory(); }
    public List<SafetyViolation> getLastViolations()     { return lastViolations; }
    public boolean              isEmergencyStopActive()  { return emergencyStopActive; }
    public boolean              hasActiveFaults()        { return faultInjector.hasActiveFaults(); }
    public boolean              hasCriticalAlarm()       { return alarmEngine.hasCriticalAlarm(); }
    public SafetyEngine         getSafetyEngine()        { return safetyEngine; }
    public AlarmEngine          getAlarmEngine()         { return alarmEngine; }
    public FaultInjector        getFaultInjector()       { return faultInjector; }
}