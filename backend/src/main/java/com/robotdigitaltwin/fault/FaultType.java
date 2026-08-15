package com.robotdigitaltwin.fault;

/**
 * Types of faults that can be injected into the simulation.
 *
 *   OVERCURRENT          — forces motor current above CURRENT_LIMIT
 *   OVERTEMPERATURE      — forces motor temperature above TEMPERATURE_LIMIT
 *   ENCODER_FAILURE      — corrupts joint position readings with noise
 *   COLLISION            — forces end-effector into the collision zone
 *   COMMUNICATION_FAILURE — simulates loss of control signal (joints freeze)
 */
public enum FaultType {
    OVERCURRENT,
    OVERTEMPERATURE,
    ENCODER_FAILURE,
    COLLISION,
    COMMUNICATION_FAILURE
}