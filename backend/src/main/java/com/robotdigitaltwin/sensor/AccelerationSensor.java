package com.robotdigitaltwin.sensor;

/**
 * Virtual acceleration sensor for a single joint.
 *
 * Computes angular acceleration in degrees/second² from the
 * difference between the current and previous velocity readings,
 * divided by the tick interval.
 *
 * A simple low-pass filter smooths the output.
 */
public class AccelerationSensor {

    private static final double SMOOTHING = 0.3;

    private final double tickIntervalSec;
    private double previousVelocityDps;
    private double smoothedAccDps2;
    private boolean firstTick;

    public AccelerationSensor(double tickIntervalMs) {
        this.tickIntervalSec    = tickIntervalMs / 1000.0;
        this.previousVelocityDps = 0.0;
        this.smoothedAccDps2    = 0.0;
        this.firstTick          = true;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Updates the sensor with the latest velocity and returns
     * the smoothed acceleration in degrees/second².
     *
     * @param currentVelocityDps current angular velocity in degrees/second
     * @return smoothed angular acceleration in degrees/second²
     */
    public double update(double currentVelocityDps) {
        if (firstTick) {
            previousVelocityDps = currentVelocityDps;
            firstTick           = false;
            return 0.0;
        }

        double rawAcc = (currentVelocityDps - previousVelocityDps)
                / tickIntervalSec;

        smoothedAccDps2 = SMOOTHING * rawAcc
                + (1.0 - SMOOTHING) * smoothedAccDps2;

        previousVelocityDps = currentVelocityDps;
        return smoothedAccDps2;
    }

    /**
     * Resets the sensor to initial state.
     */
    public void reset() {
        previousVelocityDps = 0.0;
        smoothedAccDps2     = 0.0;
        firstTick           = true;
    }

    public double getSmoothedAccDps2()   { return smoothedAccDps2; }
    public double getTickIntervalSec()   { return tickIntervalSec; }
}