package com.robotdigitaltwin.kinematics;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransformationMatrixTest {

    private static final double TOLERANCE = 1e-6;

    // ── Identity ──────────────────────────────────────────────────────────────

    @Test
    void identity_diagonalIsOne() {
        TransformationMatrix id = TransformationMatrix.identity();
        for (int i = 0; i < 4; i++) {
            assertEquals(1.0, id.get(i, i), TOLERANCE);
        }
    }

    @Test
    void identity_offDiagonalIsZero() {
        TransformationMatrix id = TransformationMatrix.identity();
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                if (i != j) assertEquals(0.0, id.get(i, j), TOLERANCE);
            }
        }
    }

    @Test
    void identity_multiplyByIdentityReturnsIdentity() {
        TransformationMatrix id     = TransformationMatrix.identity();
        TransformationMatrix result = id.multiply(id);
        for (int i = 0; i < 4; i++) {
            assertEquals(1.0, result.get(i, i), TOLERANCE);
        }
    }

    // ── fromDH ────────────────────────────────────────────────────────────────

    @Test
    void fromDH_zeroParameters_returnsIdentity() {
        TransformationMatrix t = TransformationMatrix.fromDH(0, 0, 0, 0);
        assertEquals(1.0, t.get(0, 0), TOLERANCE);
        assertEquals(0.0, t.get(0, 1), TOLERANCE);
        assertEquals(0.0, t.getX(),    TOLERANCE);
        assertEquals(0.0, t.getY(),    TOLERANCE);
        assertEquals(0.0, t.getZ(),    TOLERANCE);
    }

    @Test
    void fromDH_pureTranslation_dAxis() {
        // a=0, d=100, alpha=0, theta=0 → translation of 100 along Z
        TransformationMatrix t = TransformationMatrix.fromDH(0, 100, 0, 0);
        assertEquals(0.0,   t.getX(), TOLERANCE);
        assertEquals(0.0,   t.getY(), TOLERANCE);
        assertEquals(100.0, t.getZ(), TOLERANCE);
    }

    @Test
    void fromDH_pureTranslation_aAxis() {
        // a=200, d=0, alpha=0, theta=0 → translation of 200 along X
        TransformationMatrix t = TransformationMatrix.fromDH(200, 0, 0, 0);
        assertEquals(200.0, t.getX(), TOLERANCE);
        assertEquals(0.0,   t.getY(), TOLERANCE);
        assertEquals(0.0,   t.getZ(), TOLERANCE);
    }

    @Test
    void fromDH_theta90_rotatesCorrectly() {
        TransformationMatrix t = TransformationMatrix.fromDH(0, 0, 0, Math.PI / 2);
        assertEquals( 0.0, t.get(0, 0), TOLERANCE);  // cos(90) = 0
        assertEquals(-1.0, t.get(0, 1), TOLERANCE);  // -sin(90) = -1
        assertEquals( 1.0, t.get(1, 0), TOLERANCE);  // sin(90) = 1
    }

    // ── Multiply ──────────────────────────────────────────────────────────────

    @Test
    void multiply_twoTranslations_addsUp() {
        // Two pure Z translations of 100 mm each → total 200 mm
        TransformationMatrix t1 = TransformationMatrix.fromDH(0, 100, 0, 0);
        TransformationMatrix t2 = TransformationMatrix.fromDH(0, 100, 0, 0);
        TransformationMatrix result = t1.multiply(t2);
        assertEquals(200.0, result.getZ(), TOLERANCE);
    }

    @Test
    void multiply_invalidSize_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                new TransformationMatrix(new double[3][3]));
    }

    // ── RPY extraction ────────────────────────────────────────────────────────

    @Test
    void identity_rollPitchYawAreZero() {
        TransformationMatrix id = TransformationMatrix.identity();
        assertEquals(0.0, id.getRollDeg(),  TOLERANCE);
        assertEquals(0.0, id.getPitchDeg(), TOLERANCE);
        assertEquals(0.0, id.getYawDeg(),   TOLERANCE);
    }

    @Test
    void fromDH_theta90_yawIs90() {
        TransformationMatrix t = TransformationMatrix.fromDH(0, 0, 0, Math.PI / 2);
        assertEquals(90.0, t.getYawDeg(), TOLERANCE);
    }
}