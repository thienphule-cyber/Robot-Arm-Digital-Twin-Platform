package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.AnalyticsReport;
import com.robotdigitaltwin.model.JointMeasurement;
import com.robotdigitaltwin.model.SimulationSession;
import com.robotdigitaltwin.service.AnalyticsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Phase 7 data logging and analytics.
 *
 * Endpoints:
 *   GET  /api/analytics/report            — report for current session
 *   GET  /api/analytics/sessions          — all recorded sessions
 *   GET  /api/analytics/sessions/{id}     — report for specific session
 *   POST /api/analytics/session/start     — start new logging session
 *   POST /api/analytics/session/stop      — stop current session
 *   POST /api/analytics/session/reset     — reset current session
 *   GET  /api/analytics/measurements      — raw measurements for current session
 */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    // ── GET /api/analytics/report ─────────────────────────────────────────────

    @GetMapping("/report")
    public ResponseEntity<AnalyticsReport> getReport() {
        AnalyticsReport report = analyticsService.getCurrentReport();
        if (report == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(report);
    }

    // ── GET /api/analytics/sessions ───────────────────────────────────────────

    @GetMapping("/sessions")
    public ResponseEntity<List<SimulationSession>> getSessions() {
        return ResponseEntity.ok(analyticsService.getAllSessions());
    }

    // ── GET /api/analytics/sessions/{id} ─────────────────────────────────────

    @GetMapping("/sessions/{id}")
    public ResponseEntity<AnalyticsReport> getSessionReport(
            @PathVariable long id) {
        AnalyticsReport report = analyticsService.getReportForSession(id);
        if (report == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(report);
    }

    // ── POST /api/analytics/session/start ────────────────────────────────────

    @PostMapping("/session/start")
    public ResponseEntity<SimulationSession> startSession() {
        SimulationSession session = analyticsService.startSession();
        return ResponseEntity.ok(session);
    }

    // ── POST /api/analytics/session/stop ─────────────────────────────────────

    @PostMapping("/session/stop")
    public ResponseEntity<SimulationSession> stopSession() {
        SimulationSession session = analyticsService.stopSession();
        if (session == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(session);
    }

    // ── POST /api/analytics/session/reset ────────────────────────────────────

    @PostMapping("/session/reset")
    public ResponseEntity<Void> resetSession() {
        analyticsService.resetSession();
        return ResponseEntity.ok().build();
    }

    // ── GET /api/analytics/measurements ──────────────────────────────────────

    @GetMapping("/measurements")
    public ResponseEntity<List<JointMeasurement>> getMeasurements() {
        List<JointMeasurement> measurements =
                analyticsService.getCurrentMeasurements();
        return ResponseEntity.ok(measurements);
    }
}