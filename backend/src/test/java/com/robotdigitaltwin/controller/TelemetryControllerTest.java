package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.TelemetrySnapshot;
import com.robotdigitaltwin.service.SimulationService;
import com.robotdigitaltwin.service.TelemetryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

class TelemetryControllerTest {

    private TelemetryController controller;

    @BeforeEach
    void setUp() throws InterruptedException {
        SimulationService simulationService = new SimulationService();
        TelemetryService  telemetryService  =
                new TelemetryService(simulationService);
        controller = new TelemetryController(telemetryService);
        // Allow at least one tick
        Thread.sleep(100);
    }

    // ── GET /api/telemetry/current ────────────────────────────────────────────

    @Test
    void getCurrent_returns200() {
        assertEquals(HttpStatus.OK,
                controller.getCurrent().getStatusCode());
    }

    @Test
    void getCurrent_bodyNotNull() {
        assertNotNull(controller.getCurrent().getBody());
    }

    @Test
    void getCurrent_hasSixJoints() {
        TelemetrySnapshot snapshot = controller.getCurrent().getBody();
        assertNotNull(snapshot);
        assertEquals(6, snapshot.getJoints().size());
    }

    @Test
    void getCurrent_tickCountGreaterThanZero() {
        TelemetrySnapshot snapshot = controller.getCurrent().getBody();
        assertNotNull(snapshot);
        assertTrue(snapshot.getTickCount() > 0);
    }

    @Test
    void getCurrent_robotStatusNotNull() {
        TelemetrySnapshot snapshot = controller.getCurrent().getBody();
        assertNotNull(snapshot);
        assertNotNull(snapshot.getRobotStatus());
    }

    @Test
    void getCurrent_allTemperaturesAboveAmbient() {
        TelemetrySnapshot snapshot = controller.getCurrent().getBody();
        assertNotNull(snapshot);
        snapshot.getJoints().forEach(jt ->
                assertTrue(jt.getTemperatureC() >= 25.0));
    }

    // ── GET /api/telemetry/joint/{id} ─────────────────────────────────────────

    @Test
    void getJointTelemetry_validId1_returns200() {
        assertEquals(HttpStatus.OK,
                controller.getJointTelemetry(1).getStatusCode());
    }

    @Test
    void getJointTelemetry_validId6_returns200() {
        assertEquals(HttpStatus.OK,
                controller.getJointTelemetry(6).getStatusCode());
    }

    @Test
    void getJointTelemetry_validId_bodyNotNull() {
        assertNotNull(controller.getJointTelemetry(1).getBody());
    }

    @Test
    void getJointTelemetry_correctJointIdReturned() {
        JointTelemetry jt = controller.getJointTelemetry(3).getBody();
        assertNotNull(jt);
        assertEquals(3, jt.getJointId());
    }

    @Test
    void getJointTelemetry_idZero_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.getJointTelemetry(0).getStatusCode());
    }

    @Test
    void getJointTelemetry_idSeven_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.getJointTelemetry(7).getStatusCode());
    }

    @Test
    void getJointTelemetry_allJoints_returns200() {
        for (int id = 1; id <= 6; id++) {
            ResponseEntity<JointTelemetry> res =
                    controller.getJointTelemetry(id);
            assertEquals(HttpStatus.OK, res.getStatusCode(),
                    "Joint " + id + " should return 200");
        }
    }

    @Test
    void getJointTelemetry_temperatureAboveAmbient() {
        JointTelemetry jt = controller.getJointTelemetry(1).getBody();
        assertNotNull(jt);
        assertTrue(jt.getTemperatureC() >= 25.0);
    }

    @Test
    void getJointTelemetry_currentNonNegative() {
        JointTelemetry jt = controller.getJointTelemetry(1).getBody();
        assertNotNull(jt);
        assertTrue(jt.getCurrentA() >= 0.0);
    }
}