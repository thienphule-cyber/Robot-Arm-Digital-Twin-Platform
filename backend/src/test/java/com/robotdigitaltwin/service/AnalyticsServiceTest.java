package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.AnalyticsReport;
import com.robotdigitaltwin.model.SimulationSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsServiceTest {

    private AnalyticsService  analyticsService;
    private TelemetryService  telemetryService;

    @BeforeEach
    void setUp() throws InterruptedException {
        SimulationService simService = new SimulationService();
        telemetryService  = new TelemetryService(simService);
        analyticsService  = new AnalyticsService(telemetryService);
        Thread.sleep(100);
    }

    // ── Session lifecycle ─────────────────────────────────────────────────────

    @Test
    void startSession_createsActiveSession() {
        SimulationSession s = analyticsService.startSession();
        assertNotNull(s);
        assertEquals("ACTIVE", s.getStatus());
    }

    @Test
    void startSession_hasActiveSession() {
        analyticsService.startSession();
        assertTrue(analyticsService.hasActiveSession());
    }

    @Test
    void stopSession_returnsStoppedSession() {
        analyticsService.startSession();
        SimulationSession s = analyticsService.stopSession();
        assertNotNull(s);
        assertEquals("STOPPED", s.getStatus());
    }

    @Test
    void stopSession_withNoSession_returnsNull() {
        assertNull(analyticsService.stopSession());
    }

    @Test
    void resetSession_clearsCurrentSession() {
        analyticsService.startSession();
        analyticsService.resetSession();
        assertFalse(analyticsService.hasActiveSession());
    }

    // ── Analytics queries ─────────────────────────────────────────────────────

    @Test
    void getCurrentReport_withNoSession_returnsNull() {
        assertNull(analyticsService.getCurrentReport());
    }

    @Test
    void getCurrentReport_afterStartAndWait_returnsReport()
            throws InterruptedException {
        analyticsService.startSession();
        Thread.sleep(200);  // allow a few ticks to be logged
        AnalyticsReport report = analyticsService.getCurrentReport();
        assertNotNull(report);
    }

    @Test
    void getCurrentReport_hasSixJointAnalytics()
            throws InterruptedException {
        analyticsService.startSession();
        Thread.sleep(200);
        AnalyticsReport report = analyticsService.getCurrentReport();
        assertNotNull(report);
        assertEquals(6, report.getJointAnalytics().size());
    }

    @Test
    void getAllSessions_afterStart_containsSession() {
        analyticsService.startSession();
        assertFalse(analyticsService.getAllSessions().isEmpty());
    }

    @Test
    void getAllSessions_afterMultipleStarts_containsAll() {
        analyticsService.startSession();
        analyticsService.stopSession();
        analyticsService.startSession();
        assertEquals(2, analyticsService.getAllSessions().size());
    }

    @Test
    void getReportForSession_unknownId_returnsNull() {
        assertNull(analyticsService.getReportForSession(999));
    }

    @Test
    void getCurrentMeasurements_withNoSession_returnsEmpty() {
        assertTrue(analyticsService.getCurrentMeasurements().isEmpty());
    }

    @Test
    void getCurrentMeasurements_afterStartAndWait_containsMeasurements()
            throws InterruptedException {
        analyticsService.startSession();
        Thread.sleep(200);
        assertFalse(analyticsService.getCurrentMeasurements().isEmpty());
    }
}