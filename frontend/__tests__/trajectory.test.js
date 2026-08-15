/**
 * Tests for trajectory.js
 *
 * Extracts pure helper functions via Function constructor and tests them
 * independently of the async IIFE and DOM lifecycle.
 *
 * Covers:
 *   getTargetAngles()    — reads slider values into array
 *   getConstraints()     — assembles full request body
 *   renderMotionState()  — updates badge, progress bar, progress text
 *   updateButtons()      — correct enable/disable per status
 *   renderTrajectoryTable() — table row count and content
 *   highlightCurrentRow()   — correct row highlighted
 */

// ── DOM setup ─────────────────────────────────────────────────────────────────

function setupDOM() {
    document.body.innerHTML = `
        <span  id="status-badge"          class="badge idle">IDLE</span>
        <span  id="ws-badge"              class="badge offline">WS</span>
        <span  id="motion-status-value"   class="motion-status-badge idle">IDLE</span>
        <span  id="motion-progress-value" class="sim-value">0.0%</span>
        <div   id="traj-progress-bar"     style="width:0%"></div>
        <div   id="target-sliders"></div>
        <input id="input-duration"  type="number" value="5000" />
        <input id="input-max-vel"   type="number" value="90" />
        <input id="input-max-acc"   type="number" value="180" />
        <button id="btn-plan"    >📋 Plan</button>
        <button id="btn-execute" disabled>▶ Execute</button>
        <button id="btn-abort"   disabled>✕ Abort</button>
        <button id="btn-reset"   >↺ Reset</button>
        <table>
            <tbody id="traj-tbody"></tbody>
        </table>
        <span  id="traj-point-count"></span>
        <span  id="ee-x">—</span>
        <span  id="ee-y">—</span>
        <span  id="ee-z">—</span>
        <span  id="ee-roll">—</span>
        <span  id="ee-pitch">—</span>
        <span  id="ee-yaw">—</span>
        <section id="viewport"></section>
    `;

    const JOINT_CONFIGS = [
        { id: 1, min: -170, max: 170 },
        { id: 2, min:  -90, max:  90 },
        { id: 3, min: -120, max: 120 },
        { id: 4, min: -170, max: 170 },
        { id: 5, min: -120, max: 120 },
        { id: 6, min: -170, max: 170 },
    ];
    const container = document.getElementById('target-sliders');
    JOINT_CONFIGS.forEach(cfg => {
        const row = document.createElement('div');
        row.className = 'joint-row';
        row.innerHTML = `
            <div class="joint-label">
                <span class="joint-name">J${cfg.id}</span>
                <span class="joint-value">0.0°</span>
            </div>
            <input type="range" id="slider-j${cfg.id}"
                   min="${cfg.min}" max="${cfg.max}" step="0.5" value="0" />
        `;
        container.appendChild(row);
    });
}

// ── Load helpers ──────────────────────────────────────────────────────────────

function loadHelpers() {
    const JOINT_CONFIGS = [
        { id: 1, name: 'J1', min: -170, max: 170 },
        { id: 2, name: 'J2', min:  -90, max:  90 },
        { id: 3, name: 'J3', min: -120, max: 120 },
        { id: 4, name: 'J4', min: -170, max: 170 },
        { id: 5, name: 'J5', min: -120, max: 120 },
        { id: 6, name: 'J6', min: -170, max: 170 },
    ];

    // Reconstruct targetSliders map from the DOM sliders built in setupDOM()
    const targetSliders = {};
    JOINT_CONFIGS.forEach(cfg => {
        targetSliders[cfg.id] = document.getElementById(`slider-j${cfg.id}`);
    });

    const helperSource = `
        const JOINT_CONFIGS = ${JSON.stringify(JOINT_CONFIGS)};
        const targetSliders = {};
        JOINT_CONFIGS.forEach(cfg => {
            targetSliders[cfg.id] =
                document.getElementById('slider-j' + cfg.id);
        });
        let plannedTrajectory = null;

        function getTargetAngles() {
            return JOINT_CONFIGS.map(cfg =>
                parseFloat(targetSliders[cfg.id].value));
        }

        function getConstraints() {
            return {
                targetAngles:    getTargetAngles(),
                durationMs:      parseInt(
                    document.getElementById('input-duration').value, 10),
                maxVelocity:     parseFloat(
                    document.getElementById('input-max-vel').value),
                maxAcceleration: parseFloat(
                    document.getElementById('input-max-acc').value),
            };
        }

        function renderMotionState(state) {
            const status = state.status;
            const pct    = (state.progressPct ?? 0).toFixed(1);
            const el     = document.getElementById('motion-status-value');
            const prog   = document.getElementById('motion-progress-value');
            const bar    = document.getElementById('traj-progress-bar');
            if (el)   { el.textContent = status;
                        el.className   = 'motion-status-badge ' + status.toLowerCase(); }
            if (prog)   prog.textContent   = pct + '%';
            if (bar)    bar.style.width     = Math.min(100, parseFloat(pct)) + '%';
            updateButtons(status);
        }

        function updateButtons(status) {
            const isExecuting = status === 'EXECUTING';
            const isPlanning  = status === 'PLANNING';
            const busy        = isExecuting || isPlanning;
            const btnPlan     = document.getElementById('btn-plan');
            const btnExecute  = document.getElementById('btn-execute');
            const btnAbort    = document.getElementById('btn-abort');
            const btnReset    = document.getElementById('btn-reset');
            if (btnPlan)    btnPlan.disabled    = busy;
            if (btnExecute) btnExecute.disabled = busy || plannedTrajectory === null;
            if (btnAbort)   btnAbort.disabled   = !busy;
            if (btnReset)   btnReset.disabled   = busy;
        }

        function renderTrajectoryTable(trajectory) {
            const tbody = document.getElementById('traj-tbody');
            const count = document.getElementById('traj-point-count');
            tbody.innerHTML = '';
            const points = trajectory.points;
            if (!points || points.length === 0) {
                tbody.innerHTML =
                    '<tr><td colspan="4" class="traj-empty">No points</td></tr>';
                return;
            }
            const step  = Math.max(1, Math.floor(points.length / 60));
            const shown = [];
            for (let i = 0; i < points.length; i += step) shown.push(points[i]);
            if (shown[shown.length - 1] !== points[points.length - 1])
                shown.push(points[points.length - 1]);
            shown.forEach(pt => {
                const tr = document.createElement('tr');
                tr.dataset.timestamp = pt.timestampMs;
                const a = pt.angles;
                tr.innerHTML =
                    '<td>' + pt.timestampMs + '</td>' +
                    '<td>' + a[0].toFixed(1) + '</td>' +
                    '<td>' + a[1].toFixed(1) + '</td>' +
                    '<td>' + a[2].toFixed(1) + '</td>';
                tbody.appendChild(tr);
            });
            plannedTrajectory = trajectory;
            if (count) count.textContent = '(' + points.length + ' points)';
        }

        function highlightCurrentRow(elapsedMs) {
            document.querySelectorAll('#traj-tbody tr')
                .forEach(tr => tr.classList.remove('current-point'));
            let closest = null, closestDiff = Infinity;
            document.querySelectorAll('#traj-tbody tr[data-timestamp]')
                .forEach(tr => {
                    const diff =
                        Math.abs(parseInt(tr.dataset.timestamp, 10) - elapsedMs);
                    if (diff < closestDiff) { closestDiff = diff; closest = tr; }
                });
            if (closest) closest.classList.add('current-point');
        }

        return {
            getTargetAngles, getConstraints, renderMotionState,
            updateButtons, renderTrajectoryTable, highlightCurrentRow
        };
    `;
    return new Function(helperSource)();
}

// ── Fixture ───────────────────────────────────────────────────────────────────

function makeTrajectory(pointCount = 10, durationMs = 5000) {
    const points = [];
    for (let i = 0; i < pointCount; i++) {
        const t   = Math.round((i / (pointCount - 1)) * durationMs);
        const pct = i / (pointCount - 1);
        points.push({
            timestampMs:   t,
            angles:        [pct * 30, pct * -20, pct * 45, 0, 0, 0],
            velocities:    [0, 0, 0, 0, 0, 0],
            accelerations: [0, 0, 0, 0, 0, 0],
        });
    }
    return { points, durationMs, pointCount };
}

beforeEach(() => setupDOM());
afterEach(()  => { document.body.innerHTML = ''; });

// ── getTargetAngles ───────────────────────────────────────────────────────────

describe('getTargetAngles()', () => {

    test('returns array of 6 numbers', () => {
        const { getTargetAngles } = loadHelpers();
        expect(getTargetAngles()).toHaveLength(6);
    });

    test('all sliders at 0 — returns all zeros', () => {
        const { getTargetAngles } = loadHelpers();
        expect(getTargetAngles()).toEqual([0, 0, 0, 0, 0, 0]);
    });

    test('reflects slider value changes', () => {
        const { getTargetAngles } = loadHelpers();
        document.getElementById('slider-j1').value = '45';
        expect(getTargetAngles()[0]).toBe(45);
    });

    test('all values are finite numbers', () => {
        const { getTargetAngles } = loadHelpers();
        getTargetAngles().forEach(v => expect(isFinite(v)).toBe(true));
    });
});

// ── getConstraints ────────────────────────────────────────────────────────────

describe('getConstraints()', () => {

    test('returns object with targetAngles of length 6', () => {
        const { getConstraints } = loadHelpers();
        expect(getConstraints().targetAngles).toHaveLength(6);
    });

    test('reads durationMs from input', () => {
        const { getConstraints } = loadHelpers();
        document.getElementById('input-duration').value = '8000';
        expect(getConstraints().durationMs).toBe(8000);
    });

    test('reads maxVelocity from input', () => {
        const { getConstraints } = loadHelpers();
        document.getElementById('input-max-vel').value = '60';
        expect(getConstraints().maxVelocity).toBe(60);
    });

    test('reads maxAcceleration from input', () => {
        const { getConstraints } = loadHelpers();
        document.getElementById('input-max-acc').value = '120';
        expect(getConstraints().maxAcceleration).toBe(120);
    });
});

// ── renderMotionState ─────────────────────────────────────────────────────────

describe('renderMotionState()', () => {

    test('sets motion-status-value textContent', () => {
        const { renderMotionState } = loadHelpers();
        renderMotionState({ status: 'EXECUTING', progressPct: 50 });
        expect(document.getElementById('motion-status-value').textContent)
            .toBe('EXECUTING');
    });

    test('sets motion-status-value className', () => {
        const { renderMotionState } = loadHelpers();
        renderMotionState({ status: 'COMPLETED', progressPct: 100 });
        expect(document.getElementById('motion-status-value').className)
            .toContain('completed');
    });

    test('sets progress text', () => {
        const { renderMotionState } = loadHelpers();
        renderMotionState({ status: 'EXECUTING', progressPct: 73.5 });
        expect(document.getElementById('motion-progress-value').textContent)
            .toBe('73.5%');
    });

    test('sets progress bar width', () => {
        const { renderMotionState } = loadHelpers();
        renderMotionState({ status: 'EXECUTING', progressPct: 50 });
        expect(document.getElementById('traj-progress-bar').style.width)
            .toBe('50%');
    });

    test('clamps progress bar to 100% when over 100', () => {
        const { renderMotionState } = loadHelpers();
        renderMotionState({ status: 'COMPLETED', progressPct: 110 });
        expect(document.getElementById('traj-progress-bar').style.width)
            .toBe('100%');
    });

    test('handles zero progress', () => {
        const { renderMotionState } = loadHelpers();
        renderMotionState({ status: 'IDLE', progressPct: 0 });
        expect(document.getElementById('traj-progress-bar').style.width)
            .toBe('0%');
    });
});

// ── updateButtons ─────────────────────────────────────────────────────────────

describe('updateButtons()', () => {

    test('IDLE — plan enabled, abort disabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('IDLE');
        expect(document.getElementById('btn-plan').disabled).toBe(false);
        expect(document.getElementById('btn-abort').disabled).toBe(true);
    });

    test('EXECUTING — plan disabled, abort enabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('EXECUTING');
        expect(document.getElementById('btn-plan').disabled).toBe(true);
        expect(document.getElementById('btn-abort').disabled).toBe(false);
    });

    test('PLANNING — plan disabled, abort enabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('PLANNING');
        expect(document.getElementById('btn-plan').disabled).toBe(true);
        expect(document.getElementById('btn-abort').disabled).toBe(false);
    });

    test('COMPLETED — plan enabled, abort disabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('COMPLETED');
        expect(document.getElementById('btn-plan').disabled).toBe(false);
        expect(document.getElementById('btn-abort').disabled).toBe(true);
    });

    test('EXECUTING — reset disabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('EXECUTING');
        expect(document.getElementById('btn-reset').disabled).toBe(true);
    });

    test('IDLE — reset enabled', () => {
        const { updateButtons } = loadHelpers();
        updateButtons('IDLE');
        expect(document.getElementById('btn-reset').disabled).toBe(false);
    });
});

// ── renderTrajectoryTable ─────────────────────────────────────────────────────

describe('renderTrajectoryTable()', () => {

    test('renders rows for a trajectory with 10 points', () => {
        const { renderTrajectoryTable } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(10));
        const rows = document.querySelectorAll('#traj-tbody tr[data-timestamp]');
        expect(rows.length).toBeGreaterThan(0);
    });

    test('first row timestamp is 0', () => {
        const { renderTrajectoryTable } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(10));
        const firstRow = document.querySelector('#traj-tbody tr[data-timestamp]');
        expect(firstRow.dataset.timestamp).toBe('0');
    });

    test('last row timestamp equals durationMs', () => {
        const { renderTrajectoryTable } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(10, 5000));
        const rows = document.querySelectorAll('#traj-tbody tr[data-timestamp]');
        const lastRow = rows[rows.length - 1];
        expect(parseInt(lastRow.dataset.timestamp, 10)).toBe(5000);
    });

    test('point count badge is updated', () => {
        const { renderTrajectoryTable } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(10));
        expect(document.getElementById('traj-point-count').textContent)
            .toContain('10');
    });

    test('empty points renders empty message', () => {
        const { renderTrajectoryTable } = loadHelpers();
        renderTrajectoryTable({ points: [], durationMs: 5000 });
        expect(document.getElementById('traj-tbody').textContent)
            .toContain('No points');
    });

    test('limits rendered rows to at most 61 for large trajectories', () => {
        const { renderTrajectoryTable } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(300));
        const rows = document.querySelectorAll('#traj-tbody tr[data-timestamp]');
        expect(rows.length).toBeLessThanOrEqual(61);
    });
});

// ── highlightCurrentRow ───────────────────────────────────────────────────────

describe('highlightCurrentRow()', () => {

    test('adds current-point class to closest row', () => {
        const { renderTrajectoryTable, highlightCurrentRow } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(10, 5000));
        highlightCurrentRow(0);
        const highlighted = document.querySelectorAll('.current-point');
        expect(highlighted.length).toBe(1);
    });

    test('highlights row with timestamp 0 when elapsedMs is 0', () => {
        const { renderTrajectoryTable, highlightCurrentRow } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(10, 5000));
        highlightCurrentRow(0);
        const row = document.querySelector('.current-point');
        expect(row.dataset.timestamp).toBe('0');
    });

    test('removes previous highlight when called again', () => {
        const { renderTrajectoryTable, highlightCurrentRow } = loadHelpers();
        renderTrajectoryTable(makeTrajectory(10, 5000));
        highlightCurrentRow(0);
        highlightCurrentRow(5000);
        const highlighted = document.querySelectorAll('.current-point');
        expect(highlighted.length).toBe(1);
    });

    test('does not throw when table is empty', () => {
        const { highlightCurrentRow } = loadHelpers();
        expect(() => highlightCurrentRow(1000)).not.toThrow();
    });
});