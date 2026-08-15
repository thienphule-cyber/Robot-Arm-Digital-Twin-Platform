/**
 * simulation.js
 * Simulation control panel for Phase 3.
 *
 * Responsibilities:
 *   - Build target angle sliders (J1–J6)
 *   - Connect to backend WebSocket and receive SimulationState ticks
 *   - Update 3D model, joint table, time display, and progress bar
 *   - Send start / pause / resume / stop / reset commands via REST
 *   - Update end-effector panel via Kinematics module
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

    const btnStart    = document.getElementById('btn-start');
    const btnPause    = document.getElementById('btn-pause');
    const btnStop     = document.getElementById('btn-stop');
    const btnReset    = document.getElementById('btn-reset');
    const simTime     = document.getElementById('sim-time');
    const progressBar = document.getElementById('sim-progress-bar');
    const statusBadge = document.getElementById('status-badge');
    const wsBadge     = document.getElementById('ws-badge');
    const jointTbody  = document.getElementById('joint-tbody');
    const durationInput = document.getElementById('sim-duration');

    // Target angle sliders keyed by joint id
    const targetSliders = {};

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

            const slider   = document.createElement('input');
            slider.type    = 'range';
            slider.min     = cfg.min;
            slider.max     = cfg.max;
            slider.step    = 0.5;
            slider.value   = 0;

            slider.addEventListener('input', () => {
                valSpan.textContent = `${parseFloat(slider.value).toFixed(1)}°`;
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

    // ── Build joint state table ───────────────────────────────────────────────

    function buildJointTable() {
        jointTbody.innerHTML = '';
        JOINT_CONFIGS.forEach(cfg => {
            const tr = document.createElement('tr');
            tr.id = `jrow-${cfg.id}`;
            tr.innerHTML = `
                <td>${cfg.name}</td>
                <td id="jval-${cfg.id}">0.0°</td>
            `;
            jointTbody.appendChild(tr);
        });
    }

    // ── State rendering ───────────────────────────────────────────────────────

    /**
     * Applies a SimulationState tick to all UI elements.
     *
     * @param {Object} state  SimulationState JSON from backend
     */
    function applyState(state) {
        updateBadge(state.status);
        updateTime(state.elapsedMs);
        updateProgress(state.progress);
        updateJointTable(state.joints);
        updateButtons(state.status);

        if (state.joints) {
            const angles = state.joints.map(j => j.angleDeg);
            Robot3D.updateJoints(angles);
            updateEEPanel(angles);
        }
    }

    function updateBadge(status) {
        statusBadge.textContent = status;
        statusBadge.className   = 'badge ' + status.toLowerCase();
    }

    function updateTime(elapsedMs) {
        const totalSec = Math.floor(elapsedMs / 1000);
        const ms       = elapsedMs % 1000;
        const min      = Math.floor(totalSec / 60);
        const sec      = totalSec % 60;
        simTime.textContent =
            `${String(min).padStart(2,'0')}:${String(sec).padStart(2,'0')}.${String(ms).padStart(3,'0')}`;
    }

    function updateProgress(progress) {
        const pct = Math.min(100, Math.max(0, (progress ?? 0) * 100));
        progressBar.style.width = `${pct.toFixed(1)}%`;
    }

    function updateJointTable(joints) {
        if (!joints) return;
        joints.forEach(joint => {
            const cell = document.getElementById(`jval-${joint.id}`);
            const row  = document.getElementById(`jrow-${joint.id}`);
            if (cell) {
                cell.textContent = `${joint.angleDeg.toFixed(2)}°`;
                if (row) {
                    row.classList.add('updated');
                    setTimeout(() => row.classList.remove('updated'), 300);
                }
            }
        });
    }

    function updateButtons(status) {
        const isRunning = status === 'RUNNING';
        const isPaused  = status === 'PAUSED';
        const isIdle    = status === 'IDLE';
        const isStopped = status === 'STOPPED';

        btnStart.disabled = isRunning || isPaused;
        btnPause.disabled = !isRunning;
        btnStop.disabled  = isIdle || isStopped;
        btnReset.disabled = isRunning;

        // Toggle pause label between Pause and Resume
        if (isPaused) {
            btnPause.textContent = '▶ Resume';
            btnPause.disabled    = false;
        } else {
            btnPause.textContent = '⏸ Pause';
        }
    }

    // ── FK update ─────────────────────────────────────────────────────────────

    async function updateEEPanel(angles) {
        try {
            const res = await fetch(`${API_BASE}/kinematics/forward`, {
                method:  'POST',
                headers: { 'Content-Type': 'application/json' },
                body:    JSON.stringify({ angles }),
            });
            if (!res.ok) return;
            const pose = await res.json();

            const fmt = v => (v >= 0 ? '+' : '') + v.toFixed(2);
            document.getElementById('ee-x').textContent     = fmt(pose.x);
            document.getElementById('ee-y').textContent     = fmt(pose.y);
            document.getElementById('ee-z').textContent     = fmt(pose.z);
            document.getElementById('ee-roll').textContent  = fmt(pose.roll);
            document.getElementById('ee-pitch').textContent = fmt(pose.pitch);
            document.getElementById('ee-yaw').textContent   = fmt(pose.yaw);
        } catch (_) {}
    }

    // ── REST commands ─────────────────────────────────────────────────────────

    async function apiPost(endpoint, body = null) {
        const opts = { method: 'POST' };
        if (body) {
            opts.headers = { 'Content-Type': 'application/json' };
            opts.body    = JSON.stringify(body);
        }
        const res = await fetch(`${API_BASE}/simulation${endpoint}`, opts);
        if (!res.ok) throw new Error(`POST ${endpoint} → ${res.status}`);
        return res.json();
    }

    function getTargetAngles() {
        return JOINT_CONFIGS.map(cfg => parseFloat(targetSliders[cfg.id].value));
    }

    // ── Button handlers ───────────────────────────────────────────────────────

    btnStart.addEventListener('click', async () => {
        const status = (await fetch(`${API_BASE}/simulation/state`)
            .then(r => r.json())).status;

        try {
            if (status === 'PAUSED') {
                await apiPost('/resume');
            } else {
                await apiPost('/start', {
                    targetAngles: getTargetAngles(),
                    durationMs:  parseInt(durationInput.value, 10),
                });
            }
        } catch (err) {
            console.error('Start failed:', err);
        }
    });

    btnPause.addEventListener('click', async () => {
        try {
            const state = await fetch(`${API_BASE}/simulation/state`)
                .then(r => r.json());
            if (state.status === 'PAUSED') {
                await apiPost('/resume');
            } else {
                await apiPost('/pause');
            }
        } catch (err) {
            console.error('Pause/Resume failed:', err);
        }
    });

    btnStop.addEventListener('click', async () => {
        try {
            await apiPost('/stop');
        } catch (err) {
            console.error('Stop failed:', err);
        }
    });

    btnReset.addEventListener('click', async () => {
        try {
            const state = await apiPost('/reset');
            applyState(state);
        } catch (err) {
            console.error('Reset failed:', err);
        }
    });

    // ── WebSocket connection ──────────────────────────────────────────────────

    function connectWS() {
        RobotWS.connect(
            // onMessage
            (state) => applyState(state),

            // onOpen
            () => {
                wsBadge.textContent  = 'WS';
                wsBadge.className    = 'badge connected';
            },

            // onClose
            () => {
                wsBadge.textContent  = 'WS';
                wsBadge.className    = 'badge disconnected';
            }
        );
    }

    // ── WS badge update ───────────────────────────────────────────────────────

    function setWsBadge(className, text) {
        wsBadge.className   = `badge ${className}`;
        wsBadge.textContent = text;
    }

    // ── Init ──────────────────────────────────────────────────────────────────

    buildTargetSliders();
    buildJointTable();
    connectWS();

    // Load initial state via REST
    try {
        const state = await fetch(`${API_BASE}/simulation/state`).then(r => r.json());
        applyState(state);
    } catch (err) {
        console.error('Cannot reach backend:', err);
        updateBadge('OFFLINE');
    }

})();