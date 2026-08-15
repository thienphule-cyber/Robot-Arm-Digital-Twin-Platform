package com.robotdigitaltwin.safety;

/**
 * Defines a cylindrical safety zone around the robot base.
 *
 * The allowed workspace is a cylinder:
 *   - Centre at (0, 0) in the XY plane
 *   - Radius: maxReachMm (outer boundary)
 *   - Height: minZMm to maxZMm
 *
 * The forbidden inner zone (collision zone) is:
 *   - Radius < minReachMm
 *
 * Default values represent a typical medium-sized industrial robot.
 */
public class SafetyZone {

    private double minReachMm;   // minimum distance from base (inner zone)
    private double maxReachMm;   // maximum reach (outer boundary)
    private double minZMm;       // minimum Z height
    private double maxZMm;       // maximum Z height

    public SafetyZone() {
        this.minReachMm = 100.0;
        this.maxReachMm = 900.0;
        this.minZMm     = -50.0;
        this.maxZMm     = 1200.0;
    }

    public SafetyZone(double minReachMm, double maxReachMm,
                    double minZMm, double maxZMm) {
        this.minReachMm = minReachMm;
        this.maxReachMm = maxReachMm;
        this.minZMm     = minZMm;
        this.maxZMm     = maxZMm;
    }

    /**
     * Returns true when (x, y, z) is within the allowed workspace cylinder.
     *
     * @param x position X in mm
     * @param y position Y in mm
     * @param z position Z in mm
     */
    public boolean isWithinWorkspace(double x, double y, double z) {
        double reach = Math.sqrt(x * x + y * y);
        return reach >= minReachMm
                && reach <= maxReachMm
                && z >= minZMm
                && z <= maxZMm;
    }

    /**
     * Returns true when (x, y) is inside the forbidden inner zone.
     *
     * @param x position X in mm
     * @param y position Y in mm
     */
    public boolean isInCollisionZone(double x, double y) {
        double reach = Math.sqrt(x * x + y * y);
        return reach < minReachMm;
    }

    public double getMinReachMm() { return minReachMm; }
    public double getMaxReachMm() { return maxReachMm; }
    public double getMinZMm()     { return minZMm; }
    public double getMaxZMm()     { return maxZMm; }

    public void setMinReachMm(double v) { this.minReachMm = v; }
    public void setMaxReachMm(double v) { this.maxReachMm = v; }
    public void setMinZMm(double v)     { this.minZMm = v; }
    public void setMaxZMm(double v)     { this.maxZMm = v; }
}