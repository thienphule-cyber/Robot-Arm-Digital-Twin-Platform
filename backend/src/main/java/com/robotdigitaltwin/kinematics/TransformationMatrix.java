package com.robotdigitaltwin.kinematics;

/**
 * Immutable 4x4 homogeneous transformation matrix.
 *
 * Stored in row-major order: m[row][col].
 * Used by ForwardKinematics to chain DH transforms.
 */
public class TransformationMatrix {

    private final double[][] m;

    // ── Constructors ──────────────────────────────────────────────────────────

    /**
     * Creates a matrix from a 4x4 array (row-major).
     */
    public TransformationMatrix(double[][] m) {
        if (m.length != 4 || m[0].length != 4) {
            throw new IllegalArgumentException("Matrix must be 4x4.");
        }
        // Defensive copy
        this.m = new double[4][4];
        for (int i = 0; i < 4; i++) {
            System.arraycopy(m[i], 0, this.m[i], 0, 4);
        }
    }

    /**
     * Returns the 4x4 identity matrix.
     */
    public static TransformationMatrix identity() {
        double[][] id = {
            { 1, 0, 0, 0 },
            { 0, 1, 0, 0 },
            { 0, 0, 1, 0 },
            { 0, 0, 0, 1 }
        };
        return new TransformationMatrix(id);
    }

    /**
     * Builds a DH transformation matrix for one joint.
     *
     * Modified DH convention (Craig):
     *
     *   T = Rx(alpha) * Tx(a) * Rz(theta) * Tz(d)
     *
     * @param a     link length   (mm)
     * @param d     link offset   (mm)
     * @param alpha link twist    (radians)
     * @param theta joint angle   (radians, live angle + offset)
     */
    public static TransformationMatrix fromDH(double a, double d,
                                               double alpha, double theta) {
        double ct = Math.cos(theta);
        double st = Math.sin(theta);
        double ca = Math.cos(alpha);
        double sa = Math.sin(alpha);

        double[][] t = {
            {        ct,       -st,    0,      a },
            { st * ca,  ct * ca,  -sa,  -sa * d },
            { st * sa,  ct * sa,   ca,   ca * d },
            {       0,        0,    0,       1  }
        };
        return new TransformationMatrix(t);
    }

    // ── Operations ────────────────────────────────────────────────────────────

    /**
     * Returns this × other (matrix multiplication).
     */
    public TransformationMatrix multiply(TransformationMatrix other) {
        double[][] result = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                double sum = 0;
                for (int k = 0; k < 4; k++) {
                    sum += this.m[i][k] * other.m[k][j];
                }
                result[i][j] = sum;
            }
        }
        return new TransformationMatrix(result);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public double get(int row, int col) { return m[row][col]; }

    /** X translation component (column 3, row 0). */
    public double getX() { return m[0][3]; }

    /** Y translation component (column 3, row 1). */
    public double getY() { return m[1][3]; }

    /** Z translation component (column 3, row 2). */
    public double getZ() { return m[2][3]; }

    /**
     * Extracts Roll (rotation about X) from the rotation sub-matrix.
     * Uses ZYX Euler convention. Returns degrees.
     */
    public double getRollDeg() {
        return Math.toDegrees(Math.atan2(m[2][1], m[2][2]));
    }

    /**
     * Extracts Pitch (rotation about Y). Returns degrees.
     * Handles gimbal lock when cos(pitch) ≈ 0.
     */
    public double getPitchDeg() {
        double sinPitch = -m[2][0];
        sinPitch = KinematicsUtils.clamp(sinPitch, -1.0, 1.0);
        return Math.toDegrees(Math.asin(sinPitch));
    }

    /**
     * Extracts Yaw (rotation about Z). Returns degrees.
     */
    public double getYawDeg() {
        return Math.toDegrees(Math.atan2(m[1][0], m[0][0]));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (double[] row : m) {
            sb.append(String.format("[ %8.3f %8.3f %8.3f %8.3f ]\n",
                    row[0], row[1], row[2], row[3]));
        }
        return sb.toString();
    }
}