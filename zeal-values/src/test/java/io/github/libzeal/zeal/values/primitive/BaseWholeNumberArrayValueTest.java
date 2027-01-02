package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.Expression;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseWholeNumberArrayValueTest {

    private static final int[] RINGS = { 7, 3, 9 };

    private static boolean passes(final Expression expression) {
        return expression.evaluate(defaults()).isTrue();
    }

    // -------------------------------------------------------------------------
    // order
    // -------------------------------------------------------------------------

    @Test
    void whenOrder_thenComparedAsLongs() {

        // Both are the same as a double
        final long large = Long.MAX_VALUE;

        assertTrue(BaseWholeNumberArrayValue.order().compare(large - 1, large) < 0);
    }

    // -------------------------------------------------------------------------
    // sumIs
    // -------------------------------------------------------------------------

    @Test
    void givenSum_whenSumIs_thenPasses() {
        assertTrue(passes(new IntArrayValue(RINGS).sumIs(19)));
    }

    @Test
    void givenOtherSum_whenSumIs_thenFails() {
        assertFalse(passes(new IntArrayValue(RINGS).sumIs(20)));
    }

    @Test
    void givenSumThatOverflows_whenSumIs_thenFails() {
        assertFalse(passes(new LongArrayValue(new long[] { Long.MAX_VALUE, 1 }).sumIs(Long.MIN_VALUE)));
    }

    // -------------------------------------------------------------------------
    // minimumIs
    // -------------------------------------------------------------------------

    @Test
    void givenMinimum_whenMinimumIs_thenPasses() {
        assertTrue(passes(new IntArrayValue(RINGS).minimumIs(3)));
    }

    @Test
    void givenOtherMinimum_whenMinimumIs_thenFails() {
        assertFalse(passes(new IntArrayValue(RINGS).minimumIs(7)));
    }

    // -------------------------------------------------------------------------
    // maximumIs
    // -------------------------------------------------------------------------

    @Test
    void givenMaximum_whenMaximumIs_thenPasses() {
        assertTrue(passes(new IntArrayValue(RINGS).maximumIs(9)));
    }

    @Test
    void givenOtherMaximum_whenMaximumIs_thenFails() {
        assertFalse(passes(new IntArrayValue(RINGS).maximumIs(7)));
    }

    // -------------------------------------------------------------------------
    // minimumIsNot
    // -------------------------------------------------------------------------

    @Test
    void whenMinimumIsNot_thenOnlyOtherMinimumPasses() {
        assertFalse(passes(new IntArrayValue(RINGS).minimumIsNot(3)));
        assertTrue(passes(new IntArrayValue(RINGS).minimumIsNot(7)));
    }

    // -------------------------------------------------------------------------
    // maximumIsNot
    // -------------------------------------------------------------------------

    @Test
    void whenMaximumIsNot_thenOnlyOtherMaximumPasses() {
        assertFalse(passes(new IntArrayValue(RINGS).maximumIsNot(9)));
        assertTrue(passes(new IntArrayValue(RINGS).maximumIsNot(7)));
    }

    // -------------------------------------------------------------------------
    // sumIsNot
    // -------------------------------------------------------------------------

    @Test
    void whenSumIsNot_thenOnlyOtherSumPasses() {
        assertFalse(passes(new IntArrayValue(RINGS).sumIsNot(19)));
        assertTrue(passes(new IntArrayValue(RINGS).sumIsNot(20)));
    }

    @Test
    void givenSumThatOverflows_whenSumIsNot_thenPasses() {
        assertTrue(passes(new LongArrayValue(new long[] { Long.MAX_VALUE, 1 }).sumIsNot(Long.MIN_VALUE)));
    }
}
