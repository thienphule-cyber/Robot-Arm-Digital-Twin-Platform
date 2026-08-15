package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryRequest;
import com.robotdigitaltwin.motion.MotionState;
import com.robotdigitaltwin.service.TrajectoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for Phase 4 trajectory operations.
 *
 * Endpoints:
 *   POST /api/trajectory/plan     — plan trajectory, return TrajectoryPoints
 *   POST /api/trajectory/execute  — plan + execute immediately
 *   GET  /api/trajectory/state    — current motion state
 *   POST /api/trajectory/abort    — abort ongoing motion
 *
 * POST /api/trajectory/plan and /execute request body:
 * {
 *   "targetAngles":    [30.0, -20.0, 45.0, 0.0, 0.0, 0.0],
 *   "durationMs":      5000,
 *   "maxVelocity":     90.0,
 *   "maxAcceleration": 180.0
 * }
 */
@RestController
@RequestMapping("/api/trajectory")
public class TrajectoryController {

    private final TrajectoryService trajectoryService;

    public TrajectoryController(TrajectoryService trajectoryService) {
        this.trajectoryService = trajectoryService;
    }

    // ── POST /api/trajectory/plan ─────────────────────────────────────────────

    @PostMapping("/plan")
    public ResponseEntity<Trajectory> plan(@RequestBody TrajectoryRequest request) {
        try {
            Trajectory trajectory = trajectoryService.plan(request);
            return ResponseEntity.ok(trajectory);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ── POST /api/trajectory/execute ──────────────────────────────────────────

    @PostMapping("/execute")
    public ResponseEntity<Trajectory> execute(@RequestBody TrajectoryRequest request) {
        try {
            Trajectory trajectory = trajectoryService.execute(request);
            return ResponseEntity.ok(trajectory);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // ── GET /api/trajectory/state ─────────────────────────────────────────────

    @GetMapping("/state")
    public ResponseEntity<MotionState> getState() {
        return ResponseEntity.ok(trajectoryService.getMotionState());
    }

    // ── POST /api/trajectory/abort ────────────────────────────────────────────

    @PostMapping("/abort")
    public ResponseEntity<MotionState> abort() {
        trajectoryService.abort();
        return ResponseEntity.ok(trajectoryService.getMotionState());
    }
}