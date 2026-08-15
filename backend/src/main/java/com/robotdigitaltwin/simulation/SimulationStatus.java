package com.robotdigitaltwin.simulation;

/**
 * Operational status of the simulation engine.
 *
 *   IDLE    — engine has not been started yet or has been reset
 *   RUNNING — engine is actively stepping joints toward target
 *   PAUSED  — engine is suspended mid-motion; can be resumed
 *   STOPPED — engine has been explicitly stopped; requires reset to restart
 */
public enum SimulationStatus {
    IDLE,
    RUNNING,
    PAUSED,
    STOPPED
}