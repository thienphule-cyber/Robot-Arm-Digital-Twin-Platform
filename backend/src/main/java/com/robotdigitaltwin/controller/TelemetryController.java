package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.JointTelemetry;
import com.robotdigitaltwin.model.TelemetrySnapshot;
import com.robotdigitaltwin.service.TelemetryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Phase 5 telemetry.
 *
 * Endpoints:
 *   GET /api/telemetry/current      — latest TelemetrySnapshot (all 6 joints)
 *   GET /api/telemetry/joint/{id}   — latest JointTelemetry for one joint (1–6)
 */
@RestController
@RequestMapping("/api/telemetry")
public class TelemetryController {

    private final TelemetryService telemetryService;

    public TelemetryController(TelemetryService telemetryService) {
        this.telemetryService = telemetryService;
    }

    // ── GET /api/telemetry/current ────────────────────────────────────────────

    @GetMapping("/current")
    public ResponseEntity<TelemetrySnapshot> getCurrent() {
        TelemetrySnapshot snapshot = telemetryService.getLatestSnapshot();
        if (snapshot == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(snapshot);
    }

    // ── GET /api/telemetry/joint/{id} ─────────────────────────────────────────

    @GetMapping("/joint/{id}")
    public ResponseEntity<JointTelemetry> getJointTelemetry(
            @PathVariable int id) {

        if (id < 1 || id > 6) {
            return ResponseEntity.badRequest().build();
        }

        JointTelemetry telemetry = telemetryService.getJointTelemetry(id);
        if (telemetry == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(telemetry);
    }
}