/**
 * websocket.js
 * WebSocket client for the Robot Digital Twin simulation.
 *
 * Connects to ws://localhost:8080/ws/simulation and receives
 * SimulationState JSON broadcasts from the backend on every tick.
 *
 * Public API:
 *   RobotWS.connect(onMessage, onOpen, onClose)
 *   RobotWS.disconnect()
 *   RobotWS.isConnected()
 */

const RobotWS = (() => {

    const WS_URL = 'ws://localhost:8080/ws/simulation';

    let socket       = null;
    let reconnectTimer = null;
    let shouldReconnect = true;

    const RECONNECT_DELAY_MS = 3000;

    // ── Callbacks (set by connect()) ──────────────────────────────────────────

    let onMessageCb = null;
    let onOpenCb    = null;
    let onCloseCb   = null;

    // ── Connection ────────────────────────────────────────────────────────────

    /**
     * Opens the WebSocket connection.
     *
     * @param {Function} onMessage  called with parsed SimulationState on each tick
     * @param {Function} [onOpen]   called when connection is established
     * @param {Function} [onClose]  called when connection is lost
     */
    function connect(onMessage, onOpen, onClose) {
        onMessageCb     = onMessage;
        onOpenCb        = onOpen   || (() => {});
        onCloseCb       = onClose  || (() => {});
        shouldReconnect = true;
        openSocket();
    }

    function openSocket() {
        if (socket && socket.readyState === WebSocket.OPEN) return;

        try {
            socket = new WebSocket(WS_URL);
        } catch (err) {
            console.error('WebSocket constructor failed:', err);
            scheduleReconnect();
            return;
        }

        socket.onopen = () => {
            clearTimeout(reconnectTimer);
            onOpenCb();
        };

        socket.onmessage = (event) => {
            try {
                const state = JSON.parse(event.data);
                if (onMessageCb) onMessageCb(state);
            } catch (err) {
                console.error('Failed to parse WebSocket message:', err);
            }
        };

        socket.onclose = () => {
            onCloseCb();
            if (shouldReconnect) scheduleReconnect();
        };

        socket.onerror = () => {
            // onclose fires after onerror, so reconnect is handled there
        };
    }

    function scheduleReconnect() {
        clearTimeout(reconnectTimer);
        reconnectTimer = setTimeout(() => {
            if (shouldReconnect) openSocket();
        }, RECONNECT_DELAY_MS);
    }

    /**
     * Closes the WebSocket and disables auto-reconnect.
     */
    function disconnect() {
        shouldReconnect = false;
        clearTimeout(reconnectTimer);
        if (socket) {
            socket.close();
            socket = null;
        }
    }

    /**
     * Returns true when the socket is open.
     */
    function isConnected() {
        return socket !== null && socket.readyState === WebSocket.OPEN;
    }

    return { connect, disconnect, isConnected };

})();