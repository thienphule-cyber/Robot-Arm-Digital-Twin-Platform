/**
 * analytics.js
 * Data Logging and Analytics dashboard for Phase 7.
 *
 * Responsibilities:
 *   - Session lifecycle (start / stop / reset)
 *   - Fetch AnalyticsReport and render stat cards + joint table
 *   - Render temperature, current, and velocity bar charts via Chart.js
 *   - Fetch and render session history table
 *   - Auto-refresh report every 2s when session is active
 */

(() => {

    const API_BASE   = 'http://localhost:8080/api';
    const REFRESH_MS = 2000;

    let refreshTimer = null;
    let charts       = {};

    // ── DOM refs ──────────────────────────────────────────────────────────────

    const sessionBadge      = document.getElementById('session-badge');
    const statusBadge       = document.getElementById('status-badge');
    const btnStart          = document.getElementById('btn-start-session');
    const btnStop           = document.getElementById('btn-stop-session');
    const btnReset          = document.getElementById('btn-reset-session');
    const btnRefresh        = document.getElementById('btn-refresh-report');
    const sessionIdVal      = document.getElementById('session-id-val');
    const sessionDurVal     = document.getElementById('session-duration-val');
    const sessionTicksVal   = document.getElementById('session-ticks-val');
    const sessionCyclesVal  = document.getElementById('session-cycles-val');
    const sessionAlarmsVal  = document.getElementById('session-alarms-val');
    const jointTbody        = document.getElementById('joint-analytics-tbody');
    const sessionTbody      = document.getElementById('session-history-tbody');

    // Stat card elements
    const statSimTime  = document.getElementById('stat-sim-time');
    const statCycles   = document.getElementById('stat-cycles');
    const statAlarms   = document.getElementById('stat-alarms');
    const statEstops   = document.getElementById('stat-estops');
    const statMaxTemp  = document.getElementById('stat-max-temp');
    const statMaxCurr  = document.getElementById('stat-max-curr');
    const statMaxVel   = document.getElementById('stat-max-vel');

    // ── API helpers ───────────────────────────────────────────────────────────

    async function apiPost(endpoint) {
        const res = await fetch(`${API_BASE}/analytics${endpoint}`,
            { method: 'POST' });
        if (!res.ok && res.status !== 204)
            throw new Error(`POST ${endpoint} → ${res.status}`);
        if (res.status === 204) return null;
        return res.json();
    }

    async function fetchReport() {
        const res = await fetch(`${API_BASE}/analytics/report`);
        if (res.status === 204) return null;
        if (!res.ok) throw new Error(`GET /analytics/report → ${res.status}`);
        return res.json();
    }

    async function fetchSessions() {
        const res = await fetch(`${API_BASE}/analytics/sessions`);
        if (!res.ok) throw new Error(`GET /analytics/sessions → ${res.status}`);
        return res.json();
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    function renderSessionBar(session) {
        if (!session) {
            setText(sessionIdVal,     '—');
            setText(sessionDurVal,    '—');
            setText(sessionTicksVal,  '—');
            setText(sessionCyclesVal, '—');
            setText(sessionAlarmsVal, '—');
            return;
        }
        setText(sessionIdVal,     String(session.id));
        setText(sessionDurVal,    formatDuration(session.durationMs));
        setText(sessionTicksVal,  String(session.totalTicks));
        setText(sessionCyclesVal, String(session.motionCycles));
        setText(sessionAlarmsVal, String(session.totalAlarms));
    }

    function renderSessionBadge(session) {
        if (!session) {
            sessionBadge.textContent = 'NO SESSION';
            sessionBadge.className   = 'badge offline';
            return;
        }
        if (session.status === 'ACTIVE') {
            sessionBadge.textContent = 'RECORDING';
            sessionBadge.className   = 'badge recording';
        } else {
            sessionBadge.textContent = session.status;
            sessionBadge.className   = 'badge stopped';
        }
    }

    function renderButtons(session) {
        const isActive = session && session.status === 'ACTIVE';
        btnStart.disabled = isActive;
        btnStop.disabled  = !isActive;
    }

    function renderStatCards(report) {
        if (!report) {
            [statSimTime, statCycles, statAlarms, statEstops,
             statMaxTemp, statMaxCurr, statMaxVel]
                .forEach(el => { if (el) el.textContent = '—'; });
            return;
        }
        const s = report.session;
        setText(statSimTime, report.simulationTimeSec.toFixed(1));
        setText(statCycles,  String(s.motionCycles));
        setText(statAlarms,  String(s.totalAlarms));
        setText(statEstops,  String(s.emergencyStops));
        setText(statMaxTemp, report.maxTemperatureC.toFixed(1));
        setText(statMaxCurr, report.maxCurrentA.toFixed(2));
        setText(statMaxVel,  report.maxVelocityDps.toFixed(1));
    }

    function renderJointTable(report) {
        if (!jointTbody) return;
        if (!report || !report.jointAnalytics
                || report.jointAnalytics.length === 0) {
            jointTbody.innerHTML = `
                <tr>
                    <td colspan="9" class="analytics-empty">
                        Start a session to collect data
                    </td>
                </tr>`;
            return;
        }
        jointTbody.innerHTML = '';
        report.jointAnalytics.forEach(ja => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${ja.jointName}</td>
                <td>${ja.minPositionDeg.toFixed(2)}</td>
                <td>${ja.maxPositionDeg.toFixed(2)}</td>
                <td>${ja.avgPositionDeg.toFixed(2)}</td>
                <td>${ja.maxVelocityDps.toFixed(1)}</td>
                <td>${ja.maxTemperatureC.toFixed(1)}</td>
                <td>${ja.avgTemperatureC.toFixed(1)}</td>
                <td>${ja.maxCurrentA.toFixed(2)}</td>
                <td>${ja.avgCurrentA.toFixed(2)}</td>
            `;
            jointTbody.appendChild(tr);
        });
    }

    function renderCharts(report) {
        const labels = report && report.jointAnalytics
            ? report.jointAnalytics.map(ja => ja.jointName)
            : ['J1','J2','J3','J4','J5','J6'];

        const tempData = report
            ? report.jointAnalytics.map(ja => ja.maxTemperatureC)
            : [];
        const currData = report
            ? report.jointAnalytics.map(ja => ja.maxCurrentA)
            : [];
        const velData  = report
            ? report.jointAnalytics.map(ja => ja.maxVelocityDps)
            : [];

        updateChart('chart-temperature', 'Temperature (°C)',
                labels, tempData, '#f0883e');
        updateChart('chart-current',     'Current (A)',
                labels, currData, '#58a6ff');
        updateChart('chart-velocity',    'Velocity (°/s)',
                labels, velData,  '#3fb950');
    }

    /**
     * Creates or updates a Chart.js bar chart.
     *
     * @param {string}   canvasId  canvas element id
     * @param {string}   label     dataset label
     * @param {string[]} labels    x-axis labels
     * @param {number[]} data      bar values
     * @param {string}   color     bar colour
     */
    function updateChart(canvasId, label, labels, data, color) {
        const canvas = document.getElementById(canvasId);
        if (!canvas) return;

        if (charts[canvasId]) {
            charts[canvasId].data.labels        = labels;
            charts[canvasId].data.datasets[0].data = data;
            charts[canvasId].update();
            return;
        }

        charts[canvasId] = new Chart(canvas, {
            type: 'bar',
            data: {
                labels,
                datasets: [{
                    label,
                    data,
                    backgroundColor: color + '99',
                    borderColor:     color,
                    borderWidth:     1,
                    borderRadius:    4,
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: true,
                plugins: {
                    legend: { display: false },
                },
                scales: {
                    x: {
                        ticks: { color: '#8b949e', font: { size: 11 } },
                        grid:  { color: '#21262d' },
                    },
                    y: {
                        ticks: { color: '#8b949e', font: { size: 11 } },
                        grid:  { color: '#21262d' },
                        beginAtZero: true,
                    }
                }
            }
        });
    }

    function renderSessionHistory(sessions) {
        if (!sessionTbody) return;
        if (!sessions || sessions.length === 0) {
            sessionTbody.innerHTML = `
                <tr>
                    <td colspan="7" class="analytics-empty">
                        No sessions recorded
                    </td>
                </tr>`;
            return;
        }
        sessionTbody.innerHTML = '';
        // Most recent first
        [...sessions].reverse().forEach(s => {
            const tr = document.createElement('tr');
            tr.innerHTML = `
                <td>${s.id}</td>
                <td><span class="sess-status ${s.status}">${s.status}</span></td>
                <td>${formatDuration(s.durationMs)}</td>
                <td>${s.totalTicks}</td>
                <td>${s.motionCycles}</td>
                <td>${s.totalAlarms}</td>
                <td>${s.emergencyStops}</td>
            `;
            sessionTbody.appendChild(tr);
        });
    }

    // ── Full refresh ──────────────────────────────────────────────────────────

    async function refresh() {
        try {
            const [report, sessions] = await Promise.all([
                fetchReport(),
                fetchSessions(),
            ]);

            const session = report ? report.session : null;
            renderSessionBar(session);
            renderSessionBadge(session);
            renderButtons(session);
            renderStatCards(report);
            renderJointTable(report);
            renderCharts(report);
            renderSessionHistory(sessions);

        } catch (err) {
            console.error('Analytics refresh failed:', err);
        }
    }

    // ── Auto-refresh ──────────────────────────────────────────────────────────

    function startAutoRefresh() {
        stopAutoRefresh();
        refreshTimer = setInterval(refresh, REFRESH_MS);
    }

    function stopAutoRefresh() {
        clearInterval(refreshTimer);
    }

    // ── Button handlers ───────────────────────────────────────────────────────

    btnStart.addEventListener('click', async () => {
        try {
            await apiPost('/session/start');
            await refresh();
            startAutoRefresh();
        } catch (err) {
            console.error('Start session failed:', err);
        }
    });

    btnStop.addEventListener('click', async () => {
        try {
            stopAutoRefresh();
            await apiPost('/session/stop');
            await refresh();
        } catch (err) {
            console.error('Stop session failed:', err);
        }
    });

    btnReset.addEventListener('click', async () => {
        try {
            stopAutoRefresh();
            await apiPost('/session/reset');
            await refresh();
        } catch (err) {
            console.error('Reset session failed:', err);
        }
    });

    btnRefresh.addEventListener('click', async () => {
        await refresh();
    });

    // ── Helpers ───────────────────────────────────────────────────────────────

    function setText(el, text) {
        if (el) el.textContent = text;
    }

    /**
     * Formats a duration in milliseconds to "Xm Ys" format.
     *
     * @param {number} ms duration in milliseconds
     * @returns {string}
     */
    function formatDuration(ms) {
        if (!ms || ms <= 0) return '0s';
        const totalSec = Math.floor(ms / 1000);
        const min      = Math.floor(totalSec / 60);
        const sec      = totalSec % 60;
        return min > 0 ? `${min}m ${sec}s` : `${sec}s`;
    }

    // ── Init ──────────────────────────────────────────────────────────────────

    refresh();

})();