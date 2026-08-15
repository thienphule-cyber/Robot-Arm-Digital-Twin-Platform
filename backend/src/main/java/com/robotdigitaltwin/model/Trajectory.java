package com.robotdigitaltwin.model;

import java.util.List;

/**
 * A complete planned trajectory for the robot arm.
 *
 * Fields:
 *   points      — ordered list of TrajectoryPoints from t=0 to t=durationMs
 *   durationMs  — total motion duration in milliseconds
 *   pointCount  — number of trajectory points
 */
public class Trajectory {

    private List<TrajectoryPoint> points;
    private long                  durationMs;
    private int                   pointCount;

    public Trajectory() {}

    public Trajectory(List<TrajectoryPoint> points, long durationMs) {
        this.points     = points;
        this.durationMs = durationMs;
        this.pointCount = points != null ? points.size() : 0;
    }

    public List<TrajectoryPoint> getPoints()     { return points; }
    public long                  getDurationMs() { return durationMs; }
    public int                   getPointCount() { return pointCount; }

    public void setPoints(List<TrajectoryPoint> points) {
        this.points     = points;
        this.pointCount = points != null ? points.size() : 0;
    }
    public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
    public void setPointCount(int pointCount)  { this.pointCount = pointCount; }
}