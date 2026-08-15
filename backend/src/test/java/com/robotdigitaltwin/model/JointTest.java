package com.robotdigitaltwin.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JointTest {

    private Joint joint;

    @BeforeEach
    void setUp() {
        joint = new Joint(1, "J1", -170, 170);
    }

    @Test
    void defaultAngleIsZero() {
        assertEquals(0.0, joint.getAngleDeg(), 1e-9);
    }

    @Test
    void setAngleWithinLimits() {
        joint.setAngleDeg(90.0);
        assertEquals(90.0, joint.getAngleDeg(), 1e-9);
    }

    @Test
    void angleClampedToMax() {
        joint.setAngleDeg(200.0);
        assertEquals(170.0, joint.getAngleDeg(), 1e-9);
    }

    @Test
    void angleClampedToMin() {
        joint.setAngleDeg(-200.0);
        assertEquals(-170.0, joint.getAngleDeg(), 1e-9);
    }

    @Test
    void isWithinLimitsReturnsTrueForValidAngle() {
        joint.setAngleDeg(45.0);
        assertTrue(joint.isWithinLimits());
    }

    @Test
    void isWithinLimitsAtBoundary() {
        joint.setAngleDeg(170.0);
        assertTrue(joint.isWithinLimits());
    }
}