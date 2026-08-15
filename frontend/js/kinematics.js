/**
 * kinematics.js
 * Fetches Forward Kinematics from the backend and renders
 * the end-effector pose panel (X, Y, Z, Roll, Pitch, Yaw).
 *
 * Public API (called by controls.js after joint state changes):
 *   Kinematics.refresh()          — fetch FK from current backend state
 *   Kinematics.computeFromAngles(angles) — fetch FK for given angles array
 *   Kinematics.setLiveMode(bool)  — enable/disable auto-refresh on slider move
 */

const Kinematics = (() => {

    const API_BASE = 'http://localhost:8080/api';

    let liveMode = true;   // refresh FK on every slider change when true

    // ── DOM references (resolved lazily after DOMContentLoaded) ───────────────

    function el(id) { return document.getElementById(id); }

    // ── API calls ─────────────────────────────────────────────────────────────

    /**
     * GET /api/kinematics/forward
     * Returns the FK pose for the robot's current joint state.
     *
     * @returns {Promise<Object>} EndEffectorPose JSON
     */
    async function fetchCurrentFK() {
        const res = await fetch(`${API_BASE}/kinematics/forward`);
        if (!res.ok) throw new Error(`GET /kinematics/forward → ${res.status}`);
        return res.json();
    }

    /**
     * POST /api/kinematics/forward
     * Returns the FK pose for the provided joint angles.
     *
     * @param {number[]} angles  Array of 6 angles in degrees
     * @returns {Promise<Object>} EndEffectorPose JSON
     */
    async function fetchFKForAngles(angles) {
        const res = await fetch(`${API_BASE}/kinematics/forward`, {
            method:  'POST',
            headers: { 'Content-Type': 'application/json' },
            body:    JSON.stringify({ angles }),
        });
        if (!res.ok) throw new Error(`POST /kinematics/forward → ${res.status}`);
        return res.json();
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    /**
     * Formats a number to 2 decimal places with sign.
     *
     * @param {number} val
     * @returns {string}
     */
    function fmt(val) {
        return (val >= 0 ? '+' : '') + val.toFixed(2);
    }

    /**
     * Updates one axis row in the pose panel.
     *
     * @param {string} id    element id of the .ee-value span
     * @param {number} value
     */
    function updateValue(id, value) {
        const span = el(id);
        if (span) span.textContent = fmt(value);
    }

    /**
     * Renders the full EndEffectorPose into the panel.
     *
     * @param {Object} pose  EndEffectorPose JSON from backend
     */
    function renderPose(pose) {
        updateValue('ee-x',     pose.x);
        updateValue('ee-y',     pose.y);
        updateValue('ee-z',     pose.z);
        updateValue('ee-roll',  pose.roll);
        updateValue('ee-pitch', pose.pitch);
        updateValue('ee-yaw',   pose.yaw);

        // Brief highlight to signal data updated
        const groups = document.querySelectorAll('.ee-group');
        groups.forEach(g => {
            g.classList.add('updating');
            setTimeout(() => g.classList.remove('updating'), 200);
        });
    }

    // ── Public API ────────────────────────────────────────────────────────────

    /**
     * Fetches FK from the current backend robot state and renders it.
     */
    async function refresh() {
        try {
            const pose = await fetchCurrentFK();
            renderPose(pose);
        } catch (err) {
            console.error('FK refresh failed:', err);
        }
    }

    /**
     * Computes and renders FK for the given slider angles without
     * changing the backend state (live preview while dragging).
     *
     * @param {number[]} angles  Array of 6 angles in degrees
     */
    async function computeFromAngles(angles) {
        if (!liveMode) return;
        try {
            const pose = await fetchFKForAngles(angles);
            renderPose(pose);
        } catch (err) {
            console.error('FK compute failed:', err);
        }
    }

    /**
     * Enables or disables live FK updates while sliders are dragged.
     *
     * @param {boolean} enabled
     */
    function setLiveMode(enabled) {
        liveMode = enabled;
    }

    function isLiveMode() {
        return liveMode;
    }

    return { refresh, computeFromAngles, setLiveMode, isLiveMode };

})();