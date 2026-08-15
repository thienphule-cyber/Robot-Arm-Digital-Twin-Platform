package com.robotdigitaltwin.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RobotTest {

    private Robot robot;

    @BeforeEach
    void setUp() {
        robot = new Robot();
    }

    @Test
    void robotHasSixJoints() {
        assertEquals(6, robot.getJoints().size());
    }

    @Test
    void allJointsStartAtZero() {
        robot.getJoints().forEach(j ->
                assertEquals(0.0, j.getAngleDeg(), 1e-9));
    }

    @Test
    void initialStatusIsIdle() {
        assertEquals("IDLE", robot.getStatus());
    }

    @Test
    void resetToHomeRestoresAngles() {
        robot.getJoint(1).setAngleDeg(90.0);
        robot.getJoint(3).setAngleDeg(-45.0);
        robot.resetToHome();
        robot.getJoints().forEach(j ->
                assertEquals(0.0, j.getAngleDeg(), 1e-9));
    }

    @Test
    void resetToHomeSetsStatusIdle() {
        robot.setStatus("FAULT");
        robot.resetToHome();
        assertEquals("IDLE", robot.getStatus());
    }

    @Test
    void getJointThrowsForInvalidId() {
        assertThrows(IllegalArgumentException.class, () -> robot.getJoint(99));
    }

    @Test
    void toStateReflectsCurrentAngles() {
        robot.getJoint(2).setAngleDeg(30.0);
        RobotState state = robot.toState();
        assertEquals(30.0, state.getJoints().get(1).getAngleDeg(), 1e-9);
    }
}