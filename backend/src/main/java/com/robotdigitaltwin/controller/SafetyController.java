package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.Alarm;
import com.robotdigitaltwin.model.SafetyViolation;
import com.robotdigitaltwin.service.SafetyService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for Phase 6 safety operations.
 *
 * Endpoints:
 *   GET  /api/safety/status       — emergency stop flag + active violations
 *   GET  /api/safety/alarms       — active alarm list
 *   GET  /api/safety/alarms/history — full alarm history
 *   POST /api/safety/acknowledge  — acknowledge all active alarms
 */
@RestController
@RequestMapping("/api/safety")
public class SafetyController {

    private final SafetyService safetyService;

    public SafetyController(SafetyService safetyService) {
        this.safetyService = safetyService;
    }

    // ── GET /api/safety/status ────────────────────────────────────────────────

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        return ResponseEntity.ok(Map.of(
                "emergencyStop",   safetyService.isEmergencyStopActive(),
                "hasCritical",     safetyService.hasCriticalAlarm(),
                "hasActiveFaults", safetyService.hasActiveFaults(),
                "activeAlarmCount", safetyService.getActiveAlarms().size(),
                "violations",      safetyService.getLastViolations()
        ));
    }

    // ── GET /api/safety/alarms ────────────────────────────────────────────────

    @GetMapping("/alarms")
    public ResponseEntity<List<Alarm>> getActiveAlarms() {
        return ResponseEntity.ok(safetyService.getActiveAlarms());
    }

    // ── GET /api/safety/alarms/history ────────────────────────────────────────

    @GetMapping("/alarms/history")
    public ResponseEntity<List<Alarm>> getAlarmHistory() {
        return ResponseEntity.ok(safetyService.getAlarmHistory());
    }

    // ── POST /api/safety/acknowledge ──────────────────────────────────────────

    @PostMapping("/acknowledge")
    public ResponseEntity<Map<String, Object>> acknowledgeAlarms() {
        int count = safetyService.acknowledgeAlarms();
        safetyService.resetEmergencyStop();
        return ResponseEntity.ok(Map.of(
                "acknowledged", count,
                "emergencyStop", safetyService.isEmergencyStopActive()
        ));
    }
}