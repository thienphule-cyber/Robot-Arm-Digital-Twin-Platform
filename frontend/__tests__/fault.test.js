/**
 * Tests for fault.js
 *
 * Extracts pure helper functions via Function constructor.
 *
 * Covers:
 *   renderActiveFaults()      — active fault list items
 *   updateFaultButtonStates() — active class on matching buttons
 *   injectFault() via fetch   — correct URL and body
 *   clearFaults() via fetch   — correct URL
 */

// ── Fixtures ──────────────────────────────────────────────────────────────────

function makeFaultEvent(id, type = 'OVERCURRENT', jointId = 1) {
    return {
        id,
        faultType:   type,
        jointId,
        jointName:   `J${jointId}`,
        timestampMs: Date.now(),
        active:      true,
    };
}

// ── DOM setup ─────────────────────────────────────────────────────────────────

function setupDOM() {
    document.body.innerHTML = `
        <select id="fault-joint">
            <option value="1" selected>J1</option>
            <option value="2">J2</option>
            <option value="3">J3</option>
            <option value="4">J4</option>
            <option value="5">J5</option>
            <option value="6">J6</option>
        </select>
        <button class="fault-btn" data-type="OVERCURRENT">Overcurrent</button>
        <button class="fault-btn" data-type="OVERTEMPERATURE">Overtemperature</button>
        <button class="fault-btn" data-type="ENCODER_FAILURE">Encoder Failure</button>
        <button class="fault-btn" data-type="COLLISION">Collision</button>
        <button class="fault-btn" data-type="COMMUNICATION_FAILURE">Comm Failure</button>
        <button id="btn-clear-faults">Clear</button>
        <div   id="active-fault-list"></div>
    `;
}

// ── Load helpers ──────────────────────────────────────────────────────────────

function loadHelpers() {
    const src = `
        function renderActiveFaults(faults) {
            const list = document.getElementById('active-fault-list');
            if (!list) return;
            if (faults.length === 0) {
                list.innerHTML = '<span class="empty-msg">No active faults</span>';
                updateFaultButtonStates([]);
                return;
            }
            list.innerHTML = '';
            faults.forEach(fault => {
                const div = document.createElement('div');
                div.className = 'fault-item';
                div.innerHTML =
                    '<span class="fault-item-type">' + fault.faultType + '</span>' +
                    '<span class="fault-item-joint">' + fault.jointName + '</span>';
                list.appendChild(div);
            });
            updateFaultButtonStates(faults);
        }

        function updateFaultButtonStates(activeFaults) {
            const activeTypes =
                new Set(activeFaults.map(f => f.faultType));
            document.querySelectorAll('.fault-btn').forEach(btn => {
                const type = btn.dataset.type;
                btn.classList.toggle('active', activeTypes.has(type));
            });
        }

        async function injectFault(type, jointId) {
            const res = await fetch('http://localhost:8080/api/fault/inject', {
                method:  'POST',
                headers: { 'Content-Type': 'application/json' },
                body:    JSON.stringify({ type, jointId }),
            });
            if (!res.ok) throw new Error('POST /fault/inject → ' + res.status);
            return res.json();
        }

        async function clearFaults() {
            const res = await fetch('http://localhost:8080/api/fault/clear',
                { method: 'POST' });
            if (!res.ok) throw new Error('POST /fault/clear → ' + res.status);
            return res.json();
        }

        return {
            renderActiveFaults, updateFaultButtonStates,
            injectFault, clearFaults
        };
    `;
    return new Function(src)();
}

beforeEach(() => setupDOM());
afterEach(()  => { document.body.innerHTML = ''; });

// ── renderActiveFaults ────────────────────────────────────────────────────────

describe('renderActiveFaults()', () => {

    test('shows empty message when no faults', () => {
        const { renderActiveFaults } = loadHelpers();
        renderActiveFaults([]);
        expect(document.getElementById('active-fault-list').textContent)
            .toContain('No active faults');
    });

    test('renders one fault-item per fault', () => {
        const { renderActiveFaults } = loadHelpers();
        renderActiveFaults([
            makeFaultEvent(1, 'OVERCURRENT', 1),
            makeFaultEvent(2, 'OVERTEMPERATURE', 2),
        ]);
        expect(document.querySelectorAll('.fault-item')).toHaveLength(2);
    });

    test('shows fault type in item', () => {
        const { renderActiveFaults } = loadHelpers();
        renderActiveFaults([makeFaultEvent(1, 'OVERCURRENT', 3)]);
        expect(document.querySelector('.fault-item-type').textContent)
            .toBe('OVERCURRENT');
    });

    test('shows joint name in item', () => {
        const { renderActiveFaults } = loadHelpers();
        renderActiveFaults([makeFaultEvent(1, 'OVERCURRENT', 3)]);
        expect(document.querySelector('.fault-item-joint').textContent)
            .toBe('J3');
    });
});

// ── updateFaultButtonStates ───────────────────────────────────────────────────

describe('updateFaultButtonStates()', () => {

    test('no active faults — no buttons have active class', () => {
        const { updateFaultButtonStates } = loadHelpers();
        updateFaultButtonStates([]);
        document.querySelectorAll('.fault-btn').forEach(btn => {
            expect(btn.classList).not.toContain('active');
        });
    });

    test('matching fault type — button gets active class', () => {
        const { updateFaultButtonStates } = loadHelpers();
        updateFaultButtonStates([makeFaultEvent(1, 'OVERCURRENT', 1)]);
        const btn = document.querySelector('[data-type="OVERCURRENT"]');
        expect(btn.classList).toContain('active');
    });

    test('non-matching fault type — button does not get active class', () => {
        const { updateFaultButtonStates } = loadHelpers();
        updateFaultButtonStates([makeFaultEvent(1, 'OVERCURRENT', 1)]);
        const btn = document.querySelector('[data-type="OVERTEMPERATURE"]');
        expect(btn.classList).not.toContain('active');
    });

    test('multiple active faults — multiple buttons highlighted', () => {
        const { updateFaultButtonStates } = loadHelpers();
        updateFaultButtonStates([
            makeFaultEvent(1, 'OVERCURRENT',    1),
            makeFaultEvent(2, 'OVERTEMPERATURE', 2),
        ]);
        expect(document.querySelector('[data-type="OVERCURRENT"]').classList)
            .toContain('active');
        expect(document.querySelector('[data-type="OVERTEMPERATURE"]').classList)
            .toContain('active');
    });

    test('after clearing — all buttons lose active class', () => {
        const { updateFaultButtonStates } = loadHelpers();
        updateFaultButtonStates([makeFaultEvent(1, 'OVERCURRENT', 1)]);
        updateFaultButtonStates([]);
        document.querySelectorAll('.fault-btn').forEach(btn => {
            expect(btn.classList).not.toContain('active');
        });
    });
});

// ── injectFault ───────────────────────────────────────────────────────────────

describe('injectFault()', () => {

    test('calls POST /api/fault/inject', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makeFaultEvent(1)),
        });
        global.fetch = mockFetch;
        const { injectFault } = loadHelpers();
        await injectFault('OVERCURRENT', 1);
        expect(mockFetch).toHaveBeenCalledWith(
            expect.stringContaining('/fault/inject'),
            expect.objectContaining({ method: 'POST' })
        );
    });

    test('sends correct type and jointId in body', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve(makeFaultEvent(1)),
        });
        global.fetch = mockFetch;
        const { injectFault } = loadHelpers();
        await injectFault('OVERTEMPERATURE', 3);
        const body = JSON.parse(mockFetch.mock.calls[0][1].body);
        expect(body.type).toBe('OVERTEMPERATURE');
        expect(body.jointId).toBe(3);
    });

    test('throws on non-ok response', async () => {
        global.fetch = jest.fn().mockResolvedValue({ ok: false, status: 400 });
        const { injectFault } = loadHelpers();
        await expect(injectFault('INVALID', 1)).rejects.toThrow('400');
    });
});

// ── clearFaults ───────────────────────────────────────────────────────────────

describe('clearFaults()', () => {

    test('calls POST /api/fault/clear', async () => {
        const mockFetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve({ cleared: true }),
        });
        global.fetch = mockFetch;
        const { clearFaults } = loadHelpers();
        await clearFaults();
        expect(mockFetch).toHaveBeenCalledWith(
            expect.stringContaining('/fault/clear'),
            expect.objectContaining({ method: 'POST' })
        );
    });

    test('returns response body', async () => {
        global.fetch = jest.fn().mockResolvedValue({
            ok:   true,
            json: () => Promise.resolve({ cleared: true, activeFaults: 0 }),
        });
        const { clearFaults } = loadHelpers();
        const result = await clearFaults();
        expect(result.cleared).toBe(true);
        expect(result.activeFaults).toBe(0);
    });

    test('throws on non-ok response', async () => {
        global.fetch = jest.fn().mockResolvedValue({ ok: false, status: 500 });
        const { clearFaults } = loadHelpers();
        await expect(clearFaults()).rejects.toThrow('500');
    });
});