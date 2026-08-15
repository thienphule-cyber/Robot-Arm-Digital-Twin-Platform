/**
 * api.js
 * REST client for the Robot Digital Twin backend (Spring Boot :8080).
 */

const API_BASE = 'http://localhost:8080/api';

/**
 * GET /api/robot/state
 * @returns {Promise<Object>} RobotState
 */
async function getRobotState() {
    const res = await fetch(`${API_BASE}/robot/state`);
    if (!res.ok) throw new Error(`GET /robot/state → ${res.status}`);
    return res.json();
}

/**
 * POST /api/robot/joints
 * @param {Object} angles  e.g. { 1: 30.0, 2: -20.0 }
 * @returns {Promise<Object>} updated RobotState
 */
async function setJointAngles(angles) {
    const res = await fetch(`${API_BASE}/robot/joints`, {
        method:  'POST',
        headers: { 'Content-Type': 'application/json' },
        body:    JSON.stringify({ angles }),
    });
    if (!res.ok) throw new Error(`POST /robot/joints → ${res.status}`);
    return res.json();
}

/**
 * POST /api/robot/reset
 * @returns {Promise<Object>} RobotState after reset
 */
async function resetRobot() {
    const res = await fetch(`${API_BASE}/robot/reset`, { method: 'POST' });
    if (!res.ok) throw new Error(`POST /robot/reset → ${res.status}`);
    return res.json();
}