package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.model.RobotState;
import com.robotdigitaltwin.service.RobotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/robot")
public class RobotController {

    private final RobotService robotService;

    public RobotController(RobotService robotService) {
        this.robotService = robotService;
    }

    @GetMapping("/state")
    public ResponseEntity<RobotState> getState() {
        return ResponseEntity.ok(robotService.getState());
    }

    @PostMapping("/joints")
    public ResponseEntity<RobotState> setJoints(
            @RequestBody Map<String, Map<Integer, Double>> body) {
        Map<Integer, Double> angles = body.get("angles");
        if (angles == null || angles.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(robotService.setJointAngles(angles));
    }

    @PostMapping("/reset")
    public ResponseEntity<RobotState> reset() {
        return ResponseEntity.ok(robotService.reset());
    }
}