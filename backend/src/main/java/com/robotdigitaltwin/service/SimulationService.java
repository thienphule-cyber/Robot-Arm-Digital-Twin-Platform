package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.Robot;
import com.robotdigitaltwin.simulation.SimulationEngine;
import com.robotdigitaltwin.simulation.SimulationState;
import com.robotdigitaltwin.simulation.SimulationStatus;
import org.springframework.stereotype.Service;

import java.util.function.Consumer;

/**
 * Application-layer service for the simulation engine.
 *
 * Owns the singleton Robot and SimulationEngine instances.
 * Exposes start / pause / resume / stop / reset operations
 * and delegates state queries to the engine.
 */
@Service
public class SimulationService {

    private final Robot            robot;
    private final SimulationEngine engine;

    public SimulationService() {
        this.robot  = new Robot();
        this.engine = new SimulationEngine(robot);
    }

    // ── Commands ──────────────────────────────────────────────────────────────

    /**
     * Starts a simulation motion.
     *
     * @param targetAngles desired final joint angles in degrees
     * @param durationMs   total motion duration in milliseconds
     */
    public void start(double[] targetAngles, long durationMs) {
        engine.start(targetAngles, durationMs);
    }

    /**
     * Pauses a running simulation.
     */
    public void pause() {
        engine.pause();
    }

    /**
     * Resumes a paused simulation.
     */
    public void resume() {
        engine.resume();
    }

    /**
     * Stops the simulation.
     */
    public void stop() {
        engine.stop();
    }

    /**
     * Resets the simulation and returns the robot to home.
     */
    public void reset() {
        engine.reset();
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    /**
     * Returns the current simulation state snapshot.
     */
    public SimulationState getState() {
        return engine.getCurrentState();
    }

    /**
     * Returns the current simulation status enum.
     */
    public SimulationStatus getStatus() {
        return engine.getStatus();
    }

    /**
     * Registers a listener that receives SimulationState on every tick.
     * Used by the WebSocket handler to push updates to the browser.
     *
     * @param listener consumer called with the latest state
     */
    public void addStateListener(Consumer<SimulationState> listener) {
        engine.addStateListener(listener);
    }

    public void removeStateListener(Consumer<SimulationState> listener) {
        engine.removeStateListener(listener);
    }

    public Robot getRobot() { return robot; }
}