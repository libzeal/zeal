package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
import io.github.libzeal.zeal.values.Secrets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BaseFloatingPointArrayValueTest {

    private static final double[] LEAGUES = { 1.5, 0.5, 2.0 };

    private static boolean passes(final Expression expression) {
        return expression.evaluate(defaults()).isTrue();
    }

    // -------------------------------------------------------------------------
    // order
    // -------------------------------------------------------------------------

    @Test
    void whenOrder_thenComparedAsDoubles() {
        assertTrue(BaseFloatingPointArrayValue.order().compare(1.25, 1.5) < 0);
    }

    // -------------------------------------------------------------------------
    // sumIs
    // -------------------------------------------------------------------------

    @Test
    void givenSumWithinTolerance_whenSumIs_thenPasses() {
        assertTrue(passes(new DoubleArrayValue(LEAGUES).sumIs(4.5, 0.5)));
    }

    @Test
    void givenSumOutsideTolerance_whenSumIs_thenFails() {
        assertFalse(passes(new DoubleArrayValue(LEAGUES).sumIs(4.5, 0.25)));
    }

    @ParameterizedTest
    @ValueSource(doubles = { -0.1, Double.NaN })
    void givenInvalidTolerance_whenSumIs_thenExceptionThrown(final double tolerance) {

        final DoubleArrayValue value = new DoubleArrayValue(LEAGUES);

        assertThrows(IllegalArgumentException.class, () -> value.sumIs(4.0, tolerance));
    }

    @Test
    void givenInvalidToleranceAndSecret_whenSumIs_thenToleranceHidden() {

        final DoubleArrayValue value = Secrets.secret(new DoubleArrayValue(LEAGUES));
        final SecretEvaluationException thrown =
                assertThrows(SecretEvaluationException.class, () -> value.sumIs(4.0, -0.1));

        assertFalse(thrown.getMessage().contains("-0.1"));
    }

    // -------------------------------------------------------------------------
    // isAscending
    // -------------------------------------------------------------------------

    @Test
    void givenAscending_whenIsAscending_thenPasses() {
        assertTrue(passes(new DoubleArrayValue(new double[] { 0.5, 1.5 }).isAscending()));
    }

    // -------------------------------------------------------------------------
    // isDescending
    // -------------------------------------------------------------------------

    @Test
    void givenDescending_whenIsDescending_thenPasses() {
        assertTrue(passes(new DoubleArrayValue(new double[] { 1.5, 0.5 }).isDescending()));
    }

    // -------------------------------------------------------------------------
    // sumIsNot
    // -------------------------------------------------------------------------

    @Test
    void whenSumIsNot_thenOnlySumOutsideTolerancePasses() {
        assertFalse(passes(new DoubleArrayValue(LEAGUES).sumIsNot(4.5, 0.5)));
        assertTrue(passes(new DoubleArrayValue(LEAGUES).sumIsNot(4.5, 0.25)));
    }

    @ParameterizedTest
    @ValueSource(doubles = { -0.1, Double.NaN })
    void givenInvalidTolerance_whenSumIsNot_thenExceptionThrown(final double tolerance) {

        final DoubleArrayValue value = new DoubleArrayValue(LEAGUES);

        assertThrows(IllegalArgumentException.class, () -> value.sumIsNot(4.0, tolerance));
    }

    @Test
    void givenInvalidToleranceAndSecret_whenSumIsNot_thenToleranceHidden() {

        final DoubleArrayValue value = Secrets.secret(new DoubleArrayValue(LEAGUES));
        final SecretEvaluationException thrown =
                assertThrows(SecretEvaluationException.class, () -> value.sumIsNot(4.0, -0.1));

        assertFalse(thrown.getMessage().contains("-0.1"));
    }

    // -------------------------------------------------------------------------
    // isEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenInvalidToleranceAndSecret_whenIsEqualTo_thenToleranceHidden() {

        final DoubleArrayValue value = Secrets.secret(new DoubleArrayValue(LEAGUES));
        final SecretEvaluationException thrown =
                assertThrows(SecretEvaluationException.class, () -> value.isEqualTo(LEAGUES, -0.1));

        assertFalse(thrown.getMessage().contains("-0.1"));
    }

    // -------------------------------------------------------------------------
    // isNotEqualTo
    // -------------------------------------------------------------------------

    @Test
    void givenInvalidToleranceAndSecret_whenIsNotEqualTo_thenToleranceHidden() {

        final DoubleArrayValue value = Secrets.secret(new DoubleArrayValue(LEAGUES));
        final SecretEvaluationException thrown =
                assertThrows(SecretEvaluationException.class, () -> value.isNotEqualTo(LEAGUES, -0.1));

        assertFalse(thrown.getMessage().contains("-0.1"));
    }

    // -------------------------------------------------------------------------
    // includesOnlyFinite
    // -------------------------------------------------------------------------

    @Test
    void givenLargestElement_whenIncludesOnlyFinite_thenPasses() {
        assertTrue(passes(new DoubleArrayValue(new double[] { Double.MAX_VALUE }).includesOnlyFinite()));
    }

    // -------------------------------------------------------------------------
    // doesNotIncludeOnlyFinite
    // -------------------------------------------------------------------------

    @Test
    void givenLargestElement_whenDoesNotIncludeOnlyFinite_thenFails() {
        assertFalse(passes(new DoubleArrayValue(new double[] { Double.MAX_VALUE }).doesNotIncludeOnlyFinite()));
    }
}
