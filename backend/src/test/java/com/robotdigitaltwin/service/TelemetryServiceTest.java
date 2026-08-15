package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.TelemetrySnapshot;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class TelemetryServiceTest {

    private SimulationService simulationService;
    private TelemetryService  telemetryService;

    @BeforeEach
    void setUp() throws InterruptedException {
        simulationService = new SimulationService();
        telemetryService  = new TelemetryService(simulationService);
        // Allow at least one tick to occur
        Thread.sleep(100);
    }

    // ── getLatestSnapshot ─────────────────────────────────────────────────────

    @Test
    void getLatestSnapshot_isNotNullAfterOneTick() {
        assertNotNull(telemetryService.getLatestSnapshot());
    }

    @Test
    void getLatestSnapshot_hasSixJoints() {
        TelemetrySnapshot snapshot = telemetryService.getLatestSnapshot();
        assertNotNull(snapshot);
        assertEquals(6, snapshot.getJoints().size());
    }

    @Test
    void getLatestSnapshot_robotStatusNotNull() {
        TelemetrySnapshot snapshot = telemetryService.getLatestSnapshot();
        assertNotNull(snapshot);
        assertNotNull(snapshot.getRobotStatus());
    }

    @Test
    void getLatestSnapshot_timestampIsRecent() {
        TelemetrySnapshot snapshot = telemetryService.getLatestSnapshot();
        assertNotNull(snapshot);
        long now  = System.currentTimeMillis();
        long diff = Math.abs(now - snapshot.getTimestampMs());
        assertTrue(diff < 1000,
                "Snapshot timestamp should be within 1 second of now");
    }

    @Test
    void getLatestSnapshot_allFieldsFinite() {
        TelemetrySnapshot snapshot = telemetryService.getLatestSnapshot();
        assertNotNull(snapshot);
        snapshot.getJoints().forEach(jt -> {
            assertTrue(Double.isFinite(jt.getPositionDeg()),    jt.getName() + " pos NaN");
            assertTrue(Double.isFinite(jt.getVelocityDps()),    jt.getName() + " vel NaN");
            assertTrue(Double.isFinite(jt.getTemperatureC()),   jt.getName() + " temp NaN");
            assertTrue(Double.isFinite(jt.getCurrentA()),       jt.getName() + " curr NaN");
        });
    }

    // ── getJointTelemetry ─────────────────────────────────────────────────────

    @Test
    void getJointTelemetry_validId_returnsData() {
        assertNotNull(telemetryService.getJointTelemetry(1));
    }

    @Test
    void getJointTelemetry_allJoints_returnData() {
        for (int id = 1; id <= 6; id++) {
            assertNotNull(telemetryService.getJointTelemetry(id),
                    "Joint " + id + " telemetry should not be null");
        }
    }

    @Test
    void getJointTelemetry_correctJointId() {
        JointTelemetry jt = telemetryService.getJointTelemetry(3);
        assertNotNull(jt);
        assertEquals(3, jt.getJointId());
    }

    // ── Listener ──────────────────────────────────────────────────────────────

    @Test
    void setSnapshotListener_receivesSnapshot() throws InterruptedException {
        CountDownLatch latch    = new CountDownLatch(1);
        AtomicReference<TelemetrySnapshot> received = new AtomicReference<>();

        telemetryService.setSnapshotListener(snapshot -> {
            received.set(snapshot);
            latch.countDown();
        });

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertNotNull(received.get());
    }

    @Test
    void setSnapshotListener_snapshotHasSixJoints() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<TelemetrySnapshot> received = new AtomicReference<>();

        telemetryService.setSnapshotListener(snapshot -> {
            received.set(snapshot);
            latch.countDown();
        });

        assertTrue(latch.await(2, TimeUnit.SECONDS));
        assertEquals(6, received.get().getJoints().size());
    }

    // ── Tick count ────────────────────────────────────────────────────────────

    @Test
    void getTickCount_greaterThanZeroAfterStart() {
        assertTrue(telemetryService.getTickCount() > 0,
                "Tick count should be > 0 after service starts");
    }
}