package com.robotdigitaltwin.trajectory;

import com.robotdigitaltwin.model.Trajectory;
import com.robotdigitaltwin.model.TrajectoryPoint;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrajectoryValidatorTest {

    private TrajectoryValidator validator;
    private TrajectoryPlanner   planner;

    @BeforeEach
    void setUp() {
        validator = new TrajectoryValidator();
        planner   = new TrajectoryPlanner();
    }

    @Test
    void validate_normalTrajectory_isValid() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{30,-20,45,0,0,0},
                5000);
        assertTrue(validator.validate(t).isValid());
    }

    @Test
    void validate_nullTrajectory_isInvalid() {
        assertFalse(validator.validate(null).isValid());
    }

    @Test
    void validate_emptyPoints_isInvalid() {
        Trajectory t = new Trajectory(List.of(), 5000);
        assertFalse(validator.validate(t).isValid());
    }

    @Test
    void validate_angleOutsideJointLimit_isInvalid() {
        // J2 limit is ±90 — set to 100°
        TrajectoryPoint bad = new TrajectoryPoint(0,
                new double[]{0, 100, 0, 0, 0, 0},
                new double[]{0, 0, 0, 0, 0, 0},
                new double[]{0, 0, 0, 0, 0, 0});
        Trajectory t = new Trajectory(List.of(bad), 1000);
        TrajectoryValidator.ValidationResult result = validator.validate(t);
        assertFalse(result.isValid());
        assertTrue(result.getViolations().stream()
                .anyMatch(v -> v.contains("J2")));
    }

    @Test
    void validate_velocityExceedsLimit_isInvalid() {
        TrajectoryPoint bad = new TrajectoryPoint(0,
                new double[]{0, 0, 0, 0, 0, 0},
                new double[]{200, 0, 0, 0, 0, 0},  // 200 deg/s > 90 limit
                new double[]{0, 0, 0, 0, 0, 0});
        Trajectory t = new Trajectory(List.of(bad), 1000);
        assertFalse(validator.validate(t).isValid());
    }

    @Test
    void validate_accelerationExceedsLimit_isInvalid() {
        TrajectoryPoint bad = new TrajectoryPoint(0,
                new double[]{0, 0, 0, 0, 0, 0},
                new double[]{0, 0, 0, 0, 0, 0},
                new double[]{500, 0, 0, 0, 0, 0}); // 500 deg/s² > 180 limit
        Trajectory t = new Trajectory(List.of(bad), 1000);
        assertFalse(validator.validate(t).isValid());
    }

    @Test
    void validate_violationsListIsEmpty_whenValid() {
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{30,0,0,0,0,0},
                5000);
        assertTrue(validator.validate(t).getViolations().isEmpty());
    }

    @Test
    void validate_customLimits_appliedCorrectly() {
        TrajectoryValidator strict = new TrajectoryValidator(10.0, 20.0);
        Trajectory t = planner.plan(
                new double[]{0,0,0,0,0,0},
                new double[]{30,0,0,0,0,0},
                5000);
        // Default planner uses 90 deg/s — strict validator at 10 deg/s should flag violations
        assertFalse(strict.validate(t).isValid());
    }
}