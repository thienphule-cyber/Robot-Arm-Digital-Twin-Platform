package com.robotdigitaltwin.sensor;

/**
 * Virtual temperature sensor for a single joint motor.
 *
 * Thermal model:
 *   - Temperature rises proportionally to |velocity| (motor load).
 *   - Temperature decays toward ambient when the joint is idle.
 *   - Small Gaussian noise is added to simulate realistic sensor readings.
 *
 * Parameters:
 *   ambientTempC     — baseline temperature (default 25°C)
 *   heatingRate      — degrees/second per degree/second of velocity
 *   coolingRate      — fraction of excess heat lost per second
 *   maxTempC         — safety ceiling (default 100°C)
 */
public class TemperatureSensor {

    private static final double AMBIENT_TEMP_C  = 25.0;
    private static final double HEATING_RATE    = 0.05;   // °C per (°/s) per tick
    private static final double COOLING_RATE    = 0.02;   // fraction of excess per tick
    private static final double MAX_TEMP_C      = 100.0;
    private static final double NOISE_AMPLITUDE = 0.1;    // ±°C

    private final double tickIntervalSec;
    private double currentTempC;

    public TemperatureSensor(double tickIntervalMs) {
        this.tickIntervalSec = tickIntervalMs / 1000.0;
        this.currentTempC    = AMBIENT_TEMP_C;
    }

    public TemperatureSensor(double tickIntervalMs, double initialTempC) {
        this.tickIntervalSec = tickIntervalMs / 1000.0;
        this.currentTempC    = initialTempC;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Updates the temperature model for one tick.
     *
     * @param velocityDps current joint angular velocity in degrees/second
     * @return simulated temperature in degrees Celsius
     */
    public double update(double velocityDps) {
        double load = Math.abs(velocityDps);

        // Heating from motor load
        double heating = HEATING_RATE * load * tickIntervalSec;

        // Cooling toward ambient
        double excess  = currentTempC - AMBIENT_TEMP_C;
        double cooling = COOLING_RATE * excess * tickIntervalSec;

        // Gaussian noise
        double noise = NOISE_AMPLITUDE * (Math.random() * 2.0 - 1.0);

        currentTempC = currentTempC + heating - cooling + noise;
        currentTempC = Math.max(AMBIENT_TEMP_C,
                    Math.min(MAX_TEMP_C, currentTempC));

        return currentTempC;
    }

    /**
     * Resets temperature to ambient.
     */
    public void reset() {
        currentTempC = AMBIENT_TEMP_C;
    }

    public double getCurrentTempC()  { return currentTempC; }
    public double getAmbientTempC()  { return AMBIENT_TEMP_C; }
    public double getMaxTempC()      { return MAX_TEMP_C; }
    public double getTickIntervalSec() { return tickIntervalSec; }
}