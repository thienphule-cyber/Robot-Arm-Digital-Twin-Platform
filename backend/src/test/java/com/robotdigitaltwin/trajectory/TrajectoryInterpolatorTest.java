package com.robotdigitaltwin.trajectory;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrajectoryInterpolatorTest {

    private static final double TOL = 1e-4;

    private TrajectoryInterpolator interpolator;
    private TrajectoryPlanner      planner;

    @BeforeEach
    void setUp() {
        interpolator = new TrajectoryInterpolator();
        planner      = new TrajectoryPlanner();
    }

    @Test
    void interpolate_atStart_returnsFirstPoint() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        TrajectoryPoint result = interpolator.interpolate(t, 0);
        assertArrayEquals(new double[]{0,0,0,0,0,0}, result.getAngles(), TOL);
    }

    @Test
    void interpolate_atEnd_returnsLastPoint() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        TrajectoryPoint result = interpolator.interpolate(t, 5000);
        assertEquals(90.0, result.getAngles()[0], TOL);
    }

    @Test
    void interpolate_beforeStart_returnsFirstPoint() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        TrajectoryPoint result = interpolator.interpolate(t, -100);
        assertEquals(0.0, result.getAngles()[0], TOL);
    }

    @Test
    void interpolate_afterEnd_returnsLastPoint() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        TrajectoryPoint result = interpolator.interpolate(t, 9999);
        assertEquals(90.0, result.getAngles()[0], TOL);
    }

    @Test
    void interpolate_midpoint_anglesBetweenStartAndEnd() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        TrajectoryPoint result = interpolator.interpolate(t, 2500);
        double angle = result.getAngles()[0];
        assertTrue(angle > 0 && angle < 90,
                "Interpolated J1 should be between 0 and 90, got: " + angle);
    }

    @Test
    void interpolate_nullTrajectory_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> interpolator.interpolate(null, 1000));
    }

    @Test
    void interpolate_emptyTrajectory_throws() {
        Trajectory empty = new Trajectory(List.of(), 5000);
        assertThrows(IllegalArgumentException.class,
                () -> interpolator.interpolate(empty, 1000));
    }
}