package com.robotdigitaltwin.model;

public class Joint {

    private int id;
    private String name;
    private double angleDeg;
    private double minLimitDeg;
    private double maxLimitDeg;

    public Joint() {}

    public Joint(int id, String name, double minLimitDeg, double maxLimitDeg) {
        this.id = id;
        this.name = name;
        this.angleDeg = 0.0;
        this.minLimitDeg = minLimitDeg;
        this.maxLimitDeg = maxLimitDeg;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getAngleDeg() { return angleDeg; }

    public void setAngleDeg(double angleDeg) {
        this.angleDeg = Math.max(minLimitDeg, Math.min(maxLimitDeg, angleDeg));
    }

    public double getMinLimitDeg() { return minLimitDeg; }
    public void setMinLimitDeg(double minLimitDeg) { this.minLimitDeg = minLimitDeg; }

    public double getMaxLimitDeg() { return maxLimitDeg; }
    public void setMaxLimitDeg(double maxLimitDeg) { this.maxLimitDeg = maxLimitDeg; }

    public boolean isWithinLimits() {
        return angleDeg >= minLimitDeg && angleDeg <= maxLimitDeg;
    }

    @Override
    public String toString() {
        return String.format("%s: %.2f° [%.1f, %.1f]", name, angleDeg, minLimitDeg, maxLimitDeg);
    }
}