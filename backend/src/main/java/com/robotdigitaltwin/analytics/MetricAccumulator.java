package com.robotdigitaltwin.analytics;

/**
 * Running min / max / average / count accumulator for a single numeric metric.
 *
 * Thread-safe: all operations are synchronised.
 * Reset to initial state via reset().
 */
public class MetricAccumulator {

    private double sum;
    private double min;
    private double max;
    private long   count;

    public MetricAccumulator() {
        reset();
    }

    // ── Operations ────────────────────────────────────────────────────────────

    /**
     * Adds one value to the accumulator.
     *
     * @param value the measurement to record
     */
    public synchronized void add(double value) {
        if (count == 0) {
            min = value;
            max = value;
        } else {
            if (value < min) min = value;
            if (value > max) max = value;
        }
        sum   += value;
        count += 1;
    }

    /**
     * Resets all accumulated values to zero.
     */
    public synchronized void reset() {
        sum   = 0;
        min   = 0;
        max   = 0;
        count = 0;
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public synchronized double getMin()   { return count == 0 ? 0 : min; }
    public synchronized double getMax()   { return count == 0 ? 0 : max; }
    public synchronized double getAvg()   { return count == 0 ? 0 : sum / count; }
    public synchronized double getSum()   { return sum; }
    public synchronized long   getCount() { return count; }
    public synchronized boolean isEmpty() { return count == 0; }
}