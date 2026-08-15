package com.robotdigitaltwin.sensor;

/**
 * Virtual velocity sensor for a single joint.
 *
 * Computes angular velocity in degrees/second from the
 * difference between the current and previous position,
 * divided by the tick interval.
 *
 * A simple low-pass filter smooths noisy delta readings.
 */
public class VelocitySensor {

    private static final double SMOOTHING = 0.3;   // low-pass coefficient 0–1

    private final double tickIntervalSec;
    private double previousPositionDeg;
    private double smoothedVelocityDps;
    private boolean firstTick;

    public VelocitySensor(double tickIntervalMs) {
        this.tickIntervalSec     = tickIntervalMs / 1000.0;
        this.previousPositionDeg = 0.0;
        this.smoothedVelocityDps = 0.0;
        this.firstTick           = true;
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Updates the sensor with the latest joint position and returns
     * the smoothed velocity in degrees/second.
     *
     * @param currentPositionDeg current joint angle in degrees
     * @return smoothed angular velocity in degrees/second
     */
    public double update(double currentPositionDeg) {
        if (firstTick) {
            previousPositionDeg = currentPositionDeg;
            firstTick           = false;
            return 0.0;
        }

        double rawVelocity = (currentPositionDeg - previousPositionDeg)
                / tickIntervalSec;

        // Low-pass filter: new = alpha * raw + (1 - alpha) * old
        smoothedVelocityDps = SMOOTHING * rawVelocity
                + (1.0 - SMOOTHING) * smoothedVelocityDps;

        previousPositionDeg = currentPositionDeg;
        return smoothedVelocityDps;
    }

    /**
     * Resets the sensor to initial state.
     */
    public void reset() {
        previousPositionDeg = 0.0;
        smoothedVelocityDps = 0.0;
        firstTick           = true;
    }

    public double getSmoothedVelocityDps() { return smoothedVelocityDps; }
    public double getTickIntervalSec()     { return tickIntervalSec; }
}