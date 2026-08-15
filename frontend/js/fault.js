/**
 * fault.js
 * Fault injection UI for Phase 6.
 *
 * Responsibilities:
 *   - Handle fault type button clicks
 *   - Send POST /api/fault/inject with selected type and joint
 *   - Render active fault list
 *   - Handle Clear All Faults button
 *   - Poll GET /api/fault/active every 500ms
 */

(() => {

    const API_BASE = 'http://localhost:8080/api';
    const POLL_MS  = 500;

    // ── DOM refs ──────────────────────────────────────────────────────────────

    const faultJointSelect  = document.getElementById('fault-joint');
    const faultButtons      = document.querySelectorAll('.fault-btn');
    const btnClearFaults    = document.getElementById('btn-clear-faults');
    const activeFaultList   = document.getElementById('active-fault-list');

    // ── API helpers ───────────────────────────────────────────────────────────

    async function injectFault(type, jointId) {
        const res = await fetch(`${API_BASE}/fault/inject`, {
            method:  'POST',
            headers: { 'Content-Type': 'application/json' },
            body:    JSON.stringify({ type, jointId }),
        });
        if (!res.ok) throw new Error(`POST /fault/inject → ${res.status}`);
        return res.json();
    }

    async function clearFaults() {
        const res = await fetch(`${API_BASE}/fault/clear`, { method: 'POST' });
        if (!res.ok) throw new Error(`POST /fault/clear → ${res.status}`);
        return res.json();
    }

    async function fetchActiveFaults() {
        const res = await fetch(`${API_BASE}/fault/active`);
        if (!res.ok) throw new Error(`GET /fault/active → ${res.status}`);
        return res.json();
    }

    // ── Rendering ─────────────────────────────────────────────────────────────

    function renderActiveFaults(faults) {
        if (!activeFaultList) return;
        if (faults.length === 0) {
            activeFaultList.innerHTML =
                '<span class="empty-msg">No active faults</span>';
            updateFaultButtonStates([]);
            return;
        }
        activeFaultList.innerHTML = '';
        faults.forEach(fault => {
            const div = document.createElement('div');
            div.className = 'fault-item';
            div.innerHTML = `
                <span class="fault-item-type">${fault.faultType}</span>
                <span class="fault-item-joint">${fault.jointName}</span>
            `;
            activeFaultList.appendChild(div);
        });
        updateFaultButtonStates(faults);
    }

    /**
     * Highlights fault buttons that have active faults.
     *
     * @param {Object[]} activeFaults
     */
    function updateFaultButtonStates(activeFaults) {
        const activeTypes = new Set(activeFaults.map(f => f.faultType));
        faultButtons.forEach(btn => {
            const type = btn.dataset.type;
            btn.classList.toggle('active', activeTypes.has(type));
        });
    }

    // ── Polling ───────────────────────────────────────────────────────────────

    async function pollActiveFaults() {
        try {
            const faults = await fetchActiveFaults();
            renderActiveFaults(faults);
        } catch (err) {
            console.error('Fault poll failed:', err);
        }
    }

    setInterval(pollActiveFaults, POLL_MS);
    pollActiveFaults();

    // ── Button handlers ───────────────────────────────────────────────────────

    faultButtons.forEach(btn => {
        btn.addEventListener('click', async () => {
            const type    = btn.dataset.type;
            const jointId = parseInt(faultJointSelect.value, 10);

            try {
                await injectFault(type, jointId);
                await pollActiveFaults();

                // Trigger safety panel refresh immediately
                if (typeof Safety !== 'undefined') {
                    await Safety.refresh();
                }
            } catch (err) {
                console.error('Fault injection failed:', err);
            }
        });
    });

    if (btnClearFaults) {
        btnClearFaults.addEventListener('click', async () => {
            try {
                await clearFaults();
                await pollActiveFaults();

                if (typeof Safety !== 'undefined') {
                    await Safety.refresh();
                }
            } catch (err) {
                console.error('Clear faults failed:', err);
            }
        });
    }

})();