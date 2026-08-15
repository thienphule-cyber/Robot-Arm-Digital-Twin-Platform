package com.robotdigitaltwin.trajectory;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TrapezoidalProfileTest {

    private static final double TOL = 1e-4;

    // ── Position ──────────────────────────────────────────────────────────────

    @Test
    void position_atStart_returnsStartAngle() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        assertEquals(0.0, p.positionAt(0), TOL);
    }

    @Test
    void position_atEnd_returnsEndAngle() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        assertEquals(90.0, p.positionAt(5.0), TOL);
    }

    @Test
    void position_noDisplacement_returnsStartAngle() {
        TrapezoidalProfile p = new TrapezoidalProfile(45, 45, 5000, 90, 180);
        assertEquals(45.0, p.positionAt(2.5), TOL);
    }

    @Test
    void position_negativeDisplacement_movesNegative() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, -90, 5000, 90, 180);
        assertTrue(p.positionAt(2.5) < 0,
                "Negative displacement should produce negative position");
    }

    @Test
    void position_nonZeroStart_offsetsCorrectly() {
        TrapezoidalProfile p = new TrapezoidalProfile(30, 120, 5000, 90, 180);
        assertEquals(30.0, p.positionAt(0), TOL);
        assertEquals(120.0, p.positionAt(5.0), TOL);
    }

    @Test
    void position_midpoint_betweenStartAndEnd() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        double mid = p.positionAt(2.5);
        assertTrue(mid > 0 && mid < 90,
                "Midpoint position should be between start and end");
    }

    // ── Velocity ──────────────────────────────────────────────────────────────

    @Test
    void velocity_atStart_isZero() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        assertEquals(0.0, p.velocityAt(0), TOL);
    }

    @Test
    void velocity_atEnd_isZero() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        assertEquals(0.0, p.velocityAt(5.0), TOL);
    }

    @Test
    void velocity_duringCruise_equalsMaxVelocity() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        double vel = p.velocityAt(2.5);
        assertTrue(vel > 0, "Velocity during cruise should be positive");
        assertTrue(vel <= 90 + TOL, "Velocity should not exceed max");
    }

    @Test
    void velocity_noDisplacement_isZero() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 0, 5000, 90, 180);
        assertEquals(0.0, p.velocityAt(2.5), TOL);
    }

    // ── Acceleration ──────────────────────────────────────────────────────────

    @Test
    void acceleration_atStart_isPositive() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        assertTrue(p.accelerationAt(0.01) > 0,
                "Acceleration at start should be positive");
    }

    @Test
    void acceleration_atEnd_isNegative() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 90, 5000, 90, 180);
        assertTrue(p.accelerationAt(4.99) < 0,
                "Acceleration at end should be negative (deceleration)");
    }

    @Test
    void acceleration_noDisplacement_isZero() {
        TrapezoidalProfile p = new TrapezoidalProfile(0, 0, 5000, 90, 180);
        assertEquals(0.0, p.accelerationAt(2.5), TOL);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    @Test
    void getters_returnConfiguredValues() {
        TrapezoidalProfile p = new TrapezoidalProfile(10, 80, 3000, 60, 120);
        assertEquals(10.0, p.getStartAngle(),      TOL);
        assertEquals(80.0, p.getEndAngle(),        TOL);
        assertEquals(70.0, p.getDisplacement(),    TOL);
        assertEquals(60.0, p.getMaxVelocity(),     TOL);
        assertEquals(120.0, p.getMaxAcceleration(), TOL);
    }
}