package com.robotdigitaltwin.motion;

/**
 * Operational status of the motion controller.
 *
 *   IDLE       — no motion planned or executing
 *   PLANNING   — trajectory is being computed
 *   EXECUTING  — trajectory is being executed tick by tick
 *   COMPLETED  — trajectory finished successfully
 *   ABORTED    — motion was aborted before completion
 */
public enum MotionStatus {
    IDLE,
    PLANNING,
    EXECUTING,
    COMPLETED,
    ABORTED
}