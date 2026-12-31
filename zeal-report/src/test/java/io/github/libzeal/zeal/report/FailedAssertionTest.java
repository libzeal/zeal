package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FailedAssertionTest {

    private static final Evaluation EVALUATION = Expressions.contradiction().evaluate(EvaluationConfiguration.defaults());

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void whenOf_thenPartsObtained() {

        final FailedAssertion failure = FailedAssertion.of(EVALUATION, "Mellon");

        assertSame(EVALUATION, failure.evaluation());
        assertEquals(Optional.of("Mellon"), failure.message());
    }

    @Test
    void givenNullEvaluation_whenOf_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> FailedAssertion.of(null, "Mellon"));
    }

    // -------------------------------------------------------------------------
    // message
    // -------------------------------------------------------------------------

    @Test
    void givenNullMessage_whenMessage_thenEmpty() {
        assertEquals(Optional.empty(), FailedAssertion.of(EVALUATION, null).message());
    }
}
