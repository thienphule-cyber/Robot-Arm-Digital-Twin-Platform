package com.robotdigitaltwin.sensor;

import com.robotdigitaltwin.model.Joint;
import com.robotdigitaltwin.model.JointTelemetry;

import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrates all virtual sensors for all 6 joints.
 *
 * On each tick, reads the current joint positions from the robot,
 * updates every sensor, and produces a list of JointTelemetry objects.
 *
 * One sensor instance per joint per sensor type is maintained
 * so that stateful sensors (velocity, acceleration, temperature)
 * can track history across ticks.
 */
public class VirtualSensorHub {

    private static final int    JOINT_COUNT      = 6;
    private static final double TICK_INTERVAL_MS = 50.0;

    private final VelocitySensor[]     velocitySensors;
    private final AccelerationSensor[] accelerationSensors;
    private final TemperatureSensor[]  temperatureSensors;
    private final CurrentSensor[]      currentSensors;

    private long tickCount;

    public VirtualSensorHub() {
        velocitySensors     = new VelocitySensor[JOINT_COUNT];
        accelerationSensors = new AccelerationSensor[JOINT_COUNT];
        temperatureSensors  = new TemperatureSensor[JOINT_COUNT];
        currentSensors      = new CurrentSensor[JOINT_COUNT];

        for (int i = 0; i < JOINT_COUNT; i++) {
            velocitySensors[i]     = new VelocitySensor(TICK_INTERVAL_MS);
            accelerationSensors[i] = new AccelerationSensor(TICK_INTERVAL_MS);
            temperatureSensors[i]  = new TemperatureSensor(TICK_INTERVAL_MS);
            currentSensors[i]      = new CurrentSensor();
        }

        tickCount = 0;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Processes one simulation tick for all joints.
     *
     * @param joints current robot joint list (ordered J1–J6)
     * @return list of JointTelemetry, one per joint
     */
    public List<JointTelemetry> tick(List<Joint> joints) {
        if (joints == null || joints.size() != JOINT_COUNT) {
            throw new IllegalArgumentException(
                    "Exactly 6 joints required for VirtualSensorHub tick.");
        }

        tickCount++;
        List<JointTelemetry> telemetry = new ArrayList<>(JOINT_COUNT);

        for (int i = 0; i < JOINT_COUNT; i++) {
            Joint j = joints.get(i);

            double position     = j.getAngleDeg();
            double velocity     = velocitySensors[i].update(position);
            double acceleration = accelerationSensors[i].update(velocity);
            double temperature  = temperatureSensors[i].update(velocity);
            double current      = currentSensors[i].update(velocity, acceleration);

            telemetry.add(new JointTelemetry(
                    j.getId(),
                    j.getName(),
                    position,
                    velocity,
                    acceleration,
                    temperature,
                    current
            ));
        }

        return telemetry;
    }

    /**
     * Resets all sensors to their initial state.
     */
    public void reset() {
        for (int i = 0; i < JOINT_COUNT; i++) {
            velocitySensors[i].reset();
            accelerationSensors[i].reset();
            temperatureSensors[i].reset();
        }
        tickCount = 0;
    }

    public long   getTickCount()        { return tickCount; }
    public int    getJointCount()       { return JOINT_COUNT; }
    public double getTickIntervalMs()   { return TICK_INTERVAL_MS; }

    // Accessors for individual sensors (used in tests)
    public VelocitySensor     getVelocitySensor(int index)     { return velocitySensors[index]; }
    public AccelerationSensor getAccelerationSensor(int index)  { return accelerationSensors[index]; }
    public TemperatureSensor  getTemperatureSensor(int index)   { return temperatureSensors[index]; }
    public CurrentSensor      getCurrentSensor(int index)       { return currentSensors[index]; }
}