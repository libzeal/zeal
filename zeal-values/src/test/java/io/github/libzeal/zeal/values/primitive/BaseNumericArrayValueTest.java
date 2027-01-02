package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.Expression;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseNumericArrayValueTest {

    private static final int[] RINGS = { 7, 3, 9 };

    private static boolean passes(final Expression expression) {
        return expression.evaluate(defaults()).isTrue();
    }

    // -------------------------------------------------------------------------
    // isAscending
    // -------------------------------------------------------------------------

    @Test
    void givenAscending_whenIsAscending_thenPasses() {
        assertTrue(passes(new IntArrayValue(new int[] { 3, 7, 9 }).isAscending()));
    }

    @Test
    void givenOutOfOrder_whenIsAscending_thenFails() {
        assertFalse(passes(new IntArrayValue(RINGS).isAscending()));
    }

    // -------------------------------------------------------------------------
    // isDescending
    // -------------------------------------------------------------------------

    @Test
    void givenDescending_whenIsDescending_thenPasses() {
        assertTrue(passes(new IntArrayValue(new int[] { 9, 7, 3 }).isDescending()));
    }

    @Test
    void givenOutOfOrder_whenIsDescending_thenFails() {
        assertFalse(passes(new IntArrayValue(RINGS).isDescending()));
    }

    // -------------------------------------------------------------------------
    // minimumIs
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingMinimum_whenMinimumIs_thenPasses() {
        assertTrue(passes(new IntArrayValue(RINGS).minimumIs("three", element -> element == 3)));
    }

    @Test
    void givenOtherMinimum_whenMinimumIs_thenFails() {
        assertFalse(passes(new IntArrayValue(RINGS).minimumIs("seven", element -> element == 7)));
    }

    @Test
    void givenEmptyArray_whenMinimumIs_thenFails() {
        assertFalse(passes(new IntArrayValue(new int[] { }).minimumIs("any", element -> true)));
    }

    // -------------------------------------------------------------------------
    // maximumIs
    // -------------------------------------------------------------------------

    @Test
    void givenMatchingMaximum_whenMaximumIs_thenPasses() {
        assertTrue(passes(new IntArrayValue(RINGS).maximumIs("nine", element -> element == 9)));
    }

    @Test
    void givenOtherMaximum_whenMaximumIs_thenFails() {
        assertFalse(passes(new IntArrayValue(RINGS).maximumIs("seven", element -> element == 7)));
    }

    @Test
    void givenEmptyArray_whenMaximumIs_thenFails() {
        assertFalse(passes(new IntArrayValue(new int[] { }).maximumIs("any", element -> true)));
    }

    // -------------------------------------------------------------------------
    // isNotAscending
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotAscending_thenOnlyOutOfOrderPasses() {
        assertFalse(passes(new IntArrayValue(new int[] { 3, 7, 9 }).isNotAscending()));
        assertTrue(passes(new IntArrayValue(RINGS).isNotAscending()));
    }

    // -------------------------------------------------------------------------
    // isNotDescending
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotDescending_thenOnlyOutOfOrderPasses() {
        assertFalse(passes(new IntArrayValue(new int[] { 9, 7, 3 }).isNotDescending()));
        assertTrue(passes(new IntArrayValue(RINGS).isNotDescending()));
    }

    // -------------------------------------------------------------------------
    // minimumIsNot
    // -------------------------------------------------------------------------

    @Test
    void whenMinimumIsNot_thenOnlyOtherMinimumPasses() {
        assertFalse(passes(new IntArrayValue(RINGS).minimumIsNot("3", element -> element == 3)));
        assertTrue(passes(new IntArrayValue(RINGS).minimumIsNot("7", element -> element == 7)));
    }

    @Test
    void givenEmptyArray_whenMinimumIsNot_thenPasses() {
        assertTrue(passes(new IntArrayValue(new int[] { }).minimumIsNot("any", element -> true)));
    }

    // -------------------------------------------------------------------------
    // maximumIsNot
    // -------------------------------------------------------------------------

    @Test
    void whenMaximumIsNot_thenOnlyOtherMaximumPasses() {
        assertFalse(passes(new IntArrayValue(RINGS).maximumIsNot("9", element -> element == 9)));
        assertTrue(passes(new IntArrayValue(RINGS).maximumIsNot("7", element -> element == 7)));
    }

    @Test
    void givenEmptyArray_whenMaximumIsNot_thenPasses() {
        assertTrue(passes(new IntArrayValue(new int[] { }).maximumIsNot("any", element -> true)));
    }
}
