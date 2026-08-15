package com.robotdigitaltwin.simulation;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Monotonic simulation clock.
 *
 * Tracks elapsed simulation time independently of wall-clock time.
 * Thread-safe: tick() and reset() may be called from the simulation thread
 * while getElapsedMs() is read from the WebSocket broadcast thread.
 *
 * Each tick advances the clock by a fixed interval (tickIntervalMs).
 */
public class SimulationClock {

    private final long tickIntervalMs;
    private final AtomicLong tickCount;

    public SimulationClock(long tickIntervalMs) {
        if (tickIntervalMs <= 0) {
            throw new IllegalArgumentException("Tick interval must be positive.");
        }
        this.tickIntervalMs = tickIntervalMs;
        this.tickCount      = new AtomicLong(0);
    }

    // ── Operations ────────────────────────────────────────────────────────────

    /**
     * Advances the clock by one tick.
     */
    public void tick() {
        tickCount.incrementAndGet();
    }

    /**
     * Resets the clock to zero.
     */
    public void reset() {
        tickCount.set(0);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    /**
     * Returns total elapsed simulation time in milliseconds.
     */
    public long getElapsedMs() {
        return tickCount.get() * tickIntervalMs;
    }

    /**
     * Returns total elapsed simulation time in seconds.
     */
    public double getElapsedSeconds() {
        return getElapsedMs() / 1000.0;
    }

    /**
     * Returns the number of ticks since last reset.
     */
    public long getTickCount() {
        return tickCount.get();
    }

    public long getTickIntervalMs() {
        return tickIntervalMs;
    }
}