package com.robotdigitaltwin.simulation;

import com.robotdigitaltwin.model.Joint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PhysicsModelTest {

    private static final double TOLERANCE = 1e-9;

    private PhysicsModel physics;

    @BeforeEach
    void setUp() {
        physics = new PhysicsModel();
    }

    // ── lerp ─────────────────────────────────────────────────────────────────

    @Test
    void lerp_atZeroReturnsStart() {
        assertEquals(10.0, physics.lerp(10.0, 90.0, 0.0), TOLERANCE);
    }

    @Test
    void lerp_atOneReturnsEnd() {
        assertEquals(90.0, physics.lerp(10.0, 90.0, 1.0), TOLERANCE);
    }

    @Test
    void lerp_atHalfReturnsMidpoint() {
        assertEquals(50.0, physics.lerp(10.0, 90.0, 0.5), TOLERANCE);
    }

    @Test
    void lerp_negativeRange() {
        assertEquals(-45.0, physics.lerp(0.0, -90.0, 0.5), TOLERANCE);
    }

    // ── interpolate ───────────────────────────────────────────────────────────

    @Test
    void interpolate_atZero_returnsStartAngles() {
        double[] start  = { 0, 0, 0, 0, 0, 0 };
        double[] target = { 90, 45, 30, 60, 20, 10 };
        double[] result = physics.interpolate(start, target, 0.0);
        assertArrayEquals(start, result, TOLERANCE);
    }

    @Test
    void interpolate_atOne_returnsTargetAngles() {
        double[] start  = { 0, 0, 0, 0, 0, 0 };
        double[] target = { 90, 45, 30, 60, 20, 10 };
        double[] result = physics.interpolate(start, target, 1.0);
        assertArrayEquals(target, result, TOLERANCE);
    }

    @Test
    void interpolate_atHalf_returnsMidpoint() {
        double[] start  = { 0, 0, 0, 0, 0, 0 };
        double[] target = { 80, 40, 20, 60, 20, 10 };
        double[] result = physics.interpolate(start, target, 0.5);
        assertEquals(40.0, result[0], TOLERANCE);
        assertEquals(20.0, result[1], TOLERANCE);
    }

    @Test
    void interpolate_tClampedAboveOne() {
        double[] start  = { 0, 0, 0, 0, 0, 0 };
        double[] target = { 90, 0, 0, 0, 0, 0 };
        double[] result = physics.interpolate(start, target, 2.0);
        assertEquals(90.0, result[0], TOLERANCE);
    }

    @Test
    void interpolate_tClampedBelowZero() {
        double[] start  = { 0, 0, 0, 0, 0, 0 };
        double[] target = { 90, 0, 0, 0, 0, 0 };
        double[] result = physics.interpolate(start, target, -1.0);
        assertEquals(0.0, result[0], TOLERANCE);
    }

    @Test
    void interpolate_mismatchedArrays_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                physics.interpolate(new double[6], new double[3], 0.5));
    }

    // ── applyToJoints ─────────────────────────────────────────────────────────

    @Test
    void applyToJoints_atHalf_updatesJointAngles() {
        List<Joint> joints = List.of(
                new Joint(1, "J1", -170, 170),
                new Joint(2, "J2",  -90,  90),
                new Joint(3, "J3", -120, 120),
                new Joint(4, "J4", -170, 170),
                new Joint(5, "J5", -120, 120),
                new Joint(6, "J6", -170, 170)
        );
        double[] start  = { 0, 0, 0, 0, 0, 0 };
        double[] target = { 60, 40, 0, 0, 0, 0 };
        physics.applyToJoints(joints, start, target, 0.5);
        assertEquals(30.0, joints.get(0).getAngleDeg(), TOLERANCE);
        assertEquals(20.0, joints.get(1).getAngleDeg(), TOLERANCE);
    }

    // ── hasReachedTarget ──────────────────────────────────────────────────────

    @Test
    void hasReachedTarget_withinTolerance_returnsTrue() {
        List<Joint> joints = List.of(
                new Joint(1, "J1", -170, 170),
                new Joint(2, "J2",  -90,  90),
                new Joint(3, "J3", -120, 120),
                new Joint(4, "J4", -170, 170),
                new Joint(5, "J5", -120, 120),
                new Joint(6, "J6", -170, 170)
        );
        double[] target = { 0, 0, 0, 0, 0, 0 };
        assertTrue(physics.hasReachedTarget(joints, target, 0.1));
    }

    @Test
    void hasReachedTarget_outsideTolerance_returnsFalse() {
        List<Joint> joints = List.of(
                new Joint(1, "J1", -170, 170),
                new Joint(2, "J2",  -90,  90),
                new Joint(3, "J3", -120, 120),
                new Joint(4, "J4", -170, 170),
                new Joint(5, "J5", -120, 120),
                new Joint(6, "J6", -170, 170)
        );
        joints.get(0).setAngleDeg(10.0);
        double[] target = { 0, 0, 0, 0, 0, 0 };
        assertFalse(physics.hasReachedTarget(joints, target, 0.1));
    }
}