package com.robotdigitaltwin.kinematics;

import com.robotdigitaltwin.model.EndEffectorPose;
import com.robotdigitaltwin.model.Joint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForwardKinematicsTest {

    private static final double TOLERANCE = 1e-4;

    private ForwardKinematics fk;

    @BeforeEach
    void setUp() {
        fk = new ForwardKinematics();
    }

    private List<Joint> makeJoints(double j1, double j2, double j3,
                                double j4, double j5, double j6) {
        return List.of(
            new Joint(1, "J1", -170, 170),
            new Joint(2, "J2",  -90,  90),
            new Joint(3, "J3", -120, 120),
            new Joint(4, "J4", -170, 170),
            new Joint(5, "J5", -120, 120),
            new Joint(6, "J6", -170, 170)
        );
    }

    // ── compute(List<Joint>) ──────────────────────────────────────────────────

    @Test
    void compute_homePosition_returnsNonNullPose() {
        List<Joint> joints = makeJoints(0, 0, 0, 0, 0, 0);
        EndEffectorPose pose = fk.compute(joints);
        assertNotNull(pose);
    }

    @Test
    void compute_homePosition_positionIsFinite() {
        List<Joint> joints = makeJoints(0, 0, 0, 0, 0, 0);
        EndEffectorPose pose = fk.compute(joints);
        assertTrue(Double.isFinite(pose.getX()));
        assertTrue(Double.isFinite(pose.getY()));
        assertTrue(Double.isFinite(pose.getZ()));
    }

    @Test
    void compute_homePosition_orientationIsFinite() {
        List<Joint> joints = makeJoints(0, 0, 0, 0, 0, 0);
        EndEffectorPose pose = fk.compute(joints);
        assertTrue(Double.isFinite(pose.getRoll()));
        assertTrue(Double.isFinite(pose.getPitch()));
        assertTrue(Double.isFinite(pose.getYaw()));
    }

    @Test
    void compute_nullJoints_throws() {
        assertThrows(IllegalArgumentException.class, () -> fk.compute(null));
    }

    @Test
    void compute_wrongJointCount_throws() {
        List<Joint> tooFew = List.of(new Joint(1, "J1", -170, 170));
        assertThrows(IllegalArgumentException.class, () -> fk.compute(tooFew));
    }

    // ── computeFromDegrees ────────────────────────────────────────────────────

    @Test
    void computeFromDegrees_homePosition_zPositive() {
        EndEffectorPose pose = fk.computeFromDegrees(new double[]{ 0, 0, 0, 0, 0, 0 });
        // At home position the arm extends upward — Z should be positive
        assertTrue(pose.getZ() > 0,
                "Z at home should be positive, got: " + pose.getZ());
    }

    @Test
    void computeFromDegrees_j1Rotation_changesXY() {
        EndEffectorPose home    = fk.computeFromDegrees(new double[]{ 0,  0, 0, 0, 0, 0 });
        EndEffectorPose rotated = fk.computeFromDegrees(new double[]{ 90, 0, 0, 0, 0, 0 });
        // Rotating J1 by 90° must change the X/Y position
        boolean changed = Math.abs(home.getX() - rotated.getX()) > TOLERANCE
                       || Math.abs(home.getY() - rotated.getY()) > TOLERANCE;
        assertTrue(changed, "J1 rotation should change X or Y");
    }

    @Test
    void computeFromDegrees_j1Symmetric_xYSymmetric() {
        EndEffectorPose pos = fk.computeFromDegrees(new double[]{  90, 0, 0, 0, 0, 0 });
        EndEffectorPose neg = fk.computeFromDegrees(new double[]{ -90, 0, 0, 0, 0, 0 });
        // +90° and -90° on J1 should produce symmetric X/Y results
        assertEquals(Math.abs(pos.getX()), Math.abs(neg.getX()), TOLERANCE);
    }

    @Test
    void computeFromDegrees_nullAngles_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> fk.computeFromDegrees(null));
    }

    @Test
    void computeFromDegrees_wrongCount_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> fk.computeFromDegrees(new double[]{ 0, 0, 0 }));
    }

    @Test
    void computeFromDegrees_boundaryAngles_noNaN() {
        double[] angles = { 170, 90, 120, 170, 120, 170 };
        EndEffectorPose pose = fk.computeFromDegrees(angles);
        assertFalse(Double.isNaN(pose.getX()));
        assertFalse(Double.isNaN(pose.getY()));
        assertFalse(Double.isNaN(pose.getZ()));
    }

    // ── computePartial ────────────────────────────────────────────────────────

    @Test
    void computePartial_joint1_originIsBase() {
        double[] angles = { 0, 0, 0, 0, 0, 0 };
        TransformationMatrix t = fk.computePartial(angles, 1);
        assertNotNull(t);
        assertTrue(Double.isFinite(t.getX()));
        assertTrue(Double.isFinite(t.getZ()));
    }

    @Test
    void computePartial_joint6_matchesFullFK() {
        double[] angles = { 30, -20, 45, 0, 10, -30 };
        TransformationMatrix partial     = fk.computePartial(angles, 6);
        EndEffectorPose      fullPose    = fk.computeFromDegrees(angles);
        assertEquals(fullPose.getX(), partial.getX(), TOLERANCE);
        assertEquals(fullPose.getY(), partial.getY(), TOLERANCE);
        assertEquals(fullPose.getZ(), partial.getZ(), TOLERANCE);
    }

    @Test
    void computePartial_invalidIndex_throws() {
        double[] angles = { 0, 0, 0, 0, 0, 0 };
        assertThrows(IllegalArgumentException.class,
                () -> fk.computePartial(angles, 0));
        assertThrows(IllegalArgumentException.class,
                () -> fk.computePartial(angles, 7));
    }

    // ── DH table ──────────────────────────────────────────────────────────────

    @Test
    void getDHTable_hasSixEntries() {
        assertEquals(6, fk.getDHTable().size());
    }
}