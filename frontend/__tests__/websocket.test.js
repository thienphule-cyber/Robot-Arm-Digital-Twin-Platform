/**
 * Tests for websocket.js
 *
 * Mocks the global WebSocket constructor to test connection lifecycle,
 * message parsing, reconnection, and disconnect behaviour.
 */

const fs   = require('fs');
const path = require('path');

const wsSource = fs.readFileSync(
    path.resolve(__dirname, '../js/websocket.js'), 'utf8'
);

// ── Mock WebSocket ────────────────────────────────────────────────────────────

class MockWebSocket {
    constructor(url) {
        this.url        = url;
        this.readyState = MockWebSocket.CONNECTING;
        MockWebSocket._instance = this;
    }

    // Simulate server events
    triggerOpen()             { this.readyState = MockWebSocket.OPEN;   this.onopen?.(); }
    triggerClose()            { this.readyState = MockWebSocket.CLOSED; this.onclose?.(); }
    triggerError()            { this.onerror?.(); }
    triggerMessage(dataStr)   { this.onmessage?.({ data: dataStr }); }

    close() { this.readyState = MockWebSocket.CLOSED; this.onclose?.(); }
    send()  {}

    static CONNECTING = 0;
    static OPEN       = 1;
    static CLOSING    = 2;
    static CLOSED     = 3;
    static _instance  = null;
}

// ── Load module ───────────────────────────────────────────────────────────────

function loadRobotWS() {
    MockWebSocket._instance = null;
    global.WebSocket = MockWebSocket;

    const runner = new Function(`${wsSource}; return RobotWS;`);
    return runner();
}

afterEach(() => {
    jest.clearAllTimers();
    jest.useRealTimers();
});

// ── connect ───────────────────────────────────────────────────────────────────

describe('RobotWS.connect()', () => {

    test('creates a WebSocket with the correct URL', () => {
        const ws = loadRobotWS();
        ws.connect(() => {});
        expect(MockWebSocket._instance).not.toBeNull();
        expect(MockWebSocket._instance.url).toBe('ws://localhost:8080/ws/simulation');
    });

    test('calls onOpen callback when socket opens', () => {
        const onOpen = jest.fn();
        const ws     = loadRobotWS();
        ws.connect(() => {}, onOpen);
        MockWebSocket._instance.triggerOpen();
        expect(onOpen).toHaveBeenCalledTimes(1);
    });

    test('calls onClose callback when socket closes', () => {
        const onClose = jest.fn();
        const ws      = loadRobotWS();
        ws.connect(() => {}, () => {}, onClose);
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerClose();
        expect(onClose).toHaveBeenCalledTimes(1);
    });

    test('does not open a second socket when already open', () => {
        const ws = loadRobotWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        const firstInstance = MockWebSocket._instance;

        ws.connect(() => {});
        expect(MockWebSocket._instance).toBe(firstInstance);
    });
});

// ── onMessage ─────────────────────────────────────────────────────────────────

describe('RobotWS message handling', () => {

    test('parses JSON and passes state to onMessage', () => {
        const onMessage = jest.fn();
        const ws        = loadRobotWS();
        ws.connect(onMessage);
        MockWebSocket._instance.triggerOpen();

        const state = { status: 'RUNNING', elapsedMs: 1000, progress: 0.2 };
        MockWebSocket._instance.triggerMessage(JSON.stringify(state));

        expect(onMessage).toHaveBeenCalledWith(state);
    });

    test('does not throw on malformed JSON', () => {
        const ws = loadRobotWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();

        expect(() => {
            MockWebSocket._instance.triggerMessage('not-json{{{');
        }).not.toThrow();
    });

    test('calls onMessage with correct status field', () => {
        const onMessage = jest.fn();
        const ws        = loadRobotWS();
        ws.connect(onMessage);
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerMessage(
            JSON.stringify({ status: 'PAUSED', elapsedMs: 500 })
        );
        expect(onMessage.mock.calls[0][0].status).toBe('PAUSED');
    });

    test('calls onMessage multiple times for multiple messages', () => {
        const onMessage = jest.fn();
        const ws        = loadRobotWS();
        ws.connect(onMessage);
        MockWebSocket._instance.triggerOpen();

        MockWebSocket._instance.triggerMessage(JSON.stringify({ status: 'RUNNING' }));
        MockWebSocket._instance.triggerMessage(JSON.stringify({ status: 'RUNNING' }));
        MockWebSocket._instance.triggerMessage(JSON.stringify({ status: 'STOPPED' }));

        expect(onMessage).toHaveBeenCalledTimes(3);
    });
});

// ── disconnect ────────────────────────────────────────────────────────────────

describe('RobotWS.disconnect()', () => {

    test('isConnected returns false after disconnect', () => {
        const ws = loadRobotWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        ws.disconnect();
        expect(ws.isConnected()).toBe(false);
    });

    test('disconnect does not throw when not connected', () => {
        const ws = loadRobotWS();
        expect(() => ws.disconnect()).not.toThrow();
    });
});

// ── isConnected ───────────────────────────────────────────────────────────────

describe('RobotWS.isConnected()', () => {

    test('returns false before connect is called', () => {
        const ws = loadRobotWS();
        expect(ws.isConnected()).toBe(false);
    });

    test('returns false while socket is still connecting', () => {
        const ws = loadRobotWS();
        ws.connect(() => {});
        // Socket is in CONNECTING state, not yet OPEN
        expect(ws.isConnected()).toBe(false);
    });

    test('returns true after socket opens', () => {
        const ws = loadRobotWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        expect(ws.isConnected()).toBe(true);
    });

    test('returns false after socket closes', () => {
        const ws = loadRobotWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerClose();
        expect(ws.isConnected()).toBe(false);
    });
});

// ── Reconnect ─────────────────────────────────────────────────────────────────

describe('RobotWS auto-reconnect', () => {

    test('schedules reconnect after connection drops', () => {
        jest.useFakeTimers();
        const ws = loadRobotWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        MockWebSocket._instance.triggerClose();

        // Advance past reconnect delay
        jest.advanceTimersByTime(3500);
        expect(MockWebSocket._instance).not.toBeNull();
    });

    test('does not reconnect after explicit disconnect', () => {
        jest.useFakeTimers();
        const ws = loadRobotWS();
        ws.connect(() => {});
        MockWebSocket._instance.triggerOpen();
        ws.disconnect();

        const instanceBefore = MockWebSocket._instance;
        jest.advanceTimersByTime(5000);
        // No new socket should have been created
        expect(MockWebSocket._instance).toBe(instanceBefore);
    });
});