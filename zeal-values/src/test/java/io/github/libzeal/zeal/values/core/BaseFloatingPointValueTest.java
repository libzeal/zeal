package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.values.core.BaseFloatingPointValue.FloatingPointOperations;
import io.github.libzeal.zeal.values.core.BaseNumberValue.NumberOperations;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.function.BiPredicate;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseFloatingPointValueTest {

    private static final NumberOperations<Double> OPERATIONS = new FloatingPointOperations<>(0.0, -1.0, 1.0);

    private static boolean passes(final Expression expression) {
        return expression.evaluate(defaults()).isTrue();
    }

    // -------------------------------------------------------------------------
    // isFinite
    // -------------------------------------------------------------------------

    @Test
    void givenNumber_whenIsFinite_thenPasses() {
        assertTrue(passes(new DoubleValue(1.0).isFinite()));
    }

    @ParameterizedTest
    @ValueSource(doubles = { Double.POSITIVE_INFINITY, Double.NaN })
    void givenInfinityOrNaN_whenIsFinite_thenFails(final double subject) {
        assertFalse(passes(new DoubleValue(subject).isFinite()));
    }

    // -------------------------------------------------------------------------
    // isInfinite
    // -------------------------------------------------------------------------

    @Test
    void givenInfinity_whenIsInfinite_thenPasses() {
        assertTrue(passes(new DoubleValue(Double.NEGATIVE_INFINITY).isInfinite()));
    }

    @ParameterizedTest
    @ValueSource(doubles = { 1.0, Double.NaN })
    void givenNumberOrNaN_whenIsInfinite_thenFails(final double subject) {
        assertFalse(passes(new DoubleValue(subject).isInfinite()));
    }

    // -------------------------------------------------------------------------
    // isNaN
    // -------------------------------------------------------------------------

    @Test
    void givenNaN_whenIsNaN_thenPasses() {
        assertTrue(passes(new DoubleValue(Double.NaN).isNaN()));
    }

    @Test
    void givenNumber_whenIsNaN_thenFails() {
        assertFalse(passes(new DoubleValue(1.0).isNaN()));
    }

    // -------------------------------------------------------------------------
    // appendIsEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenPredicate_whenAppendIsEqualTo_thenDecidesResult() {
        assertTrue(passes(new DoubleValue(1.0).appendIsEqualTo(9.0, 0.1, subject -> subject == 1.0)));
        assertFalse(passes(new DoubleValue(2.0).appendIsEqualTo(9.0, 0.1, subject -> subject == 1.0)));
    }

    // -------------------------------------------------------------------------
    // FloatingPointOperations
    // -------------------------------------------------------------------------

    // Results for 1.0 compared to 0.0, 1.0, and 2.0
    private static List<Boolean> compareOne(final BiPredicate<Double, Double> operation) {
        return Stream.of(0.0, 1.0, 2.0)
                .map(other -> operation.test(1.0, other))
                .toList();
    }

    @Test
    void whenEq_thenTrueIfEqual() {
        assertEquals(List.of(false, true, false), compareOne(OPERATIONS::eq));
    }

    @Test
    void whenLt_thenTrueIfLess() {
        assertEquals(List.of(false, false, true), compareOne(OPERATIONS::lt));
    }

    @Test
    void whenGt_thenTrueIfGreater() {
        assertEquals(List.of(true, false, false), compareOne(OPERATIONS::gt));
    }

    @Test
    void whenLte_thenTrueIfLessOrEqual() {
        assertEquals(List.of(false, true, true), compareOne(OPERATIONS::lte));
    }

    @Test
    void whenGte_thenTrueIfGreaterOrEqual() {
        assertEquals(List.of(true, true, false), compareOne(OPERATIONS::gte));
    }

    // -------------------------------------------------------------------------
    // isNotFinite
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotFinite_thenOppositeResult() {
        assertTrue(passes(new DoubleValue(Double.POSITIVE_INFINITY).isNotFinite()));
        assertFalse(passes(new DoubleValue(Double.MAX_VALUE).isNotFinite()));
    }

    // -------------------------------------------------------------------------
    // isNotInfinite
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotInfinite_thenOppositeResult() {
        assertTrue(passes(new DoubleValue(Double.NaN).isNotInfinite()));
        assertFalse(passes(new DoubleValue(Double.POSITIVE_INFINITY).isNotInfinite()));
    }

    // -------------------------------------------------------------------------
    // isNotNaN
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotNaN_thenOppositeResult() {
        assertTrue(passes(new DoubleValue(Double.POSITIVE_INFINITY).isNotNaN()));
        assertFalse(passes(new DoubleValue(Double.NaN).isNotNaN()));
    }

    // -------------------------------------------------------------------------
    // appendIsNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenPredicate_whenAppendIsNotEqualTo_thenDecidesResult() {
        assertFalse(passes(new DoubleValue(1.0).appendIsNotEqualTo(9.0, 0.1, subject -> subject == 1.0)));
        assertTrue(passes(new DoubleValue(2.0).appendIsNotEqualTo(9.0, 0.1, subject -> subject == 1.0)));
    }

    // -------------------------------------------------------------------------
    // isWholeNumber
    // -------------------------------------------------------------------------

    @Test
    void givenLargestNumber_whenIsWholeNumber_thenPasses() {
        assertTrue(passes(new DoubleValue(Double.MAX_VALUE).isWholeNumber()));
        assertFalse(passes(new DoubleValue(Double.MIN_VALUE).isWholeNumber()));
    }
}
