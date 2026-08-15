package com.robotdigitaltwin.trajectory;

/**
 * Trapezoidal velocity profile for a single joint axis.
 *
 * Divides the motion into three phases:
 *
 *   Acceleration phase  (0           → t_acc)
 *   Constant velocity   (t_acc       → t_acc + t_cruise)
 *   Deceleration phase  (t_acc + t_cruise → durationMs)
 *
 * If the distance is too short for a full trapezoid at the given
 * velocity/acceleration limits, a triangular profile is used instead
 * (cruise phase duration = 0).
 *
 * Usage:
 *   TrapezoidalProfile p = new TrapezoidalProfile(startAngle, endAngle,
 *                                                  durationMs,
 *                                                  maxVelocity,
 *                                                  maxAcceleration);
 *   double pos = p.positionAt(t);   // degrees
 *   double vel = p.velocityAt(t);   // degrees/second
 *   double acc = p.accelerationAt(t); // degrees/second²
 */
public class TrapezoidalProfile {

    private final double startAngle;
    private final double endAngle;
    private final double displacement;  // signed, degrees
    private final double durationSec;   // total duration in seconds
    private final double maxVelocity;   // degrees/second
    private final double maxAcceleration; // degrees/second²

    // Phase boundary times (seconds)
    private final double tAcc;    // end of acceleration phase
    private final double tCruise; // end of cruise phase
    // deceleration ends at durationSec

    // Profile parameters
    private final double peakVelocity;  // actual peak velocity (may be < maxVelocity)

    public TrapezoidalProfile(double startAngle,
                            double endAngle,
                            long durationMs,
                            double maxVelocity,
                            double maxAcceleration) {
        this.startAngle      = startAngle;
        this.endAngle        = endAngle;
        this.displacement    = endAngle - startAngle;
        this.durationSec     = durationMs / 1000.0;
        this.maxVelocity     = maxVelocity;
        this.maxAcceleration = maxAcceleration;

        // Compute time to accelerate to maxVelocity
        double tAccFull = maxVelocity / maxAcceleration;

        // Distance covered during full acceleration + deceleration
        double distAccDec = maxAcceleration * tAccFull * tAccFull;

        double absDisp = Math.abs(displacement);

        if (absDisp < 1e-9) {
            // No motion needed
            tAcc         = 0;
            tCruise      = 0;
            peakVelocity = 0;
        } else if (distAccDec <= absDisp) {
            // Trapezoidal profile — cruise phase exists
            tAcc         = tAccFull;
            double distCruise = absDisp - distAccDec;
            double tCruiseDur = distCruise / maxVelocity;
            tCruise      = tAcc + tCruiseDur;
            peakVelocity = maxVelocity;
        } else {
            // Triangular profile — no cruise phase
            double tPeak = Math.sqrt(absDisp / maxAcceleration);
            tAcc         = tPeak;
            tCruise      = tPeak;
            peakVelocity = maxAcceleration * tPeak;
        }
    }

    // ── Query methods ─────────────────────────────────────────────────────────

    /**
     * Returns the joint position at time t (seconds).
     *
     * @param t time in seconds from motion start
     * @return  position in degrees
     */
    public double positionAt(double t) {
        if (durationSec < 1e-9 || Math.abs(displacement) < 1e-9) return startAngle;

        double sign = displacement >= 0 ? 1.0 : -1.0;
        double absDisp = Math.abs(displacement);

        // Normalise t to the natural profile time
        double ratio = durationSec > 0 ? t / durationSec : 1.0;
        double tNorm = ratio * naturalDuration();

        double pos;
        if (tNorm <= 0) {
            pos = 0;
        } else if (tNorm <= tAcc) {
            // Acceleration phase
            pos = 0.5 * maxAcceleration * tNorm * tNorm;
        } else if (tNorm <= tCruise) {
            // Cruise phase
            double dAcc = 0.5 * maxAcceleration * tAcc * tAcc;
            pos = dAcc + peakVelocity * (tNorm - tAcc);
        } else if (tNorm <= naturalDuration()) {
            // Deceleration phase
            double tDec    = tNorm - tCruise;
            double dAcc    = 0.5 * maxAcceleration * tAcc * tAcc;
            double dCruise = peakVelocity * (tCruise - tAcc);
            pos = dAcc + dCruise + peakVelocity * tDec
                    - 0.5 * maxAcceleration * tDec * tDec;
        } else {
            pos = absDisp;
        }

        return startAngle + sign * Math.min(pos, absDisp);
    }

    /**
     * Returns the joint velocity at time t (seconds), in degrees/second.
     */
    public double velocityAt(double t) {
        if (durationSec < 1e-9 || Math.abs(displacement) < 1e-9) return 0;

        double sign   = displacement >= 0 ? 1.0 : -1.0;
        double ratio  = t / durationSec;
        double tNorm  = ratio * naturalDuration();

        double vel;
        if (tNorm <= 0 || tNorm >= naturalDuration()) {
            vel = 0;
        } else if (tNorm <= tAcc) {
            vel = maxAcceleration * tNorm;
        } else if (tNorm <= tCruise) {
            vel = peakVelocity;
        } else {
            double tDec = tNorm - tCruise;
            vel = peakVelocity - maxAcceleration * tDec;
        }

        return sign * Math.max(0, vel);
    }

    /**
     * Returns the joint acceleration at time t (seconds), in degrees/second².
     */
    public double accelerationAt(double t) {
        if (durationSec < 1e-9 || Math.abs(displacement) < 1e-9) return 0;

        double sign  = displacement >= 0 ? 1.0 : -1.0;
        double ratio = t / durationSec;
        double tNorm = ratio * naturalDuration();

        if (tNorm <= 0 || tNorm >= naturalDuration()) return 0;
        if (tNorm <= tAcc)    return sign * maxAcceleration;
        if (tNorm <= tCruise) return 0;
        return -sign * maxAcceleration;
    }

    /**
     * Returns the natural profile duration (without time scaling).
     */
    public double naturalDuration() {
        if (tCruise > tAcc) {
            return tCruise + tAcc;   // acc + cruise + dec (dec == acc time)
        }
        return 2.0 * tAcc;           // triangular
    }

    public double getStartAngle()      { return startAngle; }
    public double getEndAngle()        { return endAngle; }
    public double getDisplacement()    { return displacement; }
    public double getPeakVelocity()    { return peakVelocity; }
    public double getMaxVelocity()     { return maxVelocity; }
    public double getMaxAcceleration() { return maxAcceleration; }
    public double getDurationSec()     { return durationSec; }
    public double getTAcc()            { return tAcc; }
    public double getTCruise()         { return tCruise; }
}
