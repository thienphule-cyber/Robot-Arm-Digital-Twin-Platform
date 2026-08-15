package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.SimulationCommand;
import com.robotdigitaltwin.simulation.SimulationState;
import com.robotdigitaltwin.simulation.SimulationStatus;
import com.robotdigitaltwin.service.SimulationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Phase 3 simulation operations.
 *
 * Endpoints:
 *   GET  /api/simulation/state   — current simulation state snapshot
 *   POST /api/simulation/start   — start simulation motion
 *   POST /api/simulation/pause   — pause running simulation
 *   POST /api/simulation/resume  — resume paused simulation
 *   POST /api/simulation/stop    — stop simulation
 *   POST /api/simulation/reset   — reset to home position
 *
 * POST /api/simulation/start request body:
 * {
 *   "targetAngles": [30.0, -20.0, 45.0, 0.0, 0.0, 0.0],
 *   "durationMs": 5000
 * }
 */
@RestController
@RequestMapping("/api/simulation")
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    // ── GET /api/simulation/state ─────────────────────────────────────────────

    @GetMapping("/state")
    public ResponseEntity<SimulationState> getState() {
        return ResponseEntity.ok(simulationService.getState());
    }

    // ── POST /api/simulation/start ────────────────────────────────────────────

    @PostMapping("/start")
    public ResponseEntity<SimulationState> start(
            @RequestBody SimulationCommand command) {

        if (command.getTargetAngles() == null
                || command.getTargetAngles().length != 6) {
            return ResponseEntity.badRequest().build();
        }
        if (command.getDurationMs() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        try {
            simulationService.start(command.getTargetAngles(), command.getDurationMs());
            return ResponseEntity.ok(simulationService.getState());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ── POST /api/simulation/pause ────────────────────────────────────────────

    @PostMapping("/pause")
    public ResponseEntity<SimulationState> pause() {
        try {
            simulationService.pause();
            return ResponseEntity.ok(simulationService.getState());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ── POST /api/simulation/resume ───────────────────────────────────────────

    @PostMapping("/resume")
    public ResponseEntity<SimulationState> resume() {
        try {
            simulationService.resume();
            return ResponseEntity.ok(simulationService.getState());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ── POST /api/simulation/stop ─────────────────────────────────────────────

    @PostMapping("/stop")
    public ResponseEntity<SimulationState> stop() {
        simulationService.stop();
        return ResponseEntity.ok(simulationService.getState());
    }

    // ── POST /api/simulation/reset ────────────────────────────────────────────

    @PostMapping("/reset")
    public ResponseEntity<SimulationState> reset() {
        simulationService.reset();
        return ResponseEntity.ok(simulationService.getState());
    }
}