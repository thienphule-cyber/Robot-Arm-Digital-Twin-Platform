package com.robotdigitaltwin.controller;

import com.robotdigitaltwin.service.KinematicsService;
import com.robotdigitaltwin.service.RobotService;
import com.robotdigitaltwin.model.EndEffectorPose;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class KinematicsControllerTest {

    private KinematicsController controller;

    @BeforeEach
    void setUp() {
        KinematicsService kinematicsService =
                new KinematicsService(new RobotService());
        controller = new KinematicsController(kinematicsService);
    }

    // ── GET /api/kinematics/forward ───────────────────────────────────────────

    @Test
    void getForwardKinematics_returns200() {
        ResponseEntity<EndEffectorPose> response = controller.getForwardKinematics();
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void getForwardKinematics_bodyIsNotNull() {
        ResponseEntity<EndEffectorPose> response = controller.getForwardKinematics();
        assertNotNull(response.getBody());
    }

    @Test
    void getForwardKinematics_allFieldsFinite() {
        EndEffectorPose pose = controller.getForwardKinematics().getBody();
        assertNotNull(pose);
        assertTrue(Double.isFinite(pose.getX()));
        assertTrue(Double.isFinite(pose.getY()));
        assertTrue(Double.isFinite(pose.getZ()));
        assertTrue(Double.isFinite(pose.getRoll()));
        assertTrue(Double.isFinite(pose.getPitch()));
        assertTrue(Double.isFinite(pose.getYaw()));
    }

    // ── POST /api/kinematics/forward ──────────────────────────────────────────

    @Test
    void computeForwardKinematics_validAngles_returns200() {
        Map<String, double[]> body = Map.of("angles", new double[]{ 0, 0, 0, 0, 0, 0 });
        ResponseEntity<EndEffectorPose> response =
                controller.computeForwardKinematics(body);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test
    void computeForwardKinematics_validAngles_bodyNotNull() {
        Map<String, double[]> body = Map.of("angles", new double[]{ 30, -20, 45, 0, 10, -30 });
        EndEffectorPose pose = controller.computeForwardKinematics(body).getBody();
        assertNotNull(pose);
    }

    @Test
    void computeForwardKinematics_missingAnglesKey_returns400() {
        Map<String, double[]> body = Map.of("wrong_key", new double[]{ 0, 0, 0, 0, 0, 0 });
        ResponseEntity<EndEffectorPose> response =
                controller.computeForwardKinematics(body);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void computeForwardKinematics_wrongAngleCount_returns400() {
        Map<String, double[]> body = Map.of("angles", new double[]{ 0, 0, 0 });
        ResponseEntity<EndEffectorPose> response =
                controller.computeForwardKinematics(body);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void computeForwardKinematics_boundaryAngles_returns200() {
        Map<String, double[]> body =
                Map.of("angles", new double[]{ 170, 90, 120, 170, 120, 170 });
        ResponseEntity<EndEffectorPose> response =
                controller.computeForwardKinematics(body);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
}