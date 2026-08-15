/**
 * safety.js
 * Safety status panel for Phase 6.
 *
 * Responsibilities:
 *   - Poll GET /api/safety/status every 500ms
 *   - Render emergency stop banner and badge
 *   - Render active violations list
 *   - Render active alarm list
 *   - Render alarm history table
 *   - Handle Acknowledge All button
 *   - Handle Acknowledge & Reset banner button
 *
 * Public API (called by fault.js after fault injection):
 *   Safety.refresh()
 */

const Safety = (() => {

    const API_BASE   = 'http://localhost:8080/api';
    const POLL_MS    = 500;

    let pollTimer = null;

    // ── DOM refs ──────────────────────────────────────────────────────────────

    const estopBanner   = document.getElementById('estop-banner');
    const estopBadge    = document.getElementById('estop-badge');
    const statusBadge   = document.getElementById('status-badge');
    const btnAck        = document.getElementById('btn-acknowledge');
    const btnAckAlarms  = document.getElementById('btn-ack-alarms');
    const valEstop      = document.getElementById('val-estop');
    const valCritical   = document.getElementById('val-critical');
    const valAlarmCount = document.getElementById('val-alarm-count');
    const valFault      = document.getElementById('val-fault');
    const violationList = document.getElementById('violation-list');
    const alarmList     = document.getElementById('alarm-list');
    const historyTbody  = document.getElementById('alarm-history-tbody');

    // ── API helpers ───────────────────────────────────────────────────────────

    async function fetchStatus() {
        const res = await fetch(`${API_BASE}/safety/status`);
        if (!res.ok) throw new Error(`GET /safety/status → ${res.status}`);
        return res.json();
    }

    async function fetchAlarms() {
        const res = await fetch(`${API_BASE}/safety/alarms`);
        if (!res.ok) throw new Error(`GET /safety/alarms → ${res.status}`);
        return res.json();
    }

    async function fetchAlarmHistory() {
        const res = await fetch(`${API_BASE}/safety/alarms/history`);
        if (!res.ok) throw new Error(`GET /safety/alarms/history → ${res.status}`);
        return res.json();
    }

    async function postAcknowledge() {
        const res = await fetch(`${API_BASE}/safety/acknowledge`, { method: 'POST' });
        if (!res.ok) throw new Error(`POST /safety/acknowledge → ${res.status}`);
        return res.json();
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    function renderStatus(status) {
        const estop    = status.emergencyStop;
        const critical = status.hasCritical;
        const count    = status.activeAlarmCount;
        const faults   = status.hasActiveFaults;

        // E-stop banner + badge
        if (estopBanner) {
            estopBanner.classList.toggle('hidden', !estop);
        }
        if (estopBadge) {
            estopBadge.textContent = estop ? 'E-STOP' : 'SAFE';
            estopBadge.className   = `badge ${estop ? 'estop' : 'safe'}`;
        }

        // Status rows
        setStatusValue(valEstop,
            estop ? 'ACTIVE' : 'OK',
            estop ? 'critical' : 'ok');

        setStatusValue(valCritical,
            critical ? 'YES' : 'NO',
            critical ? 'critical' : 'ok');

        setStatusValue(valAlarmCount,
            String(count),
            count > 0 ? 'warn' : 'ok');

        setStatusValue(valFault,
            faults ? 'YES' : 'NO',
            faults ? 'warn' : 'ok');

        // Violations
        renderViolations(status.violations || []);
    }

    function setStatusValue(el, text, cls) {
        if (!el) return;
        el.textContent = text;
        el.className   = `status-value ${cls}`;
    }

    function renderViolations(violations) {
        if (!violationList) return;
        if (violations.length === 0) {
            violationList.innerHTML = '<span class="empty-msg">No violations</span>';
            return;
        }
        violationList.innerHTML = '';
        violations.forEach(v => {
            const div = document.createElement('div');
            const isCritical = ['CURRENT_LIMIT', 'COLLISION'].includes(v.violationType);
            div.className = `violation-item${isCritical ? '' : ' medium'}`;
            div.textContent = v.message;
            violationList.appendChild(div);
        });
    }

    function renderAlarms(alarms) {
        if (!alarmList) return;
        if (alarms.length === 0) {
            alarmList.innerHTML = '<span class="empty-msg">No active alarms</span>';
            return;
        }
        alarmList.innerHTML = '';
        alarms.forEach(alarm => {
            const div = document.createElement('div');
            div.className = 'alarm-item';
            div.innerHTML = `
                <div class="alarm-item-header">
                    <span class="alarm-joint">${alarm.jointName}</span>
                    <span class="alarm-level ${alarm.level}">${alarm.level}</span>
                </div>
                <span class="alarm-message">${alarm.message}</span>
            `;
            alarmList.appendChild(div);
        });
    }

    function renderAlarmHistory(history) {
        if (!historyTbody) return;
        if (history.length === 0) {
            historyTbody.innerHTML =
                '<tr><td colspan="5" class="empty-msg">No alarm history</td></tr>';
            return;
        }
        historyTbody.innerHTML = '';
        // Show most recent first
        [...history].reverse().forEach(alarm => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${alarm.id}</td>
                <td><span class="alarm-level ${alarm.level}">${alarm.level}</span></td>
                <td>${alarm.jointName}</td>
                <td>${alarm.message}</td>
                <td>${alarm.acknowledged ? '✓' : '—'}</td>
            `;
            historyTbody.appendChild(tr);
        });
    }

    // ── Full refresh ──────────────────────────────────────────────────────────

    async function refresh() {
        try {
            const [status, alarms, history] = await Promise.all([
                fetchStatus(),
                fetchAlarms(),
                fetchAlarmHistory(),
            ]);
            renderStatus(status);
            renderAlarms(alarms);
            renderAlarmHistory(history);

            if (statusBadge) {
                statusBadge.textContent = status.emergencyStop ? 'E-STOP' : 'IDLE';
                statusBadge.className   =
                    `badge ${status.emergencyStop ? 'fault' : 'idle'}`;
            }
        } catch (err) {
            console.error('Safety refresh failed:', err);
        }
    }

    // ── Polling ───────────────────────────────────────────────────────────────

    function startPolling() {
        refresh();
        pollTimer = setInterval(refresh, POLL_MS);
    }

    function stopPolling() {
        clearInterval(pollTimer);
    }

    // ── Button handlers ───────────────────────────────────────────────────────

    if (btnAck) {
        btnAck.addEventListener('click', async () => {
            try {
                await postAcknowledge();
                await refresh();
            } catch (err) {
                console.error('Acknowledge failed:', err);
            }
        });
    }

    if (btnAckAlarms) {
        btnAckAlarms.addEventListener('click', async () => {
            try {
                await postAcknowledge();
                await refresh();
            } catch (err) {
                console.error('Acknowledge alarms failed:', err);
            }
        });
    }

    // ── Init ──────────────────────────────────────────────────────────────────

    startPolling();

    return { refresh, startPolling, stopPolling };

})();