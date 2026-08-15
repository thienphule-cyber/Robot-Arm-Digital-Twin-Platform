package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.AnalyticsReport;
import com.robotdigitaltwin.model.SimulationSession;
import com.robotdigitaltwin.service.AnalyticsService;
import com.robotdigitaltwin.service.SimulationService;
import com.robotdigitaltwin.service.TelemetryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsControllerTest {

    private AnalyticsController controller;
    private AnalyticsService    analyticsService;

    @BeforeEach
    void setUp() throws InterruptedException {
        SimulationService simService = new SimulationService();
        TelemetryService  telService = new TelemetryService(simService);
        analyticsService  = new AnalyticsService(telService);
        controller        = new AnalyticsController(analyticsService);
        Thread.sleep(100);
    }

    // ── GET /api/analytics/report ─────────────────────────────────────────────

    @Test
    void getReport_withNoSession_returns204() {
        assertEquals(HttpStatus.NO_CONTENT,
                controller.getReport().getStatusCode());
    }

    @Test
    void getReport_withActiveSession_returns200()
            throws InterruptedException {
        analyticsService.startSession();
        Thread.sleep(200);
        assertEquals(HttpStatus.OK,
                controller.getReport().getStatusCode());
    }

    @Test
    void getReport_bodyNotNull_afterSession()
            throws InterruptedException {
        analyticsService.startSession();
        Thread.sleep(200);
        assertNotNull(controller.getReport().getBody());
    }

    // ── GET /api/analytics/sessions ───────────────────────────────────────────

    @Test
    void getSessions_returns200() {
        assertEquals(HttpStatus.OK,
                controller.getSessions().getStatusCode());
    }

    @Test
    void getSessions_initiallyEmpty() {
        List<SimulationSession> sessions =
                controller.getSessions().getBody();
        assertNotNull(sessions);
        assertTrue(sessions.isEmpty());
    }

    @Test
    void getSessions_afterStart_containsSession() {
        analyticsService.startSession();
        assertFalse(controller.getSessions().getBody().isEmpty());
    }

    // ── GET /api/analytics/sessions/{id} ─────────────────────────────────────

    @Test
    void getSessionReport_unknownId_returns404() {
        assertEquals(HttpStatus.NOT_FOUND,
                controller.getSessionReport(999).getStatusCode());
    }

    @Test
    void getSessionReport_knownId_returns200()
            throws InterruptedException {
        SimulationSession s = analyticsService.startSession();
        Thread.sleep(200);
        assertEquals(HttpStatus.OK,
                controller.getSessionReport(s.getId()).getStatusCode());
    }

    // ── POST /api/analytics/session/start ────────────────────────────────────

    @Test
    void startSession_returns200() {
        assertEquals(HttpStatus.OK,
                controller.startSession().getStatusCode());
    }

    @Test
    void startSession_bodyIsActiveSession() {
        SimulationSession s = controller.startSession().getBody();
        assertNotNull(s);
        assertEquals("ACTIVE", s.getStatus());
    }

    // ── POST /api/analytics/session/stop ─────────────────────────────────────

    @Test
    void stopSession_withNoSession_returns204() {
        assertEquals(HttpStatus.NO_CONTENT,
                controller.stopSession().getStatusCode());
    }

    @Test
    void stopSession_withActiveSession_returns200() {
        analyticsService.startSession();
        assertEquals(HttpStatus.OK,
                controller.stopSession().getStatusCode());
    }

    @Test
    void stopSession_bodyIsStoppedSession() {
        analyticsService.startSession();
        SimulationSession s = controller.stopSession().getBody();
        assertNotNull(s);
        assertEquals("STOPPED", s.getStatus());
    }

    // ── POST /api/analytics/session/reset ────────────────────────────────────

    @Test
    void resetSession_returns200() {
        assertEquals(HttpStatus.OK,
                controller.resetSession().getStatusCode());
    }

    @Test
    void resetSession_clearsActiveSession() {
        analyticsService.startSession();
        controller.resetSession();
        assertFalse(analyticsService.hasActiveSession());
    }

    // ── GET /api/analytics/measurements ──────────────────────────────────────

    @Test
    void getMeasurements_returns200() {
        assertEquals(HttpStatus.OK,
                controller.getMeasurements().getStatusCode());
    }

    @Test
    void getMeasurements_withNoSession_returnsEmptyList() {
        assertTrue(controller.getMeasurements().getBody().isEmpty());
    }

    @Test
    void getMeasurements_afterStartAndWait_containsMeasurements()
            throws InterruptedException {
        analyticsService.startSession();
        Thread.sleep(200);
        assertFalse(controller.getMeasurements().getBody().isEmpty());
    }
}