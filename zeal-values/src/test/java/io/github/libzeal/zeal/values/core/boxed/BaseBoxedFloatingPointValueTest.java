package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.values.core.boxed.BaseBoxedFloatingPointValue.FloatingPointOperations;
import io.github.libzeal.zeal.values.core.boxed.BaseBoxedNumberValue.BoxedNumberOperations;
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

class BaseBoxedFloatingPointValueTest {

    private static final BoxedNumberOperations<Double> OPERATIONS = new FloatingPointOperations<>(0.0, -1.0, 1.0);

    private static boolean passes(final Expression expression) {
        return expression.evaluate(defaults()).isTrue();
    }

    // -------------------------------------------------------------------------
    // isFinite
    // -------------------------------------------------------------------------

    @Test
    void givenNumber_whenIsFinite_thenPasses() {
        assertTrue(passes(new BoxedDoubleValue(1.0).isFinite()));
    }

    @ParameterizedTest
    @ValueSource(doubles = { Double.POSITIVE_INFINITY, Double.NaN })
    void givenInfinityOrNaN_whenIsFinite_thenFails(final double subject) {
        assertFalse(passes(new BoxedDoubleValue(subject).isFinite()));
    }

    // -------------------------------------------------------------------------
    // isInfinite
    // -------------------------------------------------------------------------

    @Test
    void givenInfinity_whenIsInfinite_thenPasses() {
        assertTrue(passes(new BoxedDoubleValue(Double.NEGATIVE_INFINITY).isInfinite()));
    }

    @ParameterizedTest
    @ValueSource(doubles = { 1.0, Double.NaN })
    void givenNumberOrNaN_whenIsInfinite_thenFails(final double subject) {
        assertFalse(passes(new BoxedDoubleValue(subject).isInfinite()));
    }

    // -------------------------------------------------------------------------
    // isNaN
    // -------------------------------------------------------------------------

    @Test
    void givenNaN_whenIsNaN_thenPasses() {
        assertTrue(passes(new BoxedDoubleValue(Double.NaN).isNaN()));
    }

    @Test
    void givenNumber_whenIsNaN_thenFails() {
        assertFalse(passes(new BoxedDoubleValue(1.0).isNaN()));
    }

    // -------------------------------------------------------------------------
    // appendIsEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenPredicate_whenAppendIsEqualTo_thenDecidesResult() {
        assertTrue(passes(new BoxedDoubleValue(1.0).appendIsEqualTo(9.0, 0.1, subject -> subject == 1.0)));
        assertFalse(passes(new BoxedDoubleValue(2.0).appendIsEqualTo(9.0, 0.1, subject -> subject == 1.0)));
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
}
