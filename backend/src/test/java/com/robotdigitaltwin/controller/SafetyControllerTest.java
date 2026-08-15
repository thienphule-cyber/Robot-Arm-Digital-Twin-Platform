package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.Alarm;
import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.service.SafetyService;
import com.robotdigitaltwin.service.SimulationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SafetyControllerTest {

    private SafetyController controller;
    private SafetyService    safetyService;

    @BeforeEach
    void setUp() {
        SimulationService sim = new SimulationService();
        safetyService = new SafetyService(sim);
        controller    = new SafetyController(safetyService);
    }

    private List<JointTelemetry> normalTelemetry() {
        List<JointTelemetry> list = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            list.add(new JointTelemetry(i, "J" + i, 0, 0, 0, 25, 0.2));
        }
        return list;
    }

    // ── GET /api/safety/status ────────────────────────────────────────────────

    @Test
    void getStatus_returns200() {
        assertEquals(HttpStatus.OK, controller.getStatus().getStatusCode());
    }

    @Test
    void getStatus_bodyNotNull() {
        assertNotNull(controller.getStatus().getBody());
    }

    @Test
    void getStatus_initialEmergencyStopFalse() {
        Map<String, Object> body = controller.getStatus().getBody();
        assertNotNull(body);
        assertEquals(false, body.get("emergencyStop"));
    }

    @Test
    void getStatus_afterViolation_emergencyStopTrue() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        Map<String, Object> body = controller.getStatus().getBody();
        assertNotNull(body);
        assertEquals(true, body.get("emergencyStop"));
    }

    // ── GET /api/safety/alarms ────────────────────────────────────────────────

    @Test
    void getActiveAlarms_returns200() {
        assertEquals(HttpStatus.OK, controller.getActiveAlarms().getStatusCode());
    }

    @Test
    void getActiveAlarms_initiallyEmpty() {
        List<Alarm> alarms = controller.getActiveAlarms().getBody();
        assertNotNull(alarms);
        assertTrue(alarms.isEmpty());
    }

    @Test
    void getActiveAlarms_afterViolation_containsAlarm() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        List<Alarm> alarms = controller.getActiveAlarms().getBody();
        assertNotNull(alarms);
        assertFalse(alarms.isEmpty());
    }

    // ── GET /api/safety/alarms/history ────────────────────────────────────────

    @Test
    void getAlarmHistory_returns200() {
        assertEquals(HttpStatus.OK, controller.getAlarmHistory().getStatusCode());
    }

    @Test
    void getAlarmHistory_initiallyEmpty() {
        assertTrue(controller.getAlarmHistory().getBody().isEmpty());
    }

    // ── POST /api/safety/acknowledge ──────────────────────────────────────────

    @Test
    void acknowledgeAlarms_returns200() {
        assertEquals(HttpStatus.OK,
                controller.acknowledgeAlarms().getStatusCode());
    }

    @Test
    void acknowledgeAlarms_clearsActiveAlarms() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        controller.acknowledgeAlarms();
        assertTrue(safetyService.getActiveAlarms().isEmpty());
    }

    @Test
    void acknowledgeAlarms_responseContainsCount() {
        List<JointTelemetry> list = normalTelemetry();
        list.get(0).setCurrentA(9.0);
        safetyService.processTick(list);
        Map<String, Object> body = controller.acknowledgeAlarms().getBody();
        assertNotNull(body);
        assertTrue((int) body.get("acknowledged") > 0);
    }
}