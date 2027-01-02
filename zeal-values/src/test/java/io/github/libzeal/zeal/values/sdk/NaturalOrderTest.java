package io.github.libzeal.zeal.values.sdk;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NaturalOrderTest {

    private static final NaturalOrder<Integer> ORDER = new NaturalOrder<>();

    // -------------------------------------------------------------------------
    // lt
    // -------------------------------------------------------------------------

    @Test
    void whenLt_thenTrueIfLess() {
        assertTrue(ORDER.lt(1, 2));
        assertFalse(ORDER.lt(2, 2));
        assertFalse(ORDER.lt(3, 2));
    }

    // -------------------------------------------------------------------------
    // lte
    // -------------------------------------------------------------------------

    @Test
    void whenLte_thenTrueIfLessOrEqual() {
        assertTrue(ORDER.lte(1, 2));
        assertTrue(ORDER.lte(2, 2));
        assertFalse(ORDER.lte(3, 2));
    }
}
