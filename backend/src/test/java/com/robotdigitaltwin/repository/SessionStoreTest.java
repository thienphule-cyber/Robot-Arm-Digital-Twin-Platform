package com.robotdigitaltwin.repository;

import com.robotdigitaltwin.model.SimulationSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SessionStoreTest {

    private SessionStore store;

    @BeforeEach
    void setUp() { store = new SessionStore(); }

    private SimulationSession session(long id, long startTime) {
        return new SimulationSession(id, startTime);
    }

    @Test
    void initial_isEmpty() { assertTrue(store.isEmpty()); }

    @Test
    void save_incrementsSize() {
        store.save(session(1, 1000));
        assertEquals(1, store.size());
    }

    @Test
    void save_updatesExistingSession() {
        SimulationSession s = session(1, 1000);
        store.save(s);
        s.setStatus("STOPPED");
        store.save(s);
        assertEquals(1, store.size());
        assertEquals("STOPPED", store.findById(1).get().getStatus());
    }

    @Test
    void findById_returnsCorrectSession() {
        store.save(session(1, 1000));
        store.save(session(2, 2000));
        assertTrue(store.findById(1).isPresent());
        assertEquals(1, store.findById(1).get().getId());
    }

    @Test
    void findById_unknownId_returnsEmpty() {
        assertTrue(store.findById(99).isEmpty());
    }

    @Test
    void findAll_orderedByStartTime() {
        store.save(session(2, 2000));
        store.save(session(1, 1000));
        store.save(session(3, 3000));
        var list = store.findAll();
        assertEquals(1, list.get(0).getId());
        assertEquals(2, list.get(1).getId());
        assertEquals(3, list.get(2).getId());
    }

    @Test
    void clear_removesAll() {
        store.save(session(1, 1000));
        store.save(session(2, 2000));
        store.clear();
        assertTrue(store.isEmpty());
    }
}