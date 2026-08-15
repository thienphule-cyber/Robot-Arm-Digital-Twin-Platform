package com.robotdigitaltwin.fault;

import com.robotdigitaltwin.model.FaultEvent;
import com.robotdigitaltwin.model.JointTelemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Injects faults into the simulation by overriding JointTelemetry values.
 *
 * Each injected fault:
 *   1. Creates a FaultEvent record.
 *   2. Modifies the affected joint's telemetry on every tick.
 *   3. The modified telemetry then triggers SafetyEngine violations.
 *   4. SafetyEngine violations trigger AlarmEngine alarms.
 *   5. CRITICAL alarms trigger emergency stop in SafetyService.
 *
 * Fault override values:
 *   OVERCURRENT         — sets currentA to 12.0A (above 8A limit)
 *   OVERTEMPERATURE     — sets temperatureC to 95.0°C (above 85°C limit)
 *   ENCODER_FAILURE     — adds ±50° noise to positionDeg
 *   COLLISION           — sets velocityDps to 999°/s (extreme violation)
 *   COMMUNICATION_FAILURE — sets velocityDps to 0, freezes position
 */
public class FaultInjector {

    private static final double OVERCURRENT_VALUE     = 12.0;
    private static final double OVERTEMPERATURE_VALUE = 95.0;
    private static final double ENCODER_NOISE_DEG     = 50.0;
    private static final double COLLISION_VELOCITY    = 999.0;

    private final List<FaultEvent> activeFaults;
    private final List<FaultEvent> faultHistory;
    private final AtomicLong       idCounter;

    public FaultInjector() {
        this.activeFaults = new ArrayList<>();
        this.faultHistory = new ArrayList<>();
        this.idCounter    = new AtomicLong(1);
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Injects a fault for the specified joint.
     *
     * @param faultType type of fault to inject
     * @param jointId   affected joint id (1–6)
     * @param jointName affected joint name e.g. "J3"
     * @return the created FaultEvent
     */
    public FaultEvent inject(FaultType faultType, int jointId, String jointName) {
        FaultEvent event = new FaultEvent(
                idCounter.getAndIncrement(),
                faultType,
                jointId,
                jointName
        );
        activeFaults.add(event);
        faultHistory.add(event);
        return event;
    }

    /**
     * Applies all active faults to the telemetry list.
     * Called on every simulation tick after normal sensor readings.
     *
     * @param telemetryList mutable JointTelemetry list (modified in place)
     */
    public void applyFaults(List<JointTelemetry> telemetryList) {
        if (activeFaults.isEmpty() || telemetryList == null) return;

        for (FaultEvent fault : activeFaults) {
            telemetryList.stream()
                    .filter(jt -> jt.getJointId() == fault.getJointId())
                    .findFirst()
                    .ifPresent(jt -> applyFault(fault.getFaultType(), jt));
        }
    }

    /**
     * Clears all active faults.
     */
    public void clearAll() {
        activeFaults.forEach(f -> f.setActive(false));
        activeFaults.clear();
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public boolean              hasActiveFaults()  { return !activeFaults.isEmpty(); }
    public List<FaultEvent>     getActiveFaults()  { return Collections.unmodifiableList(activeFaults); }
    public List<FaultEvent>     getFaultHistory()  { return Collections.unmodifiableList(faultHistory); }
    public int                  getActiveFaultCount()  { return activeFaults.size(); }

    // ── Fault application ─────────────────────────────────────────────────────

    private void applyFault(FaultType type, JointTelemetry jt) {
        switch (type) {
            case OVERCURRENT ->
                jt.setCurrentA(OVERCURRENT_VALUE);

            case OVERTEMPERATURE ->
                jt.setTemperatureC(OVERTEMPERATURE_VALUE);

            case ENCODER_FAILURE -> {
                double noise = ENCODER_NOISE_DEG * (Math.random() * 2.0 - 1.0);
                jt.setPositionDeg(jt.getPositionDeg() + noise);
            }

            case COLLISION ->
                jt.setVelocityDps(COLLISION_VELOCITY);

            case COMMUNICATION_FAILURE -> {
                jt.setVelocityDps(0.0);
                jt.setAccelerationDps2(0.0);
            }
        }
    }

    public double getOvercurrentValue()     { return OVERCURRENT_VALUE; }
    public double getOvertemperatureValue() { return OVERTEMPERATURE_VALUE; }
}