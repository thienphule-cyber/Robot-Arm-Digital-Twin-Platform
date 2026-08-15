package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.EndEffectorPose;
import com.robotdigitaltwin.service.KinematicsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for Phase 2 kinematics operations.
 *
 * Endpoints:
 *   GET  /api/kinematics/forward
 *       Computes FK from the robot's current joint state.
 *
 *   POST /api/kinematics/forward
 *       Computes FK from a provided set of joint angles.
 *       Request body: { "angles": [0, 0, 0, 0, 0, 0] }
 */
@RestController
@RequestMapping("/api/kinematics")
public class KinematicsController {

    private final KinematicsService kinematicsService;

    public KinematicsController(KinematicsService kinematicsService) {
        this.kinematicsService = kinematicsService;
    }

    // ── GET /api/kinematics/forward ───────────────────────────────────────────

    @GetMapping("/forward")
    public ResponseEntity<EndEffectorPose> getForwardKinematics() {
        return ResponseEntity.ok(kinematicsService.computeFromCurrentState());
    }

    // ── POST /api/kinematics/forward ──────────────────────────────────────────

    /**
     * Accepts: { "angles": [30.0, -20.0, 45.0, 0.0, 0.0, 0.0] }
     */
    @PostMapping("/forward")
    public ResponseEntity<EndEffectorPose> computeForwardKinematics(
            @RequestBody Map<String, double[]> body) {

        double[] angles = body.get("angles");

        if (angles == null || angles.length != 6) {
            return ResponseEntity.badRequest().build();
        }

        return ResponseEntity.ok(kinematicsService.computeFromAngles(angles));
    }
}