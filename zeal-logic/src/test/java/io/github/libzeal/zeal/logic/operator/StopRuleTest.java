package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.operator.StopRule.Progress;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.operator.StopRule.never;
import static io.github.libzeal.zeal.logic.operator.StopRule.when;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.f;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.t;
import static org.junit.jupiter.api.Assertions.assertEquals;

class StopRuleTest {

    // -------------------------------------------------------------------------
    // when
    // -------------------------------------------------------------------------

    @Test
    void givenLatestMatchesCondition_whenWhen_thenLatestIsDecidingCause() {

        final Evaluation latest = f("a").evaluate(defaults());
        final Progress progress = new Progress(latest, List.of(), List.of(latest), 1);

        assertEquals(Optional.of(DirectCause.of(latest)), when(Evaluation::isFalse).decide(progress));
    }

    @Test
    void givenLatestDoesNotMatchCondition_whenWhen_thenEvaluationContinues() {

        final Evaluation latest = t("a").evaluate(defaults());
        final Progress progress = new Progress(latest, List.of(latest), List.of(), 1);

        assertEquals(Optional.empty(), when(Evaluation::isFalse).decide(progress));
    }

    // -------------------------------------------------------------------------
    // never
    // -------------------------------------------------------------------------

    @Test
    void givenAnyProgress_whenNever_thenEvaluationContinues() {

        final Evaluation latest = t("a").evaluate(defaults());
        final Progress progress = new Progress(latest, List.of(latest), List.of(), 0);

        assertEquals(Optional.empty(), never().decide(progress));
    }
}
