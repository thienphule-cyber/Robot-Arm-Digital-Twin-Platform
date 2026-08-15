package com.robotdigitaltwin.service;

import com.robotdigitaltwin.model.RobotState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;

class RobotServiceTest {

    private RobotService robotService;

    @BeforeEach
    void setUp() {
        robotService = new RobotService();
    }

    @Test
    void getStateReturnsValidState() {
        RobotState state = robotService.getState();
        assertNotNull(state);
        assertEquals(6, state.getJoints().size());
        assertEquals("IDLE", state.getStatus());
    }

    @Test
    void setJointAnglesUpdatesTargetJoint() {
        RobotState state = robotService.setJointAngles(Map.of(1, 45.0));
        assertEquals(45.0, state.getJoints().get(0).getAngleDeg(), 1e-9);
    }

    @Test
    void setJointAnglesLeavesOtherJointsUnchanged() {
        robotService.setJointAngles(Map.of(1, 45.0));
        RobotState state = robotService.getState();
        for (int i = 1; i < 6; i++) {
            assertEquals(0.0, state.getJoints().get(i).getAngleDeg(), 1e-9);
        }
    }

    @Test
    void setJointAnglesMultipleJoints() {
        RobotState state = robotService.setJointAngles(Map.of(1, 30.0, 2, -20.0, 3, 45.0));
        assertEquals(30.0,  state.getJoints().get(0).getAngleDeg(), 1e-9);
        assertEquals(-20.0, state.getJoints().get(1).getAngleDeg(), 1e-9);
        assertEquals(45.0,  state.getJoints().get(2).getAngleDeg(), 1e-9);
    }

    @Test
    void resetReturnsAllJointsToZero() {
        robotService.setJointAngles(Map.of(1, 90.0, 3, -60.0));
        RobotState state = robotService.reset();
        state.getJoints().forEach(j ->
                assertEquals(0.0, j.getAngleDeg(), 1e-9));
    }

    @Test
    void resetReturnsStatusIdle() {
        assertEquals("IDLE", robotService.reset().getStatus());
    }
}