package com.robotdigitaltwin.logging;

import com.robotdigitaltwin.model.SimulationSession;
import com.robotdigitaltwin.repository.SessionStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionManagerTest {

    private SessionManager manager;
    private SessionStore   store;

    @BeforeEach
    void setUp() {
        store   = new SessionStore();
        manager = new SessionManager(store);
    }

    @Test
    void initial_noActiveSession() {
        assertNull(manager.getCurrentSession());
        assertFalse(manager.hasActiveSession());
    }

    @Test
    void start_createsActiveSession() {
        SimulationSession s = manager.start();
        assertNotNull(s);
        assertEquals("ACTIVE", s.getStatus());
    }

    @Test
    void start_sessionSavedToStore() {
        manager.start();
        assertEquals(1, store.size());
    }

    @Test
    void start_hasActiveSession_returnsTrue() {
        manager.start();
        assertTrue(manager.hasActiveSession());
    }

    @Test
    void start_whileActive_stopsCurrentFirst() {
        SimulationSession first = manager.start();
        manager.start();
        assertEquals("STOPPED", first.getStatus());
    }

    @Test
    void stop_setsStatusToStopped() {
        manager.start();
        SimulationSession s = manager.stop();
        assertNotNull(s);
        assertEquals("STOPPED", s.getStatus());
    }

    @Test
    void stop_setsEndTime() {
        manager.start();
        SimulationSession s = manager.stop();
        assertTrue(s.getEndTimeMs() > 0);
    }

    @Test
    void stop_withNoSession_returnsNull() {
        assertNull(manager.stop());
    }

    @Test
    void reset_clearsCurrentSession() {
        manager.start();
        manager.reset();
        assertNull(manager.getCurrentSession());
        assertFalse(manager.hasActiveSession());
    }

    @Test
    void reset_setsStatusToReset() {
        SimulationSession s = manager.start();
        manager.reset();
        assertEquals("RESET", s.getStatus());
    }

    @Test
    void start_assignsUniqueIds() {
        SimulationSession s1 = manager.start();
        manager.stop();
        SimulationSession s2 = manager.start();
        assertNotEquals(s1.getId(), s2.getId());
    }
}