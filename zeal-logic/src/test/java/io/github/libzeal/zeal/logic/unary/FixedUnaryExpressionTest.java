package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static org.junit.jupiter.api.Assertions.*;

class FixedUnaryExpressionTest {

    private static final String NAME = "someName";
    private static final String REASON = "someReason";

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new FixedUnaryExpression<>(null, "foo", true, REASON));
    }

    @Test
    void givenNullReason_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", true, null));
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenPassing_whenEvaluate_thenPassesWithReason() {

        final Evaluation evaluation = new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", true, REASON).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(NAME, evaluation.name().toString());
        assertEquals(FixedUnaryExpression.ALWAYS_PASSES, rationale.expected().toString());
        assertEquals(FixedUnaryExpression.ALWAYS_FAILS, rationale.negatedExpected().toString());
        assertEquals("foo", rationale.actual().toString());
        assertEquals(REASON, rationale.hint().orElseThrow().toString());
        assertEquals(REASON, rationale.negatedHint().orElseThrow().toString());
    }

    @Test
    void givenFailing_whenEvaluate_thenFailsWithReason() {

        final Evaluation evaluation = new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", false, REASON).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(FixedUnaryExpression.ALWAYS_FAILS, rationale.expected().toString());
        assertEquals(FixedUnaryExpression.ALWAYS_PASSES, rationale.negatedExpected().toString());
        assertEquals("foo", rationale.actual().toString());
        assertEquals(REASON, rationale.hint().orElseThrow().toString());
        assertEquals(REASON, rationale.negatedHint().orElseThrow().toString());
    }

    @Test
    void givenNullSubject_whenEvaluate_thenNullSubjectDescribed() {

        final Evaluation evaluation = new FixedUnaryExpression<>(ConditionName.of(NAME), null, false, REASON).evaluate(defaults());

        assertEquals("(null)", evaluation.rationale().actual().toString());
    }

    @Test
    void givenTimingOn_whenEvaluate_thenNoTimeElapsed() {

        final EvaluationConfiguration timed = defaults().withTimingOn();
        final Evaluation evaluation = new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", true, REASON).evaluate(timed);

        assertEquals(Optional.of(Duration.ZERO), evaluation.duration());
    }

    // -------------------------------------------------------------------------
    // negated
    // -------------------------------------------------------------------------

    @Test
    void givenPassing_whenNegated_thenFailsWithNewName() {

        final FixedUnaryExpression<String> negated = new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", true, REASON)
                .negated(ConditionName.of("negated"));

        final Evaluation evaluation = negated.evaluate(defaults());

        assertEquals(new FixedUnaryExpression<>(ConditionName.of("negated"), "foo", false, REASON), negated);
        assertFalse(evaluation.isTrue());
        assertEquals("negated", evaluation.name().toString());
        assertEquals(FixedUnaryExpression.ALWAYS_FAILS, evaluation.rationale().expected().toString());
    }

    @Test
    void givenFailing_whenNegated_thenPassesWithSameReason() {

        final Evaluation evaluation = new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", false, REASON)
                .negated(ConditionName.of("negated"))
                .evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(REASON, evaluation.rationale().hint().orElseThrow().toString());
    }

    @Test
    void givenExpression_whenNegatedTwice_thenOriginalResult() {

        final FixedUnaryExpression<String> expression = new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", false, REASON);

        assertEquals(expression, expression.negated(ConditionName.of("negated")).negated(ConditionName.of(NAME)));
    }

    @Test
    void givenNullName_whenNegated_thenExceptionThrown() {

        final FixedUnaryExpression<String> expression = new FixedUnaryExpression<>(ConditionName.of(NAME), "foo", false, REASON);

        assertThrows(NullPointerException.class, () -> expression.negated(null));
    }
}
