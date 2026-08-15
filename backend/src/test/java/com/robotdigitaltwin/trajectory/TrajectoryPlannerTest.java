package com.robotdigitaltwin.trajectory;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TrajectoryPlannerTest {

    private static final double TOL = 1e-4;

    private TrajectoryPlanner planner;

    @BeforeEach
    void setUp() { planner = new TrajectoryPlanner(); }

    // ── Basic planning ────────────────────────────────────────────────────────

    @Test
    void plan_returnsNonNullTrajectory() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        assertNotNull(t);
    }

    @Test
    void plan_trajectoryHasPoints() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        assertFalse(t.getPoints().isEmpty());
    }

    @Test
    void plan_firstPointTimestampIsZero() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        assertEquals(0, t.getPoints().get(0).getTimestampMs());
    }

    @Test
    void plan_lastPointTimestampEqualsDuration() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        TrajectoryPoint last = t.getPoints().get(t.getPoints().size() - 1);
        assertEquals(5000, last.getTimestampMs());
    }

    @Test
    void plan_firstPointAnglesMatchStart() {
        double[] start = {10, -20, 30, 0, 0, 0};
        Trajectory t   = planner.plan(start, new double[]{90,0,0,0,0,0}, 5000);
        assertArrayEquals(start, t.getPoints().get(0).getAngles(), TOL);
    }

    @Test
    void plan_lastPointAnglesMatchTarget() {
        double[] target = {90, -45, 60, 0, 0, 0};
        Trajectory t    = planner.plan(new double[]{0,0,0,0,0,0}, target, 5000);
        TrajectoryPoint last = t.getPoints().get(t.getPoints().size() - 1);
        assertArrayEquals(target, last.getAngles(), TOL);
    }

    @Test
    void plan_durationStoredCorrectly() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                8000);
        assertEquals(8000, t.getDurationMs());
    }

    @Test
    void plan_pointCountStoredCorrectly() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        assertEquals(t.getPoints().size(), t.getPointCount());
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test
    void plan_nullStartAngles_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                planner.plan(null, new double[]{0,0,0,0,0,0}, 5000));
    }

    @Test
    void plan_nullTargetAngles_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                planner.plan(new double[]{0,0,0,0,0,0}, null, 5000));
    }

    @Test
    void plan_zeroDuration_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                planner.plan(new double[]{0,0,0,0,0,0},
                        new double[]{0,0,0,0,0,0}, 0));
    }

    @Test
    void plan_wrongStartLength_throws() {
        assertThrows(IllegalArgumentException.class, () ->
                planner.plan(new double[]{0,0,0},
                        new double[]{0,0,0,0,0,0}, 5000));
    }

    // ── Sampling ──────────────────────────────────────────────────────────────

    @Test
    void plan_pointsAreMonotonicallyIncreasing() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{90,0,0,0,0,0},
                5000);
        long prev = -1;
        for (TrajectoryPoint p : t.getPoints()) {
            assertTrue(p.getTimestampMs() > prev);
            prev = p.getTimestampMs();
        }
    }

    @Test
    void plan_noMotion_stillHasPoints() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{0,0,0,0,0,0},
                2000);
        assertFalse(t.getPoints().isEmpty());
    }
}