package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.fault.FaultType;
import com.robotdigitaltwin.model.FaultEvent;
import com.robotdigitaltwin.service.SafetyService;
import com.robotdigitaltwin.service.SimulationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for Phase 6 fault injection.
 *
 * Endpoints:
 *   POST /api/fault/inject  — inject a fault { "type": "OVERCURRENT", "jointId": 3 }
 *   POST /api/fault/clear   — clear all active faults and reset emergency stop
 *   GET  /api/fault/events  — fault event history
 *   GET  /api/fault/active  — currently active faults
 */
@RestController
@RequestMapping("/api/fault")
public class FaultController {

    private final SafetyService    safetyService;
    private final SimulationService simulationService;

    public FaultController(SafetyService safetyService,
                        SimulationService simulationService) {
        this.safetyService    = safetyService;
        this.simulationService = simulationService;
    }

    // ── POST /api/fault/inject ────────────────────────────────────────────────

    /**
     * Request body: { "type": "OVERCURRENT", "jointId": 3 }
     */
    @PostMapping("/inject")
    public ResponseEntity<FaultEvent> inject(
            @RequestBody Map<String, Object> body) {

        String typeStr = (String) body.get("type");
        Object jointIdObj = body.get("jointId");

        if (typeStr == null || jointIdObj == null) {
            return ResponseEntity.badRequest().build();
        }

        FaultType faultType;
        int jointId;

        try {
            faultType = FaultType.valueOf(typeStr.toUpperCase());
            jointId   = Integer.parseInt(jointIdObj.toString());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }

        if (jointId < 1 || jointId > 6) {
            return ResponseEntity.badRequest().build();
        }

        String jointName = "J" + jointId;
        FaultEvent event = safetyService.injectFault(faultType, jointId, jointName);
        return ResponseEntity.ok(event);
    }

    // ── POST /api/fault/clear ─────────────────────────────────────────────────

    @PostMapping("/clear")
    public ResponseEntity<Map<String, Object>> clear() {
        safetyService.clearFaults();
        return ResponseEntity.ok(Map.of(
                "cleared", true,
                "activeFaults", 0,
                "emergencyStop", false
        ));
    }

    // ── GET /api/fault/events ─────────────────────────────────────────────────

    @GetMapping("/events")
    public ResponseEntity<List<FaultEvent>> getFaultHistory() {
        return ResponseEntity.ok(safetyService.getFaultHistory());
    }

    // ── GET /api/fault/active ─────────────────────────────────────────────────

    @GetMapping("/active")
    public ResponseEntity<List<FaultEvent>> getActiveFaults() {
        return ResponseEntity.ok(safetyService.getActiveFaults());
    }
}