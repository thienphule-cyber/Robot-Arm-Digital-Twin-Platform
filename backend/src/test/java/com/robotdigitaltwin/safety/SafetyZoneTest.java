package com.robotdigitaltwin.safety;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SafetyZoneTest {

    private SafetyZone zone;

    @BeforeEach
    void setUp() {
        zone = new SafetyZone(100, 900, -50, 1200);
    }

    @Test
    void isWithinWorkspace_centreOfZone_returnsTrue() {
        assertTrue(zone.isWithinWorkspace(400, 0, 500));
    }

    @Test
    void isWithinWorkspace_outsideMaxReach_returnsFalse() {
        assertFalse(zone.isWithinWorkspace(1000, 0, 500));
    }

    @Test
    void isWithinWorkspace_insideMinReach_returnsFalse() {
        assertFalse(zone.isWithinWorkspace(50, 0, 500));
    }

    @Test
    void isWithinWorkspace_belowMinZ_returnsFalse() {
        assertFalse(zone.isWithinWorkspace(400, 0, -100));
    }

    @Test
    void isWithinWorkspace_aboveMaxZ_returnsFalse() {
        assertFalse(zone.isWithinWorkspace(400, 0, 1300));
    }

    @Test
    void isWithinWorkspace_atMinReachBoundary_returnsTrue() {
        assertTrue(zone.isWithinWorkspace(100, 0, 500));
    }

    @Test
    void isWithinWorkspace_atMaxReachBoundary_returnsTrue() {
        assertTrue(zone.isWithinWorkspace(900, 0, 500));
    }

    @Test
    void isInCollisionZone_insideMinReach_returnsTrue() {
        assertTrue(zone.isInCollisionZone(50, 0));
    }

    @Test
    void isInCollisionZone_atMinReach_returnsFalse() {
        assertFalse(zone.isInCollisionZone(100, 0));
    }

    @Test
    void isInCollisionZone_outsideMinReach_returnsFalse() {
        assertFalse(zone.isInCollisionZone(400, 0));
    }

    @Test
    void defaultZone_hasExpectedLimits() {
        SafetyZone def = new SafetyZone();
        assertEquals(100.0,  def.getMinReachMm(), 1e-9);
        assertEquals(900.0,  def.getMaxReachMm(), 1e-9);
        assertEquals(-50.0,  def.getMinZMm(),     1e-9);
        assertEquals(1200.0, def.getMaxZMm(),     1e-9);
    }
}