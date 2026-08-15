package com.robotdigitaltwin.sensor;

/**
 * Virtual current sensor for a single joint motor.
 *
 * Current model:
 *   - Base idle current when joint is stationary.
 *   - Current rises linearly with |velocity| (back-EMF model).
 *   - Additional spike during acceleration phase.
 *   - Small noise added for realism.
 *
 * Parameters:
 *   idleCurrentA    — current at rest (default 0.2A)
 *   velocityGain    — A per deg/s of velocity
 *   accelerationGain — A per deg/s² of acceleration
 *   maxCurrentA     — safety ceiling (default 10A)
 */
public class CurrentSensor {

    private static final double IDLE_CURRENT_A    = 0.2;
    private static final double VELOCITY_GAIN     = 0.02;   // A per deg/s
    private static final double ACCELERATION_GAIN = 0.005;  // A per deg/s²
    private static final double MAX_CURRENT_A     = 10.0;
    private static final double NOISE_AMPLITUDE   = 0.05;   // ±A

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Computes simulated motor current for one tick.
     *
     * @param velocityDps     current angular velocity in degrees/second
     * @param accelerationDps2 current angular acceleration in degrees/second²
     * @return simulated motor current in Amperes
     */
    public double update(double velocityDps, double accelerationDps2) {
        double velContribution = VELOCITY_GAIN * Math.abs(velocityDps);
        double accContribution = ACCELERATION_GAIN * Math.abs(accelerationDps2);
        double noise           = NOISE_AMPLITUDE * (Math.random() * 2.0 - 1.0);

        double current = IDLE_CURRENT_A + velContribution + accContribution + noise;
        current = Math.max(0.0, Math.min(MAX_CURRENT_A, current));

        return current;
    }

    public double getIdleCurrentA()    { return IDLE_CURRENT_A; }
    public double getMaxCurrentA()     { return MAX_CURRENT_A; }
    public double getVelocityGain()    { return VELOCITY_GAIN; }
    public double getAccelerationGain(){ return ACCELERATION_GAIN; }
}