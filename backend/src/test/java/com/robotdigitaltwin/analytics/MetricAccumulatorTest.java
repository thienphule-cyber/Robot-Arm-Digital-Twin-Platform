package com.robotdigitaltwin.analytics;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MetricAccumulatorTest {

    private static final double TOL = 1e-9;

    private MetricAccumulator acc;

    @BeforeEach
    void setUp() { acc = new MetricAccumulator(); }

    @Test
    void initial_countIsZero() { assertEquals(0, acc.getCount()); }

    @Test
    void initial_isEmpty() { assertTrue(acc.isEmpty()); }

    @Test
    void initial_minMaxAvgAreZero() {
        assertEquals(0.0, acc.getMin(), TOL);
        assertEquals(0.0, acc.getMax(), TOL);
        assertEquals(0.0, acc.getAvg(), TOL);
    }

    @Test
    void add_oneValue_minMaxAvgEqual() {
        acc.add(42.0);
        assertEquals(42.0, acc.getMin(), TOL);
        assertEquals(42.0, acc.getMax(), TOL);
        assertEquals(42.0, acc.getAvg(), TOL);
        assertEquals(1, acc.getCount());
    }

    @Test
    void add_threeValues_correctStats() {
        acc.add(10.0);
        acc.add(20.0);
        acc.add(30.0);
        assertEquals(10.0, acc.getMin(), TOL);
        assertEquals(30.0, acc.getMax(), TOL);
        assertEquals(20.0, acc.getAvg(), TOL);
        assertEquals(3, acc.getCount());
    }

    @Test
    void add_negativeValues_correctMin() {
        acc.add(-5.0);
        acc.add(10.0);
        assertEquals(-5.0, acc.getMin(), TOL);
        assertEquals(10.0, acc.getMax(), TOL);
    }

    @Test
    void add_sameValueRepeatedly_correctAvg() {
        for (int i = 0; i < 100; i++) acc.add(7.0);
        assertEquals(7.0, acc.getAvg(), TOL);
        assertEquals(100, acc.getCount());
    }

    @Test
    void reset_clearsAllValues() {
        acc.add(10.0);
        acc.add(20.0);
        acc.reset();
        assertEquals(0, acc.getCount());
        assertTrue(acc.isEmpty());
        assertEquals(0.0, acc.getAvg(), TOL);
    }

    @Test
    void add_afterReset_worksCorrectly() {
        acc.add(50.0);
        acc.reset();
        acc.add(100.0);
        assertEquals(100.0, acc.getMin(), TOL);
        assertEquals(100.0, acc.getMax(), TOL);
        assertEquals(1, acc.getCount());
    }

    @Test
    void isEmpty_afterAdd_returnsFalse() {
        acc.add(1.0);
        assertFalse(acc.isEmpty());
    }

    @Test
    void getSum_correctAfterMultipleAdds() {
        acc.add(10.0);
        acc.add(20.0);
        acc.add(30.0);
        assertEquals(60.0, acc.getSum(), TOL);
    }
}