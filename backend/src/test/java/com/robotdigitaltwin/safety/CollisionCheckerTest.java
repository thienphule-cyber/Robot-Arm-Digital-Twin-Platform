package com.robotdigitaltwin.safety;

import com.robotdigitaltwin.model.EndEffectorPose;
import com.robotdigitaltwin.model.SafetyViolation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CollisionCheckerTest {

    private CollisionChecker checker;

    @BeforeEach
    void setUp() {
        checker = new CollisionChecker();
    }

    @Test
    void check_validPose_noViolations() {
        EndEffectorPose pose = new EndEffectorPose(400, 0, 500, 0, 0, 0);
        assertTrue(checker.check(pose).isEmpty());
    }

    @Test
    void check_nullPose_returnsEmpty() {
        assertTrue(checker.check(null).isEmpty());
    }

    @Test
    void check_insideCollisionZone_collisionViolation() {
        EndEffectorPose pose = new EndEffectorPose(50, 0, 500, 0, 0, 0);
        List<SafetyViolation> violations = checker.check(pose);
        assertFalse(violations.isEmpty());
        assertEquals(ViolationType.COLLISION, violations.get(0).getViolationType());
    }

    @Test
    void check_outsideMaxReach_workspaceLimitViolation() {
        EndEffectorPose pose = new EndEffectorPose(1000, 0, 500, 0, 0, 0);
        List<SafetyViolation> violations = checker.check(pose);
        assertFalse(violations.isEmpty());
        assertEquals(ViolationType.WORKSPACE_LIMIT, violations.get(0).getViolationType());
    }

    @Test
    void check_aboveMaxZ_workspaceLimitViolation() {
        EndEffectorPose pose = new EndEffectorPose(400, 0, 1300, 0, 0, 0);
        List<SafetyViolation> violations = checker.check(pose);
        assertFalse(violations.isEmpty());
    }

    @Test
    void check_collisionViolation_hasCorrectJointId() {
        EndEffectorPose pose = new EndEffectorPose(50, 0, 500, 0, 0, 0);
        SafetyViolation v = checker.check(pose).get(0);
        assertEquals(0, v.getJointId());
        assertEquals("EE", v.getJointName());
    }

    @Test
    void check_customZone_detectsViolation() {
        SafetyZone tinyZone = new SafetyZone(200, 300, 0, 500);
        CollisionChecker custom = new CollisionChecker(tinyZone);
        EndEffectorPose pose = new EndEffectorPose(400, 0, 250, 0, 0, 0);
        assertFalse(custom.check(pose).isEmpty());
    }
}