package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.core.BaseFloatingPointValue.FloatingPointOperations;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.values.core.test.ConditionAssertions.assertFails;
import static org.junit.jupiter.api.Assertions.assertEquals;

class NumberConditionsTest {

    private static final NumberConditions<Double> CONDITIONS =
            new NumberConditions<>(new FloatingPointOperations<>(0.0, -2.0, 2.0));

    // The subjects from -2 through 2 that pass
    private static List<Double> passing(final Condition<Double> condition) {
        return Stream.of(-2.0, -1.0, 0.0, 1.0, 2.0)
                .filter(subject -> condition.bind(subject).evaluate(defaults()).isTrue())
                .toList();
    }

    private static void assertCannotCompareToNull(final Condition<Double> condition, final String name) {
        assertFails(condition, 1.0, name, "Cannot compare to (null)");
    }

    // -------------------------------------------------------------------------
    // isMaxValue
    // -------------------------------------------------------------------------

    @Test
    void whenIsMaxValue_thenOnlyMaximumPasses() {
        assertEquals(List.of(2.0), passing(CONDITIONS.isMaxValue()));
    }

    // -------------------------------------------------------------------------
    // isMinValue
    // -------------------------------------------------------------------------

    @Test
    void whenIsMinValue_thenOnlyMinimumPasses() {
        assertEquals(List.of(-2.0), passing(CONDITIONS.isMinValue()));
    }

    // -------------------------------------------------------------------------
    // isZero
    // -------------------------------------------------------------------------

    @Test
    void whenIsZero_thenOnlyZeroPasses() {
        assertEquals(List.of(0.0), passing(CONDITIONS.isZero()));
    }

    // -------------------------------------------------------------------------
    // isNotZero
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotZero_thenAllButZeroPass() {
        assertEquals(List.of(-2.0, -1.0, 1.0, 2.0), passing(CONDITIONS.isNotZero()));
    }

    // -------------------------------------------------------------------------
    // isPositive
    // -------------------------------------------------------------------------

    @Test
    void whenIsPositive_thenAboveZeroPass() {
        assertEquals(List.of(1.0, 2.0), passing(CONDITIONS.isPositive()));
    }

    // -------------------------------------------------------------------------
    // isNotPositive
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotPositive_thenZeroAndBelowPass() {
        assertEquals(List.of(-2.0, -1.0, 0.0), passing(CONDITIONS.isNotPositive()));
    }

    // -------------------------------------------------------------------------
    // isNegative
    // -------------------------------------------------------------------------

    @Test
    void whenIsNegative_thenBelowZeroPass() {
        assertEquals(List.of(-2.0, -1.0), passing(CONDITIONS.isNegative()));
    }

    // -------------------------------------------------------------------------
    // isNotNegative
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotNegative_thenZeroAndAbovePass() {
        assertEquals(List.of(0.0, 1.0, 2.0), passing(CONDITIONS.isNotNegative()));
    }

    // -------------------------------------------------------------------------
    // isLessThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsLessThan_thenBelowValuePass() {
        assertEquals(List.of(-2.0, -1.0, 0.0), passing(CONDITIONS.isLessThan(1.0)));
    }

    @Test
    void givenNull_whenIsLessThan_thenFails() {
        assertCannotCompareToNull(CONDITIONS.isLessThan(null), "isLessThan[(null)]");
    }

    // -------------------------------------------------------------------------
    // isGreaterThan
    // -------------------------------------------------------------------------

    @Test
    void whenIsGreaterThan_thenAboveValuePass() {
        assertEquals(List.of(2.0), passing(CONDITIONS.isGreaterThan(1.0)));
    }

    @Test
    void givenNull_whenIsGreaterThan_thenFails() {
        assertCannotCompareToNull(CONDITIONS.isGreaterThan(null), "isGreaterThan[(null)]");
    }

    // -------------------------------------------------------------------------
    // isLessThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsLessThanOrEqualTo_thenValueAndBelowPass() {
        assertEquals(List.of(-2.0, -1.0, 0.0, 1.0), passing(CONDITIONS.isLessThanOrEqualTo(1.0)));
    }

    @Test
    void givenNull_whenIsLessThanOrEqualTo_thenFails() {
        assertCannotCompareToNull(CONDITIONS.isLessThanOrEqualTo(null), "isLessThanOrEqualTo[(null)]");
    }

    // -------------------------------------------------------------------------
    // isGreaterThanOrEqualTo
    // -------------------------------------------------------------------------

    @Test
    void whenIsGreaterThanOrEqualTo_thenValueAndAbovePass() {
        assertEquals(List.of(1.0, 2.0), passing(CONDITIONS.isGreaterThanOrEqualTo(1.0)));
    }

    @Test
    void givenNull_whenIsGreaterThanOrEqualTo_thenFails() {
        assertCannotCompareToNull(CONDITIONS.isGreaterThanOrEqualTo(null), "isGreaterThanOrEqualTo[(null)]");
    }

    // -------------------------------------------------------------------------
    // isBetween
    // -------------------------------------------------------------------------

    @Test
    void whenIsBetween_thenOnlyWithinBoundsPass() {
        assertEquals(List.of(-1.0, 0.0, 1.0), passing(CONDITIONS.isBetween(-1.0, 1.0)));
    }

    // -------------------------------------------------------------------------
    // isNotBetween
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotBetween_thenOnlyOutsideBoundsPass() {
        assertEquals(List.of(-2.0, 2.0), passing(CONDITIONS.isNotBetween(-1.0, 1.0)));
    }

    // -------------------------------------------------------------------------
    // isNotMaxValue
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotMaxValue_thenAllButMaximumPass() {
        assertEquals(List.of(-2.0, -1.0, 0.0, 1.0), passing(CONDITIONS.isNotMaxValue()));
    }

    // -------------------------------------------------------------------------
    // isNotMinValue
    // -------------------------------------------------------------------------

    @Test
    void whenIsNotMinValue_thenAllButMinimumPass() {
        assertEquals(List.of(-1.0, 0.0, 1.0, 2.0), passing(CONDITIONS.isNotMinValue()));
    }
}
