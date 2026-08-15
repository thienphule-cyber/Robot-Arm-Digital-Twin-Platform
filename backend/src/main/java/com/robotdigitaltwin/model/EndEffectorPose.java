package com.robotdigitaltwin.model;

/**
 * Position and orientation of the robot end-effector.
 *
 * Position  — X, Y, Z in millimetres, in the base frame.
 * Orientation — Roll, Pitch, Yaw in degrees (ZYX Euler convention).
 */
public class EndEffectorPose {

    private double x;
    private double y;
    private double z;
    private double roll;
    private double pitch;
    private double yaw;

    public EndEffectorPose() {}

    public EndEffectorPose(double x, double y, double z,
                        double roll, double pitch, double yaw) {
        this.x     = x;
        this.y     = y;
        this.z     = z;
        this.roll  = roll;
        this.pitch = pitch;
        this.yaw   = yaw;
    }

    public double getX()     { return x; }
    public double getY()     { return y; }
    public double getZ()     { return z; }
    public double getRoll()  { return roll; }
    public double getPitch() { return pitch; }
    public double getYaw()   { return yaw; }

    public void setX(double x)         { this.x = x; }
    public void setY(double y)         { this.y = y; }
    public void setZ(double z)         { this.z = z; }
    public void setRoll(double roll)   { this.roll = roll; }
    public void setPitch(double pitch) { this.pitch = pitch; }
    public void setYaw(double yaw)     { this.yaw = yaw; }

    @Override
    public String toString() {
        return String.format(
                "Pose[X=%.2f, Y=%.2f, Z=%.2f, R=%.2f, P=%.2f, Yaw=%.2f]",
                x, y, z, roll, pitch, yaw);
    }
}