package com.robotdigitaltwin.model;

/**
 * Denavit-Hartenberg parameters for a single joint.
 *
 * Convention: modified DH (Craig's convention)
 *
 * Fields:
 *   a     — link length      (mm)
 *   d     — link offset      (mm)
 *   alpha — link twist       (radians)
 *   theta — joint angle offset (radians), added to the live joint angle
 */
public class DHParameters {

    private double a;
    private double d;
    private double alpha;
    private double theta;

    public DHParameters() {}

    public DHParameters(double a, double d, double alpha, double theta) {
        this.a     = a;
        this.d     = d;
        this.alpha = alpha;
        this.theta = theta;
    }

    public double getA()     { return a; }
    public double getD()     { return d; }
    public double getAlpha() { return alpha; }
    public double getTheta() { return theta; }

    public void setA(double a)         { this.a = a; }
    public void setD(double d)         { this.d = d; }
    public void setAlpha(double alpha) { this.alpha = alpha; }
    public void setTheta(double theta) { this.theta = theta; }

    @Override
    public String toString() {
        return String.format("DH[a=%.3f, d=%.3f, alpha=%.4f, theta=%.4f]",
                a, d, alpha, theta);
    }
}