/**
 * telemetry.js
 * WebSocket client for the /ws/telemetry endpoint.
 *
 * Receives TelemetrySnapshot JSON broadcasts from the backend on every tick.
 *
 * Public API:
 *   TelemetryWS.connect(onSnapshot, onOpen, onClose)
 *   TelemetryWS.disconnect()
 *   TelemetryWS.isConnected()
 */

const TelemetryWS = (() => {

    const WS_URL            = 'ws://localhost:8080/ws/telemetry';
    const RECONNECT_DELAY_MS = 3000;

    let socket          = null;
    let reconnectTimer  = null;
    let shouldReconnect = true;

    let onSnapshotCb = null;
    let onOpenCb     = null;
    let onCloseCb    = null;

    // ── Connection ────────────────────────────────────────────────────────────

    /**
     * Opens the WebSocket connection to the telemetry endpoint.
     *
     * @param {Function} onSnapshot  called with parsed TelemetrySnapshot each tick
     * @param {Function} [onOpen]    called when connection is established
     * @param {Function} [onClose]   called when connection is lost
     */
    function connect(onSnapshot, onOpen, onClose) {
        onSnapshotCb    = onSnapshot;
        onOpenCb        = onOpen  || (() => {});
        onCloseCb       = onClose || (() => {});
        shouldReconnect = true;
        openSocket();
    }

    function openSocket() {
        if (socket && socket.readyState === WebSocket.OPEN) return;

        try {
            socket = new WebSocket(WS_URL);
        } catch (err) {
            console.error('TelemetryWS constructor failed:', err);
            scheduleReconnect();
            return;
        }

        socket.onopen = () => {
            clearTimeout(reconnectTimer);
            onOpenCb();
        };

        socket.onmessage = (event) => {
            try {
                const snapshot = JSON.parse(event.data);
                if (onSnapshotCb) onSnapshotCb(snapshot);
            } catch (err) {
                console.error('TelemetryWS parse error:', err);
            }
        };

        socket.onclose = () => {
            onCloseCb();
            if (shouldReconnect) scheduleReconnect();
        };

        socket.onerror = () => {};
    }

    function scheduleReconnect() {
        clearTimeout(reconnectTimer);
        reconnectTimer = setTimeout(() => {
            if (shouldReconnect) openSocket();
        }, RECONNECT_DELAY_MS);
    }

    /**
     * Closes the connection and disables auto-reconnect.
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