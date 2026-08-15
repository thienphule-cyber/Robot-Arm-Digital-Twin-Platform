/**
 * dashboard.js
 * Live telemetry dashboard for Phase 5.
 *
 * Responsibilities:
 *   - Connect to /ws/telemetry WebSocket
 *   - Render joint telemetry table (position, velocity, acceleration, temp, current)
 *   - Render temperature gauges per joint
 *   - Render current bars per joint
 *   - Render velocity sparkline canvases per joint
 *   - Update summary bar (tick, timestamp, max values)
 *   - Apply warning/danger colouring based on thresholds
 */

(() => {

    // ── Thresholds ────────────────────────────────────────────────────────────

    const TEMP_WARN_C    = 60.0;
    const TEMP_HOT_C     = 80.0;
    const TEMP_MAX_C     = 100.0;
    const CURR_MAX_A     = 10.0;
    const VEL_MAX_DPS    = 360.0;

    // ── Sparkline history ─────────────────────────────────────────────────────

    const SPARK_HISTORY  = 60;    // number of samples to display
    const velocityHistory = {};   // jointId → number[]

    // ── Joint config ──────────────────────────────────────────────────────────

    const JOINT_IDS = [1, 2, 3, 4, 5, 6];

    // ── DOM refs ──────────────────────────────────────────────────────────────

    const statusBadge = document.getElementById('status-badge');
    const wsBadge     = document.getElementById('ws-badge');
    const sumTick     = document.getElementById('sum-tick');
    const sumTime     = document.getElementById('sum-time');
    const sumMaxTemp  = document.getElementById('sum-max-temp');
    const sumMaxCurr  = document.getElementById('sum-max-curr');
    const sumMaxVel   = document.getElementById('sum-max-vel');

    // ── Build static DOM ──────────────────────────────────────────────────────

    function buildTelemetryTable() {
        const tbody = document.getElementById('telemetry-tbody');
        tbody.innerHTML = '';
        JOINT_IDS.forEach(id => {
            const tr = document.createElement('tr');
            tr.id = `trow-${id}`;
            tr.innerHTML = `
                <td id="td-name-${id}">J${id}</td>
                <td id="td-pos-${id}">—</td>
                <td id="td-vel-${id}">—</td>
                <td id="td-acc-${id}">—</td>
                <td id="td-temp-${id}">—</td>
                <td id="td-curr-${id}">—</td>
            `;
            tbody.appendChild(tr);
        });
    }

    function buildTemperatureGauges() {
        const container = document.getElementById('temp-gauges');
        container.innerHTML = '';
        JOINT_IDS.forEach(id => {
            const row = document.createElement('div');
            row.className = 'gauge-row';
            row.innerHTML = `
                <span class="gauge-label">J${id}</span>
                <div class="gauge-track">
                    <div class="gauge-fill" id="gauge-fill-${id}"
                         style="width:0%"></div>
                </div>
                <span class="gauge-value" id="gauge-val-${id}">25.0°C</span>
            `;
            container.appendChild(row);
        });
    }

    function buildCurrentBars() {
        const container = document.getElementById('current-bars');
        container.innerHTML = '';
        JOINT_IDS.forEach(id => {
            const row = document.createElement('div');
            row.className = 'curr-row';
            row.innerHTML = `
                <span class="curr-label">J${id}</span>
                <div class="curr-track">
                    <div class="curr-fill" id="curr-fill-${id}"
                         style="width:0%"></div>
                </div>
                <span class="curr-value" id="curr-val-${id}">0.00 A</span>
            `;
            container.appendChild(row);
        });
    }

    function buildVelocitySparklines() {
        const container = document.getElementById('velocity-sparklines');
        container.innerHTML = '';
        JOINT_IDS.forEach(id => {
            velocityHistory[id] = [];
            const row = document.createElement('div');
            row.className = 'spark-row';
            row.innerHTML = `
                <span class="spark-label">J${id}</span>
                <canvas class="spark-canvas" id="spark-${id}"></canvas>
                <span class="spark-value" id="spark-val-${id}">0.0°/s</span>
            `;
            container.appendChild(row);
        });
    }

    // ── Update functions ──────────────────────────────────────────────────────

    /**
     * Applies a full TelemetrySnapshot to all dashboard elements.
     *
     * @param {Object} snapshot  TelemetrySnapshot JSON from backend
     */
    function applySnapshot(snapshot) {
        if (!snapshot || !snapshot.joints) return;

        updateSummaryBar(snapshot);
        updateStatusBadge(snapshot.robotStatus);

        snapshot.joints.forEach(jt => {
            updateTableRow(jt);
            updateTemperatureGauge(jt);
            updateCurrentBar(jt);
            updateVelocitySparkline(jt);
        });
    }

    function updateSummaryBar(snapshot) {
        if (sumTick) sumTick.textContent = snapshot.tickCount;

        if (sumTime) {
            const d = new Date(snapshot.timestampMs);
            sumTime.textContent = d.toLocaleTimeString();
        }

        if (snapshot.joints) {
            const maxTemp = Math.max(...snapshot.joints.map(j => j.temperatureC));
            const maxCurr = Math.max(...snapshot.joints.map(j => j.currentA));
            const maxVel  = Math.max(...snapshot.joints.map(j =>
                    Math.abs(j.velocityDps)));

            if (sumMaxTemp) sumMaxTemp.textContent = maxTemp.toFixed(1);
            if (sumMaxCurr) sumMaxCurr.textContent = maxCurr.toFixed(2);
            if (sumMaxVel)  sumMaxVel.textContent  = maxVel.toFixed(1);
        }
    }

    function updateStatusBadge(robotStatus) {
        if (!statusBadge) return;
        statusBadge.textContent = robotStatus ?? '—';
        statusBadge.className   = 'badge ' + (robotStatus ?? 'idle').toLowerCase();
    }

    function updateTableRow(jt) {
        const row = document.getElementById(`trow-${jt.jointId}`);
        if (!row) return;

        setText(`td-pos-${jt.jointId}`,  `${jt.positionDeg.toFixed(2)}°`);
        setText(`td-vel-${jt.jointId}`,  `${jt.velocityDps.toFixed(1)}°/s`);
        setText(`td-acc-${jt.jointId}`,  `${jt.accelerationDps2.toFixed(1)}°/s²`);
        setText(`td-temp-${jt.jointId}`, `${jt.temperatureC.toFixed(1)}°C`);
        setText(`td-curr-${jt.jointId}`, `${jt.currentA.toFixed(2)} A`);

        // Row colour based on temperature threshold
        row.classList.remove('warning', 'danger');
        if (jt.temperatureC >= TEMP_HOT_C)  row.classList.add('danger');
        else if (jt.temperatureC >= TEMP_WARN_C) row.classList.add('warning');
    }

    function updateTemperatureGauge(jt) {
        const fill = document.getElementById(`gauge-fill-${jt.jointId}`);
        const val  = document.getElementById(`gauge-val-${jt.jointId}`);
        if (!fill || !val) return;

        const pct = Math.min(100, ((jt.temperatureC - 25) / (TEMP_MAX_C - 25)) * 100);
        fill.style.width = `${Math.max(0, pct).toFixed(1)}%`;

        fill.classList.remove('warm', 'hot');
        if (jt.temperatureC >= TEMP_HOT_C)       fill.classList.add('hot');
        else if (jt.temperatureC >= TEMP_WARN_C)  fill.classList.add('warm');

        val.textContent = `${jt.temperatureC.toFixed(1)}°C`;
    }

    function updateCurrentBar(jt) {
        const fill = document.getElementById(`curr-fill-${jt.jointId}`);
        const val  = document.getElementById(`curr-val-${jt.jointId}`);
        if (!fill || !val) return;

        const pct = Math.min(100, (jt.currentA / CURR_MAX_A) * 100);
        fill.style.width = `${Math.max(0, pct).toFixed(1)}%`;
        val.textContent  = `${jt.currentA.toFixed(2)} A`;
    }

    function updateVelocitySparkline(jt) {
        const canvas = document.getElementById(`spark-${jt.jointId}`);
        const val    = document.getElementById(`spark-val-${jt.jointId}`);
        if (!canvas || !val) return;

        // Maintain history ring buffer
        if (!velocityHistory[jt.jointId]) velocityHistory[jt.jointId] = [];
        const history = velocityHistory[jt.jointId];
        history.push(jt.velocityDps);
        if (history.length > SPARK_HISTORY) history.shift();

        drawSparkline(canvas, history);
        val.textContent = `${jt.velocityDps.toFixed(1)}°/s`;
    }

    /**
     * Draws a velocity history sparkline onto a canvas element.
     *
     * @param {HTMLCanvasElement} canvas
     * @param {number[]}          data    velocity values
     */
    function drawSparkline(canvas, data) {
        const ctx = canvas.getContext('2d');
        const w   = canvas.clientWidth  || canvas.width  || 100;
        const h   = canvas.clientHeight || canvas.height || 32;

        // Sync canvas resolution with CSS size
        canvas.width  = w;
        canvas.height = h;

        ctx.clearRect(0, 0, w, h);

        if (data.length < 2) return;

        const maxAbs = Math.max(1, ...data.map(Math.abs));
        const mid    = h / 2;
        const xStep  = w / (SPARK_HISTORY - 1);

        // Zero line
        ctx.strokeStyle = '#21262d';
        ctx.lineWidth   = 1;
        ctx.beginPath();
        ctx.moveTo(0, mid);
        ctx.lineTo(w, mid);
        ctx.stroke();

        // Velocity line
        ctx.strokeStyle = '#58a6ff';
        ctx.lineWidth   = 1.5;
        ctx.beginPath();

        const startIdx = Math.max(0, SPARK_HISTORY - data.length);

        data.forEach((v, i) => {
            const x = (startIdx + i) * xStep;
            const y = mid - (v / maxAbs) * (mid - 2);
            if (i === 0) ctx.moveTo(x, y);
            else         ctx.lineTo(x, y);
        });

        ctx.stroke();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    function setText(id, text) {
        const el = document.getElementById(id);
        if (el) el.textContent = text;
    }

    // ── WebSocket connection ──────────────────────────────────────────────────

    TelemetryWS.connect(
        applySnapshot,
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

    buildTelemetryTable();
    buildTemperatureGauges();
    buildCurrentBars();
    buildVelocitySparklines();

})();