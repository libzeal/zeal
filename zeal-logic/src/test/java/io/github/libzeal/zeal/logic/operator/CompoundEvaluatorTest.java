package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Progress;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.formatActual;
import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.never;
import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.when;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.f;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CompoundEvaluatorTest {

    @Test
    void givenNoSkippedChildren_whenFormatActual_thenSkippedCountOmitted() {
        assertEquals("1 passed, 2 failed", formatActual(new Tally(1, 2, 0)));
    }

    @Test
    void givenSkippedChildren_whenFormatActual_thenSkippedCountIncluded() {
        assertEquals("1 passed, 1 failed, 3 skipped", formatActual(new Tally(1, 1, 3)));
    }

    @Test
    void givenNoChildren_whenFormatActual_thenZeroCountsShown() {
        assertEquals("0 passed, 0 failed", formatActual(new Tally(0, 0, 0)));
    }

    @Test
    void givenLatestMatchesCondition_whenWhen_thenLatestIsDecidingCause() {

        final Evaluation latest = f("a").evaluate();
        final Progress progress = new Progress(latest, List.of(), List.of(latest), 1);

        assertEquals(Optional.of(DirectCause.of(latest)), when(Evaluation::isFalse).decide(progress));
    }

    @Test
    void givenLatestDoesNotMatchCondition_whenWhen_thenEvaluationContinues() {

        final Evaluation latest = t("a").evaluate();
        final Progress progress = new Progress(latest, List.of(latest), List.of(), 1);

        assertEquals(Optional.empty(), when(Evaluation::isFalse).decide(progress));
    }

    @Test
    void givenAnyProgress_whenNever_thenEvaluationContinues() {

        final Evaluation latest = t("a").evaluate();
        final Progress progress = new Progress(latest, List.of(latest), List.of(), 0);

        assertEquals(Optional.empty(), never().decide(progress));
    }

    @Test
    void givenCount_whenPass_thenVerbAgreesWithCount() {
        assertEquals("0 pass", CompoundEvaluator.pass(0));
        assertEquals("1 passes", CompoundEvaluator.pass(1));
        assertEquals("2 pass", CompoundEvaluator.pass(2));
    }
}
