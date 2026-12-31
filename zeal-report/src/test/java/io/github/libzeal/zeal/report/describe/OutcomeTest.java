package io.github.libzeal.zeal.report.describe;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.SkipCause;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.report.test.NamedExpressions.f;
import static io.github.libzeal.zeal.report.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.assertEquals;

class OutcomeTest {

    private static final Evaluation PASSING = t("Frodo").evaluate(EvaluationConfiguration.defaults());
    private static final Evaluation FAILING = f("Gollum").evaluate(EvaluationConfiguration.defaults());

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenEvaluation_whenOf_thenPassedOrFailed() {
        assertEquals(Outcome.PASSED, Outcome.of(PASSING));
        assertEquals(Outcome.FAILED, Outcome.of(FAILING));
    }

    @Test
    void givenSkippableEvaluation_whenOf_thenMatchingOutcome() {
        assertEquals(Outcome.PASSED, Outcome.of(new Evaluated(PASSING)));
        assertEquals(Outcome.FAILED, Outcome.of(new Evaluated(FAILING)));
        assertEquals(Outcome.SKIPPED, Outcome.of(Skipped.of(t("Sam"), SkipCause.of(FAILING))));
    }

    // -------------------------------------------------------------------------
    // count
    // -------------------------------------------------------------------------

    @Test
    void givenEvaluations_whenCount_thenOnlyOutcomesPresentInOrder() {
        assertEquals(
                "{FAILED=1, SKIPPED=2}",
                Outcome.count(List.of(
                        Skipped.of(t("Sam"), SkipCause.of(FAILING)),
                        new Evaluated(FAILING),
                        Skipped.of(t("Pippin"), SkipCause.of(FAILING))
                )).toString()
        );
    }

    // -------------------------------------------------------------------------
    // text
    // -------------------------------------------------------------------------

    @Test
    void whenText_thenLowercaseWord() {
        assertEquals("passed", Outcome.PASSED.text());
        assertEquals("failed", Outcome.FAILED.text());
        assertEquals("skipped", Outcome.SKIPPED.text());
    }
}
