package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.FaultEvent;
import com.robotdigitaltwin.service.SafetyService;
import com.robotdigitaltwin.service.SimulationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FaultControllerTest {

    private FaultController   controller;
    private SafetyService     safetyService;
    private SimulationService simulationService;

    @BeforeEach
    void setUp() {
        simulationService = new SimulationService();
        safetyService     = new SafetyService(simulationService);
        controller        = new FaultController(safetyService, simulationService);
    }

    private Map<String, Object> body(String type, int jointId) {
        return Map.of("type", type, "jointId", jointId);
    }

    // ── POST /api/fault/inject ────────────────────────────────────────────────

    @Test
    void inject_validRequest_returns200() {
        assertEquals(HttpStatus.OK,
                controller.inject(body("OVERCURRENT", 1)).getStatusCode());
    }

    @Test
    void inject_validRequest_bodyNotNull() {
        assertNotNull(controller.inject(body("OVERCURRENT", 1)).getBody());
    }

    @Test
    void inject_correctFaultType() {
        FaultEvent event = controller.inject(body("OVERTEMPERATURE", 2)).getBody();
        assertNotNull(event);
        assertEquals(com.robotdigitaltwin.fault.FaultType.OVERTEMPERATURE,
                event.getFaultType());
    }

    @Test
    void inject_correctJointId() {
        FaultEvent event = controller.inject(body("OVERCURRENT", 3)).getBody();
        assertNotNull(event);
        assertEquals(3, event.getJointId());
    }

    @Test
    void inject_invalidType_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.inject(body("INVALID_TYPE", 1)).getStatusCode());
    }

    @Test
    void inject_invalidJointId_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.inject(body("OVERCURRENT", 9)).getStatusCode());
    }

    @Test
    void inject_missingType_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.inject(Map.of("jointId", 1)).getStatusCode());
    }

    @Test
    void inject_missingJointId_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.inject(Map.of("type", "OVERCURRENT")).getStatusCode());
    }

    @Test
    void inject_jointIdZero_returns400() {
        assertEquals(HttpStatus.BAD_REQUEST,
                controller.inject(body("OVERCURRENT", 0)).getStatusCode());
    }

    @Test
    void inject_allFaultTypes_return200() {
        String[] types = {
            "OVERCURRENT", "OVERTEMPERATURE",
            "ENCODER_FAILURE", "COLLISION", "COMMUNICATION_FAILURE"
        };
        for (String type : types) {
            assertEquals(HttpStatus.OK,
                    controller.inject(body(type, 1)).getStatusCode(),
                    type + " should return 200");
        }
    }

    // ── POST /api/fault/clear ─────────────────────────────────────────────────

    @Test
    void clear_returns200() {
        assertEquals(HttpStatus.OK, controller.clear().getStatusCode());
    }

    @Test
    void clear_bodyIndicatesCleared() {
        controller.inject(body("OVERCURRENT", 1));
        Map<String, Object> body = controller.clear().getBody();
        assertNotNull(body);
        assertEquals(true, body.get("cleared"));
        assertEquals(0, body.get("activeFaults"));
    }

    @Test
    void clear_removesActiveFaults() {
        controller.inject(body("OVERCURRENT", 1));
        controller.clear();
        assertFalse(safetyService.hasActiveFaults());
    }

    // ── GET /api/fault/events ─────────────────────────────────────────────────

    @Test
    void getFaultHistory_returns200() {
        assertEquals(HttpStatus.OK, controller.getFaultHistory().getStatusCode());
    }

    @Test
    void getFaultHistory_initiallyEmpty() {
        assertTrue(controller.getFaultHistory().getBody().isEmpty());
    }

    @Test
    void getFaultHistory_afterInject_containsEvent() {
        controller.inject(body("OVERCURRENT", 1));
        List<FaultEvent> history = controller.getFaultHistory().getBody();
        assertNotNull(history);
        assertEquals(1, history.size());
    }

    // ── GET /api/fault/active ─────────────────────────────────────────────────

    @Test
    void getActiveFaults_returns200() {
        assertEquals(HttpStatus.OK, controller.getActiveFaults().getStatusCode());
    }

    @Test
    void getActiveFaults_initiallyEmpty() {
        assertTrue(controller.getActiveFaults().getBody().isEmpty());
    }

    @Test
    void getActiveFaults_afterInject_containsEvent() {
        controller.inject(body("OVERCURRENT", 1));
        assertEquals(1, controller.getActiveFaults().getBody().size());
    }

    @Test
    void getActiveFaults_afterClear_isEmpty() {
        controller.inject(body("OVERCURRENT", 1));
        controller.clear();
        assertTrue(controller.getActiveFaults().getBody().isEmpty());
    }
}