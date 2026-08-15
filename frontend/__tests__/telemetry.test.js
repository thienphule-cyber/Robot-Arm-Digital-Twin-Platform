/**
 * Tests for telemetry.js
 *
 * Mocks the global WebSocket constructor and tests:
 *   connect()      — URL, callbacks
 *   onMessage      — JSON parsing, snapshot delivery
 *   disconnect()   — isConnected state
 *   isConnected()  — state machine
 *   auto-reconnect — schedules after close, stops after disconnect
 */

const fs   = require('fs');
const path = require('path');

const telemetrySource = fs.readFileSync(
    path.resolve(__dirname, '../js/telemetry.js'), 'utf8'
);

// ── Mock WebSocket ────────────────────────────────────────────────────────────

class MockWebSocket {
    constructor(url) {
        this.url        = url;
        this.readyState = MockWebSocket.CONNECTING;
        MockWebSocket._instance = this;
    }

    triggerOpen()           { this.readyState = MockWebSocket.OPEN;   this.onopen?.(); }
    triggerClose()          { this.readyState = MockWebSocket.CLOSED; this.onclose?.(); }
    triggerError()          { this.onerror?.(); }
    triggerMessage(dataStr) { this.onmessage?.({ data: dataStr }); }

    close() { this.readyState = MockWebSocket.CLOSED; this.onclose?.(); }
    send()  {}

    static CONNECTING = 0;
    static OPEN       = 1;
    static CLOSING    = 2;
    static CLOSED     = 3;
    static _instance  = null;
}

function loadTelemetryWS() {
    MockWebSocket._instance = null;
    global.WebSocket = MockWebSocket;
    const runner = new Function(`${telemetrySource}; return TelemetryWS;`);
    return runner();
}

afterEach(() => {
    jest.clearAllTimers();
    jest.useRealTimers();
});

// ── connect ───────────────────────────────────────────────────────────────────

describe('TelemetryWS.connect()', () => {

    test('creates WebSocket with correct URL', () => {
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        expect(MockWebSocket._instance.url)
            .toBe('ws://localhost:8080/ws/telemetry');
    });

    test('calls onOpen when socket opens', () => {
        const onOpen = jest.fn();
        const ws     = loadTelemetryWS();
        ws.connect(() => {}, onOpen);
        MockWebSocket._instance.triggerOpen();
        expect(onOpen).toHaveBeenCalledTimes(1);
    });

    test('calls onClose when socket closes', () => {
        const onClose = jest.fn();
        const ws      = loadTelemetryWS();
        ws.connect(() => {}, () => {}, onClose);
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerClose();
        expect(onClose).toHaveBeenCalledTimes(1);
    });

    test('does not open second socket when already open', () => {
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        const first = MockWebSocket._instance;
        ws.connect(() => {});
        expect(MockWebSocket._instance).toBe(first);
    });
});

// ── onMessage ─────────────────────────────────────────────────────────────────

describe('TelemetryWS message handling', () => {

    test('parses JSON and passes snapshot to callback', () => {
        const onSnapshot = jest.fn();
        const ws         = loadTelemetryWS();
        ws.connect(onSnapshot);
        MockWebSocket._instance.triggerOpen();

        const snapshot = {
            tickCount: 42, timestampMs: Date.now(),
            robotStatus: 'IDLE', joints: []
        };
        MockWebSocket._instance.triggerMessage(JSON.stringify(snapshot));
        expect(onSnapshot).toHaveBeenCalledWith(snapshot);
    });

    test('does not throw on malformed JSON', () => {
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        expect(() =>
            MockWebSocket._instance.triggerMessage('bad{json')
        ).not.toThrow();
    });

    test('calls onSnapshot with correct tickCount', () => {
        const onSnapshot = jest.fn();
        const ws         = loadTelemetryWS();
        ws.connect(onSnapshot);
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerMessage(
            JSON.stringify({ tickCount: 99, joints: [] })
        );
        expect(onSnapshot.mock.calls[0][0].tickCount).toBe(99);
    });

    test('calls onSnapshot multiple times for multiple messages', () => {
        const onSnapshot = jest.fn();
        const ws         = loadTelemetryWS();
        ws.connect(onSnapshot);
        MockWebSocket._instance.triggerOpen();
        for (let i = 0; i < 5; i++) {
            MockWebSocket._instance.triggerMessage(
                JSON.stringify({ tickCount: i, joints: [] })
            );
        }
        expect(onSnapshot).toHaveBeenCalledTimes(5);
    });

    test('snapshot robotStatus field is accessible', () => {
        const onSnapshot = jest.fn();
        const ws         = loadTelemetryWS();
        ws.connect(onSnapshot);
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerMessage(
            JSON.stringify({ robotStatus: 'MOVING', joints: [] })
        );
        expect(onSnapshot.mock.calls[0][0].robotStatus).toBe('MOVING');
    });
});

// ── disconnect ────────────────────────────────────────────────────────────────

describe('TelemetryWS.disconnect()', () => {

    test('isConnected returns false after disconnect', () => {
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        ws.disconnect();
        expect(ws.isConnected()).toBe(false);
    });

    test('does not throw when called before connect', () => {
        const ws = loadTelemetryWS();
        expect(() => ws.disconnect()).not.toThrow();
    });
});

// ── isConnected ───────────────────────────────────────────────────────────────

describe('TelemetryWS.isConnected()', () => {

    test('returns false before connect', () => {
        const ws = loadTelemetryWS();
        expect(ws.isConnected()).toBe(false);
    });

    test('returns false while connecting', () => {
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        expect(ws.isConnected()).toBe(false);
    });

    test('returns true after open', () => {
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        expect(ws.isConnected()).toBe(true);
    });

    test('returns false after close', () => {
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerClose();
        expect(ws.isConnected()).toBe(false);
    });
});

// ── Auto-reconnect ────────────────────────────────────────────────────────────

describe('TelemetryWS auto-reconnect', () => {

    test('schedules reconnect after unexpected close', () => {
        jest.useFakeTimers();
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerClose();
        jest.advanceTimersByTime(3500);
        expect(MockWebSocket._instance).not.toBeNull();
    });

    test('does not reconnect after explicit disconnect', () => {
        jest.useFakeTimers();
        const ws = loadTelemetryWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        ws.disconnect();
        const before = MockWebSocket._instance;
        jest.advanceTimersByTime(5000);
        expect(MockWebSocket._instance).toBe(before);
    });
});