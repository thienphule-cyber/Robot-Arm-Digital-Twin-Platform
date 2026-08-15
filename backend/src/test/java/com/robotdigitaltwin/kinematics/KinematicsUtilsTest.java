package com.robotdigitaltwin.kinematics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class KinematicsUtilsTest {

    private static final double TOLERANCE = 1e-9;

    @Test
    void toRadians_zero() {
        assertEquals(0.0, KinematicsUtils.toRadians(0), TOLERANCE);
    }

    @Test
    void toRadians_90deg() {
        assertEquals(Math.PI / 2, KinematicsUtils.toRadians(90), TOLERANCE);
    }

    @Test
    void toRadians_180deg() {
        assertEquals(Math.PI, KinematicsUtils.toRadians(180), TOLERANCE);
    }

    @Test
    void toRadians_negative() {
        assertEquals(-Math.PI / 2, KinematicsUtils.toRadians(-90), TOLERANCE);
    }

    @Test
    void toDegrees_piOver2() {
        assertEquals(90.0, KinematicsUtils.toDegrees(Math.PI / 2), TOLERANCE);
    }

    @Test
    void toDegrees_pi() {
        assertEquals(180.0, KinematicsUtils.toDegrees(Math.PI), TOLERANCE);
    }

    @Test
    void clamp_withinRange() {
        assertEquals(50.0, KinematicsUtils.clamp(50.0, 0.0, 100.0), TOLERANCE);
    }

    @Test
    void clamp_belowMin() {
        assertEquals(0.0, KinematicsUtils.clamp(-10.0, 0.0, 100.0), TOLERANCE);
    }

    @Test
    void clamp_aboveMax() {
        assertEquals(100.0, KinematicsUtils.clamp(150.0, 0.0, 100.0), TOLERANCE);
    }

    @Test
    void normalizeAngleDeg_noChange() {
        assertEquals(90.0, KinematicsUtils.normalizeAngleDeg(90.0), TOLERANCE);
    }

    @Test
    void normalizeAngleDeg_over180() {
        assertEquals(-90.0, KinematicsUtils.normalizeAngleDeg(270.0), 1e-6);
    }

    @Test
    void normalizeAngleDeg_under180() {
        assertEquals(90.0, KinematicsUtils.normalizeAngleDeg(-270.0), 1e-6);
    }

    @Test
    void approxEqual_withinTolerance() {
        assertTrue(KinematicsUtils.approxEqual(1.0, 1.0001, 0.001));
    }

    @Test
    void approxEqual_outsideTolerance() {
        assertFalse(KinematicsUtils.approxEqual(1.0, 1.01, 0.001));
    }
}