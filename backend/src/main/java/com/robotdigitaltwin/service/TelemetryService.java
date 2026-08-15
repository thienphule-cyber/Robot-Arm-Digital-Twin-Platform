package com.robotdigitaltwin.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.robotdigitaltwin.model.Joint;
import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.Robot;
import com.robotdigitaltwin.model.TelemetrySnapshot;
import com.robotdigitaltwin.sensor.VirtualSensorHub;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Application-layer service for Phase 5 telemetry.
 *
 * Runs a 50ms tick loop that:
 *   1. Reads current joint positions from the Robot.
 *   2. Passes them to VirtualSensorHub to generate JointTelemetry.
 *   3. Wraps everything in a TelemetrySnapshot.
 *   4. Broadcasts the snapshot to all registered WebSocket sessions.
 *   5. Notifies registered state listeners.
 *
 * The Robot instance is shared with SimulationService so the telemetry
 * always reflects the live simulation state.
 */
@Service
public class TelemetryService {

    private static final long TICK_INTERVAL_MS = 50;

    private final Robot                    robot;
    private final VirtualSensorHub         sensorHub;
    private final ObjectMapper             objectMapper;
    private final ScheduledExecutorService scheduler;
    private final Set<WebSocketSession>    sessions;
    private final AtomicLong               tickCounter;

    private ScheduledFuture<?>             tickTask;
    private volatile TelemetrySnapshot     latestSnapshot;
    private Consumer<TelemetrySnapshot>    snapshotListener;

    public TelemetryService(SimulationService simulationService) {
        this.robot         = simulationService.getRobot();
        this.sensorHub     = new VirtualSensorHub();
        this.objectMapper  = new ObjectMapper();
        this.sessions      = ConcurrentHashMap.newKeySet();
        this.tickCounter   = new AtomicLong(0);
        this.scheduler     = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "telemetry-tick");
            t.setDaemon(true);
            return t;
        });

        startTickLoop();
    }

    // ── Tick loop ─────────────────────────────────────────────────────────────

    private void startTickLoop() {
        tickTask = scheduler.scheduleAtFixedRate(
                this::tick, 0, TICK_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    private void tick() {
        try {
            List<Joint> joints = robot.getJoints();
            List<JointTelemetry> telemetry = sensorHub.tick(joints);

            TelemetrySnapshot snapshot = new TelemetrySnapshot(
                    System.currentTimeMillis(),
                    tickCounter.incrementAndGet(),
                    telemetry,
                    robot.getStatus()
            );

            latestSnapshot = snapshot;

            if (snapshotListener != null) {
                snapshotListener.accept(snapshot);
            }

            broadcast(snapshot);

        } catch (Exception e) {
            // Prevent scheduler from dying on transient errors
        }
    }

    // ── WebSocket session management ──────────────────────────────────────────

    public void addSession(WebSocketSession session) {
        sessions.add(session);
        // Send latest snapshot immediately on connect
        if (latestSnapshot != null) {
            sendToSession(session, latestSnapshot);
        }
    }

    public void removeSession(WebSocketSession session) {
        sessions.remove(session);
    }

    private void broadcast(TelemetrySnapshot snapshot) {
        if (sessions.isEmpty()) return;
        String json = toJson(snapshot);
        if (json == null) return;
        TextMessage msg = new TextMessage(json);
        sessions.forEach(session -> {
            if (session.isOpen()) {
                sendMessage(session, msg);
            } else {
                sessions.remove(session);
            }
        });
    }

    private void sendToSession(WebSocketSession session,
                                TelemetrySnapshot snapshot) {
        String json = toJson(snapshot);
        if (json != null) sendMessage(session, new TextMessage(json));
    }

    private void sendMessage(WebSocketSession session, TextMessage msg) {
        try {
            synchronized (session) {
                if (session.isOpen()) session.sendMessage(msg);
            }
        } catch (IOException e) {
            sessions.remove(session);
        }
    }

    private String toJson(TelemetrySnapshot snapshot) {
        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (Exception e) {
            return null;
        }
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    /**
     * Returns the most recent TelemetrySnapshot.
     */
    public TelemetrySnapshot getLatestSnapshot() {
        return latestSnapshot;
    }

    /**
     * Returns the most recent JointTelemetry for a single joint (1-based id).
     *
     * @param jointId joint index 1–6
     * @return JointTelemetry or null if no snapshot yet
     */
    public JointTelemetry getJointTelemetry(int jointId) {
        if (latestSnapshot == null) return null;
        return latestSnapshot.getJoints().stream()
                .filter(j -> j.getJointId() == jointId)
                .findFirst()
                .orElse(null);
    }

    /**
     * Registers a listener that receives each TelemetrySnapshot on every tick.
     */
    public void setSnapshotListener(Consumer<TelemetrySnapshot> listener) {
        this.snapshotListener = listener;
    }

    public long getTickCount()     { return tickCounter.get(); }
    public VirtualSensorHub getSensorHub() { return sensorHub; }
}