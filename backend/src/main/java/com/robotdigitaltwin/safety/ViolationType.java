package com.robotdigitaltwin.safety;

/**
 * Categories of safety violations detected by SafetyEngine.
 *
 *   JOINT_LIMIT        — joint angle outside [min, max]
 *   VELOCITY_LIMIT     — joint velocity exceeds maximum
 *   ACCELERATION_LIMIT — joint acceleration exceeds maximum
 *   TEMPERATURE_LIMIT  — motor temperature exceeds threshold
 *   CURRENT_LIMIT      — motor current exceeds threshold
 *   WORKSPACE_LIMIT    — end-effector outside allowed workspace
 *   COLLISION          — end-effector inside forbidden zone
 */
public enum ViolationType {
    JOINT_LIMIT,
    VELOCITY_LIMIT,
    ACCELERATION_LIMIT,
    TEMPERATURE_LIMIT,
    CURRENT_LIMIT,
    WORKSPACE_LIMIT,
    COLLISION
}