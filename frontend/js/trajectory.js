/**
 * trajectory.js
 * Trajectory planning and execution UI for Phase 4.
 *
 * Responsibilities:
 *   - Build target angle sliders (J1–J6)
 *   - Send Plan request to backend and render trajectory preview table
 *   - Send Execute request and track motion progress via WebSocket
 *   - Send Abort request
 *   - Update 3D model, progress bar, motion status badge, and EE panel
 */

(async () => {

    const API_BASE = 'http://localhost:8080/api';

    // ── Joint config ──────────────────────────────────────────────────────────

    const JOINT_CONFIGS = [
        { id: 1, name: 'J1', min: -170, max: 170 },
        { id: 2, name: 'J2', min:  -90, max:  90 },
        { id: 3, name: 'J3', min: -120, max: 120 },
        { id: 4, name: 'J4', min: -170, max: 170 },
        { id: 5, name: 'J5', min: -120, max: 120 },
        { id: 6, name: 'J6', min: -170, max: 170 },
    ];

    // ── DOM refs ──────────────────────────────────────────────────────────────

    const btnPlan        = document.getElementById('btn-plan');
    const btnExecute     = document.getElementById('btn-execute');
    const btnAbort       = document.getElementById('btn-abort');
    const btnReset       = document.getElementById('btn-reset');
    const statusBadge    = document.getElementById('status-badge');
    const wsBadge        = document.getElementById('ws-badge');
    const motionStatus   = document.getElementById('motion-status-value');
    const motionProgress = document.getElementById('motion-progress-value');
    const progressBar    = document.getElementById('traj-progress-bar');
    const trajTbody      = document.getElementById('traj-tbody');
    const trajPointCount = document.getElementById('traj-point-count');

    // Target angle sliders keyed by joint id (1-based)
    const targetSliders  = {};

    // Last planned trajectory (used for preview highlight during execution)
    let plannedTrajectory = null;

    // ── Build target sliders ──────────────────────────────────────────────────

    function buildTargetSliders() {
        const container = document.getElementById('target-sliders');
        container.innerHTML = '';

        JOINT_CONFIGS.forEach(cfg => {
            const row = document.createElement('div');
            row.className = 'joint-row';

            const label = document.createElement('div');
            label.className = 'joint-label';

            const nameSpan = document.createElement('span');
            nameSpan.className   = 'joint-name';
            nameSpan.textContent = cfg.name;

            const valSpan = document.createElement('span');
            valSpan.className   = 'joint-value';
            valSpan.textContent = '0.0°';

            label.appendChild(nameSpan);
            label.appendChild(valSpan);

            const slider = document.createElement('input');
            slider.type  = 'range';
            slider.min   = cfg.min;
            slider.max   = cfg.max;
            slider.step  = 0.5;
            slider.value = 0;

            slider.addEventListener('input', () => {
                valSpan.textContent = `${parseFloat(slider.value).toFixed(1)}°`;
                // Disable Execute when sliders change — requires re-plan
                btnExecute.disabled = true;
                plannedTrajectory   = null;
            });

            const limits = document.createElement('div');
            limits.className = 'joint-limits';
            limits.innerHTML =
                `<span>${cfg.min}°</span><span>${cfg.max}°</span>`;

            row.appendChild(label);
            row.appendChild(slider);
            row.appendChild(limits);
            container.appendChild(row);

            targetSliders[cfg.id] = slider;
        });
    }

    // ── Read inputs ───────────────────────────────────────────────────────────

    function getTargetAngles() {
        return JOINT_CONFIGS.map(cfg => parseFloat(targetSliders[cfg.id].value));
    }

    function getConstraints() {
        return {
            targetAngles:    getTargetAngles(),
            durationMs:      parseInt(document.getElementById('input-duration').value, 10),
            maxVelocity:     parseFloat(document.getElementById('input-max-vel').value),
            maxAcceleration: parseFloat(document.getElementById('input-max-acc').value),
        };
    }

    // ── REST helpers ──────────────────────────────────────────────────────────

    async function apiPost(endpoint, body) {
        const res = await fetch(`${API_BASE}/trajectory${endpoint}`, {
            method:  'POST',
            headers: { 'Content-Type': 'application/json' },
            body:    JSON.stringify(body),
        });
        if (!res.ok) throw new Error(`POST ${endpoint} → ${res.status}`);
        return res.json();
    }

    async function fetchMotionState() {
        const res = await fetch(`${API_BASE}/trajectory/state`);
        if (!res.ok) throw new Error(`GET /trajectory/state → ${res.status}`);
        return res.json();
    }

    async function fetchFKForAngles(angles) {
        const res = await fetch(`${API_BASE}/kinematics/forward`, {
            method:  'POST',
            headers: { 'Content-Type': 'application/json' },
            body:    JSON.stringify({ angles }),
        });
        if (!res.ok) return null;
        return res.json();
    }

    // ── Trajectory preview table ──────────────────────────────────────────────

    /**
     * Renders the planned trajectory into the preview table.
     * Shows every Nth point to keep the table scannable.
     *
     * @param {Object} trajectory  Trajectory JSON from backend
     */
    function renderTrajectoryTable(trajectory) {
        trajTbody.innerHTML = '';
        const points = trajectory.points;

        if (!points || points.length === 0) {
            trajTbody.innerHTML =
                '<tr><td colspan="4" class="traj-empty">No points</td></tr>';
            return;
        }

        // Show at most 60 rows — subsample for long trajectories
        const step  = Math.max(1, Math.floor(points.length / 60));
        const shown = [];
        for (let i = 0; i < points.length; i += step) shown.push(points[i]);
        if (shown[shown.length - 1] !== points[points.length - 1]) {
            shown.push(points[points.length - 1]);
        }

        shown.forEach(pt => {
            const tr = document.createElement('tr');
            tr.dataset.timestamp = pt.timestampMs;

            const a = pt.angles;
            tr.innerHTML = `
                <td>${pt.timestampMs}</td>
                <td>${a[0].toFixed(1)}</td>
                <td>${a[1].toFixed(1)}</td>
                <td>${a[2].toFixed(1)}</td>
            `;
            trajTbody.appendChild(tr);
        });

        trajPointCount.textContent = `(${points.length} points)`;
        plannedTrajectory = trajectory;
    }

    /**
     * Highlights the table row closest to the current execution timestamp.
     *
     * @param {number} elapsedMs  current elapsed time from motion state
     */
    function highlightCurrentRow(elapsedMs) {
        document.querySelectorAll('#traj-tbody tr').forEach(tr => {
            tr.classList.remove('current-point');
        });

        let closest   = null;
        let closestDiff = Infinity;

        document.querySelectorAll('#traj-tbody tr[data-timestamp]').forEach(tr => {
            const diff = Math.abs(parseInt(tr.dataset.timestamp, 10) - elapsedMs);
            if (diff < closestDiff) {
                closestDiff = diff;
                closest     = tr;
            }
        });

        if (closest) {
            closest.classList.add('current-point');
            closest.scrollIntoView({ block: 'nearest', behavior: 'smooth' });
        }
    }

    // ── Motion state rendering ────────────────────────────────────────────────

    function renderMotionState(state) {
        const status  = state.status;
        const pct     = (state.progressPct ?? 0).toFixed(1);

        motionStatus.textContent = status;
        motionStatus.className   = 'motion-status-badge ' + status.toLowerCase();
        motionProgress.textContent = `${pct}%`;
        progressBar.style.width    = `${Math.min(100, parseFloat(pct))}%`;

        updateButtons(status);
    }

    function updateButtons(status) {
        const isExecuting = status === 'EXECUTING';
        const isPlanning  = status === 'PLANNING';
        const busy        = isExecuting || isPlanning;

        btnPlan.disabled    = busy;
        btnExecute.disabled = busy || plannedTrajectory === null;
        btnAbort.disabled   = !busy;
        btnReset.disabled   = busy;
    }

    // ── EE panel ─────────────────────────────────────────────────────────────

    async function updateEEPanel(angles) {
        const pose = await fetchFKForAngles(angles);
        if (!pose) return;
        const fmt = v => (v >= 0 ? '+' : '') + v.toFixed(2);
        document.getElementById('ee-x').textContent     = fmt(pose.x);
        document.getElementById('ee-y').textContent     = fmt(pose.y);
        document.getElementById('ee-z').textContent     = fmt(pose.z);
        document.getElementById('ee-roll').textContent  = fmt(pose.roll);
        document.getElementById('ee-pitch').textContent = fmt(pose.pitch);
        document.getElementById('ee-yaw').textContent   = fmt(pose.yaw);
    }

    // ── Status badge ──────────────────────────────────────────────────────────

    function setStatusBadge(status) {
        statusBadge.textContent = status;
        statusBadge.className   = 'badge ' + status.toLowerCase();
    }

    // ── WebSocket ─────────────────────────────────────────────────────────────

    /**
     * Handles incoming SimulationState or MotionState messages from the backend.
     * Updates 3D model, EE panel, progress bar, and table highlight.
     *
     * @param {Object} state  parsed JSON from WebSocket
     */
    async function onWsMessage(state) {
        // Update 3D model from joint angles
        if (state.joints) {
            const angles = state.joints.map(j => j.angleDeg);
            Robot3D.updateJoints(angles);
            await updateEEPanel(angles);
        }

        // Update motion progress if MotionState fields present
        if (state.status !== undefined) {
            renderMotionState({
                status:      state.status,
                progressPct: state.progress != null
                    ? state.progress * 100
                    : (state.progressPct ?? 0),
            });

            if (state.elapsedMs !== undefined) {
                highlightCurrentRow(state.elapsedMs);
            }
        }
    }

    // ── Button handlers ───────────────────────────────────────────────────────

    btnPlan.addEventListener('click', async () => {
        try {
            btnPlan.disabled    = true;
            btnPlan.textContent = '⏳ Planning…';
            const trajectory    = await apiPost('/plan', getConstraints());
            renderTrajectoryTable(trajectory);
            btnExecute.disabled = false;
        } catch (err) {
            console.error('Plan failed:', err);
            trajTbody.innerHTML =
                '<tr><td colspan="4" class="traj-empty">Plan failed — check constraints</td></tr>';
            trajPointCount.textContent = '';
            plannedTrajectory          = null;
        } finally {
            btnPlan.disabled    = false;
            btnPlan.textContent = '📋 Plan';
        }
    });

    btnExecute.addEventListener('click', async () => {
        try {
            await apiPost('/execute', getConstraints());
            // Motion state will arrive via WebSocket ticks
        } catch (err) {
            console.error('Execute failed:', err);
        }
    });

    btnAbort.addEventListener('click', async () => {
        try {
            const res  = await fetch(`${API_BASE}/trajectory/abort`,
                { method: 'POST' });
            const state = await res.json();
            renderMotionState(state);
        } catch (err) {
            console.error('Abort failed:', err);
        }
    });

    btnReset.addEventListener('click', async () => {
        try {
            // Use simulation reset to return robot to home
            await fetch(`${API_BASE}/simulation/reset`, { method: 'POST' });
            plannedTrajectory      = null;
            btnExecute.disabled    = true;
            trajTbody.innerHTML    =
                '<tr><td colspan="4" class="traj-empty">Click Plan to preview trajectory</td></tr>';
            trajPointCount.textContent = '';
            progressBar.style.width    = '0%';
            motionProgress.textContent = '0.0%';
            Robot3D.updateJoints([0, 0, 0, 0, 0, 0]);
            await updateEEPanel([0, 0, 0, 0, 0, 0]);

            // Reset target sliders to 0
            JOINT_CONFIGS.forEach(cfg => {
                targetSliders[cfg.id].value = 0;
                targetSliders[cfg.id]
                    .previousElementSibling
                    .querySelector('.joint-value')
                    .textContent = '0.0°';
            });

            renderMotionState({ status: 'IDLE', progressPct: 0 });
        } catch (err) {
            console.error('Reset failed:', err);
        }
    });

    // ── WebSocket connection ──────────────────────────────────────────────────

    RobotWS.connect(
        onWsMessage,
        () => {
            wsBadge.textContent = 'WS';
            wsBadge.className   = 'badge connected';
        },
        () => {
            wsBadge.textContent = 'WS';
            wsBadge.className   = 'badge disconnected';
        }
    );

    // ── Init ──────────────────────────────────────────────────────────────────

    buildTargetSliders();

    try {
        const state = await fetchMotionState();
        renderMotionState(state);
        setStatusBadge('IDLE');
        await updateEEPanel([0, 0, 0, 0, 0, 0]);
    } catch (err) {
        console.error('Cannot reach backend:', err);
        setStatusBadge('OFFLINE');
    }

})();