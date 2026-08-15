package com.robotdigitaltwin.simulation;

import com.robotdigitaltwin.model.Joint;
import com.robotdigitaltwin.model.Robot;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Core simulation engine for Phase 3.
 *
 * Runs a fixed-rate loop (default 50 ms / 20 Hz) that:
 *   1. Advances the SimulationClock by one tick.
 *   2. Computes the interpolated joint angles via PhysicsModel.
 *   3. Applies the new angles to the Robot.
 *   4. Publishes a SimulationState snapshot to all registered listeners.
 *   5. Stops automatically when the target is reached.
 *
 * Lifecycle:
 *   start(targetAngles, durationMs) → RUNNING
 *   pause()                         → PAUSED
 *   resume()                        → RUNNING
 *   stop()                          → STOPPED
 *   reset()                         → IDLE
 */
public class SimulationEngine {

    // ── Constants ─────────────────────────────────────────────────────────────

    private static final long   TICK_INTERVAL_MS  = 50;   // 20 Hz
    private static final double REACH_TOLERANCE   = 0.1;  // degrees

    // ── Core components ───────────────────────────────────────────────────────

    private final Robot                      robot;
    private final SimulationClock            clock;
    private final PhysicsModel               physics;
    private final ScheduledExecutorService   scheduler;

    // ── Motion parameters (set on start) ─────────────────────────────────────

    private double[] startAngles;
    private double[] targetAngles;
    private long     durationMs;

    // ── State ─────────────────────────────────────────────────────────────────

    private volatile SimulationStatus status;
    private ScheduledFuture<?>        tickTask;

    // ── Listeners ─────────────────────────────────────────────────────────────

    private final List<Consumer<SimulationState>> listeners = new ArrayList<>();

    // ── Constructor ───────────────────────────────────────────────────────────

    public SimulationEngine(Robot robot) {
        this.robot     = robot;
        this.clock     = new SimulationClock(TICK_INTERVAL_MS);
        this.physics   = new PhysicsModel();
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "simulation-engine");
            t.setDaemon(true);
            return t;
        });
        this.status = SimulationStatus.IDLE;
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    /**
     * Starts a new simulation motion toward targetAngles over durationMs.
     *
     * Captures the robot's current angles as the start pose.
     *
     * @param targetAngles desired final joint angles in degrees (length 6)
     * @param durationMs   total motion duration in milliseconds
     * @throws IllegalStateException if already RUNNING
     */
    public synchronized void start(double[] targetAngles, long durationMs) {
        if (status == SimulationStatus.RUNNING) {
            throw new IllegalStateException("Simulation is already running.");
        }
        if (targetAngles == null || targetAngles.length != 6) {
            throw new IllegalArgumentException("Exactly 6 target angles required.");
        }
        if (durationMs <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }

        // Capture start pose
        this.startAngles  = robot.getJoints().stream()
                .mapToDouble(Joint::getAngleDeg).toArray();
        this.targetAngles = targetAngles.clone();
        this.durationMs   = durationMs;

        clock.reset();
        status = SimulationStatus.RUNNING;
        robot.setStatus("MOVING");

        scheduleTickTask();
        publishState();
    }

    /**
     * Pauses the simulation. The tick loop is suspended.
     *
     * @throws IllegalStateException if not RUNNING
     */
    public synchronized void pause() {
        if (status != SimulationStatus.RUNNING) {
            throw new IllegalStateException("Simulation is not running.");
        }
        cancelTickTask();
        status = SimulationStatus.PAUSED;
        robot.setStatus("PAUSED");
        publishState();
    }

    /**
     * Resumes a paused simulation from the current joint position.
     *
     * @throws IllegalStateException if not PAUSED
     */
    public synchronized void resume() {
        if (status != SimulationStatus.PAUSED) {
            throw new IllegalStateException("Simulation is not paused.");
        }
        // Re-capture start angles from current position to resume smoothly
        this.startAngles = robot.getJoints().stream()
                .mapToDouble(Joint::getAngleDeg).toArray();
        clock.reset();
        status = SimulationStatus.RUNNING;
        robot.setStatus("MOVING");
        scheduleTickTask();
        publishState();
    }

    /**
     * Stops the simulation. Requires reset() before starting again.
     */
    public synchronized void stop() {
        cancelTickTask();
        status = SimulationStatus.STOPPED;
        robot.setStatus("STOPPED");
        publishState();
    }

    /**
     * Resets the simulation and the robot to the home position.
     */
    public synchronized void reset() {
        cancelTickTask();
        clock.reset();
        robot.resetToHome();
        startAngles  = null;
        targetAngles = null;
        status = SimulationStatus.IDLE;
        publishState();
    }

    // ── Tick ─────────────────────────────────────────────────────────────────

    private void scheduleTickTask() {
        tickTask = scheduler.scheduleAtFixedRate(
                this::tick, 0, TICK_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    private void cancelTickTask() {
        if (tickTask != null && !tickTask.isCancelled()) {
            tickTask.cancel(false);
        }
    }

    /**
     * One simulation step: advance clock, update joints, publish state.
     * Called automatically by the scheduler at TICK_INTERVAL_MS rate.
     */
    private void tick() {
        synchronized (this) {
            if (status != SimulationStatus.RUNNING) return;

            clock.tick();

            double t = (double) clock.getElapsedMs() / durationMs;
            t = Math.min(t, 1.0);

            physics.applyToJoints(robot.getJoints(), startAngles, targetAngles, t);

            // Check if target has been reached
            if (t >= 1.0 || physics.hasReachedTarget(
                    robot.getJoints(), targetAngles, REACH_TOLERANCE)) {
                // Snap to exact target
                for (int i = 0; i < robot.getJoints().size(); i++) {
                    robot.getJoints().get(i).setAngleDeg(targetAngles[i]);
                }
                cancelTickTask();
                status = SimulationStatus.STOPPED;
                robot.setStatus("IDLE");
            }

            publishState();
        }
    }

    // ── State publishing ──────────────────────────────────────────────────────

    private void publishState() {
        SimulationState state = buildState();
        listeners.forEach(l -> l.accept(state));
    }

    private SimulationState buildState() {
        double progress = (durationMs != 0)
                ? Math.min(1.0, (double) clock.getElapsedMs() / durationMs)
                : 0.0;

        return new SimulationState(
                status,
                clock.getElapsedMs(),
                clock.getTickCount(),
                new ArrayList<>(robot.getJoints()),
                progress
        );
    }

    // ── Listener registration ─────────────────────────────────────────────────

    /**
     * Registers a listener that receives a SimulationState on every tick.
     *
     * @param listener consumer called with the latest state
     */
    public void addStateListener(Consumer<SimulationState> listener) {
        listeners.add(listener);
    }

    public void removeStateListener(Consumer<SimulationState> listener) {
        listeners.remove(listener);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public SimulationStatus getStatus() { return status; }

    public SimulationState getCurrentState() { return buildState(); }

    public long getTickIntervalMs() { return TICK_INTERVAL_MS; }
}