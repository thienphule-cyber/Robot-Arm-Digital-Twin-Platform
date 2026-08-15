package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.EndEffectorPose;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class KinematicsServiceTest {

    private KinematicsService kinematicsService;

    @BeforeEach
    void setUp() {
        kinematicsService = new KinematicsService(new RobotService());
    }

    @Test
    void computeFromCurrentState_returnsNonNullPose() {
        EndEffectorPose pose = kinematicsService.computeFromCurrentState();
        assertNotNull(pose);
    }

    @Test
    void computeFromCurrentState_homePosition_allFinite() {
        EndEffectorPose pose = kinematicsService.computeFromCurrentState();
        assertTrue(Double.isFinite(pose.getX()));
        assertTrue(Double.isFinite(pose.getY()));
        assertTrue(Double.isFinite(pose.getZ()));
        assertTrue(Double.isFinite(pose.getRoll()));
        assertTrue(Double.isFinite(pose.getPitch()));
        assertTrue(Double.isFinite(pose.getYaw()));
    }

    @Test
    void computeFromAngles_homePosition_returnsNonNullPose() {
        EndEffectorPose pose = kinematicsService.computeFromAngles(
                new double[]{ 0, 0, 0, 0, 0, 0 }
        );
        assertNotNull(pose);
    }

    @Test
    void computeFromAngles_matchesCurrentStateAtHome() {
        EndEffectorPose fromState  = kinematicsService.computeFromCurrentState();
        EndEffectorPose fromAngles = kinematicsService.computeFromAngles(
                new double[]{ 0, 0, 0, 0, 0, 0 }
        );
        assertEquals(fromState.getX(), fromAngles.getX(), 1e-6);
        assertEquals(fromState.getY(), fromAngles.getY(), 1e-6);
        assertEquals(fromState.getZ(), fromAngles.getZ(), 1e-6);
    }

    @Test
    void computeFromAngles_differentAngles_differentPose() {
        EndEffectorPose home    = kinematicsService.computeFromAngles(
                new double[]{ 0, 0, 0, 0, 0, 0 });
        EndEffectorPose rotated = kinematicsService.computeFromAngles(
                new double[]{ 90, 0, 0, 0, 0, 0 });
        assertNotEquals(home.getX(), rotated.getX(), 1e-3);
    }

    @Test
    void computeFromAngles_boundaryAngles_noException() {
        assertDoesNotThrow(() -> kinematicsService.computeFromAngles(
                new double[]{ 170, 90, 120, 170, 120, 170 }
        ));
    }
}