package com.robotdigitaltwin.repository;

import com.robotdigitaltwin.model.JointMeasurement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MeasurementStoreTest {

    private MeasurementStore store;

    @BeforeEach
    void setUp() { store = new MeasurementStore(); }

    private JointMeasurement measurement(long sessionId, int jointId, long tick) {
        return new JointMeasurement(sessionId, tick, System.currentTimeMillis(),
                jointId, "J" + jointId, 0, 0, 0, 25, 0.2, "IDLE");
    }

    @Test
    void initial_isEmpty() { assertTrue(store.isEmpty()); }

    @Test
    void save_incrementsSize() {
        store.save(measurement(1, 1, 1));
        assertEquals(1, store.size());
    }

    @Test
    void findBySessionId_returnsMatchingMeasurements() {
        store.save(measurement(1, 1, 1));
        store.save(measurement(1, 2, 1));
        store.save(measurement(2, 1, 1));
        assertEquals(2, store.findBySessionId(1).size());
    }

    @Test
    void findBySessionId_orderedByTickCount() {
        store.save(measurement(1, 1, 3));
        store.save(measurement(1, 1, 1));
        store.save(measurement(1, 1, 2));
        var list = store.findBySessionId(1);
        assertEquals(1, list.get(0).getTickCount());
        assertEquals(2, list.get(1).getTickCount());
        assertEquals(3, list.get(2).getTickCount());
    }

    @Test
    void findBySessionAndJoint_filtersCorrectly() {
        store.save(measurement(1, 1, 1));
        store.save(measurement(1, 2, 1));
        store.save(measurement(1, 1, 2));
        assertEquals(2, store.findBySessionAndJoint(1, 1).size());
    }

    @Test
    void deleteBySessionId_removesMatchingOnly() {
        store.save(measurement(1, 1, 1));
        store.save(measurement(2, 1, 1));
        store.deleteBySessionId(1);
        assertEquals(1, store.size());
        assertTrue(store.findBySessionId(1).isEmpty());
    }

    @Test
    void clear_removesAll() {
        store.save(measurement(1, 1, 1));
        store.save(measurement(2, 1, 1));
        store.clear();
        assertTrue(store.isEmpty());
    }
}