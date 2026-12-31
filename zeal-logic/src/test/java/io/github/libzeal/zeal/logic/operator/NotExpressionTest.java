package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.operator.NotExpression.*;
import static io.github.libzeal.zeal.logic.test.Assertions.assertRationaleEquals;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class NotExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullWrappedExpression_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> NotExpression.unnamed(null)
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenTrueExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression trueExpression = Expressions.tautology();
        final NotExpression expression = NotExpression.unnamed(trueExpression);
        final Evaluation evaluation = expression.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();
        final Evaluation wrappedEvaluation = trueExpression.evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(NotExpression.DEFAULT_NAME, evaluation.name().toString());
        assertRationaleEquals(rationale, EXPECTED, ResultText.passed());
        assertEquals(NEGATED_EXPECTED, rationale.negatedExpected().toString());
        assertEquals(DirectCause.of(wrappedEvaluation), evaluation.cause().direct());
        assertEquals(List.of(new Evaluated(wrappedEvaluation)), ((CompoundEvaluation) evaluation).children());
    }

    @Test
    void givenFalseExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression falseExpression = Expressions.contradiction();
        final NotExpression expression = NotExpression.unnamed(falseExpression);
        final Evaluation evaluation = expression.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();
        final Evaluation wrappedEvaluation = falseExpression.evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(NotExpression.DEFAULT_NAME, evaluation.name().toString());
        assertRationaleEquals(rationale, EXPECTED, ResultText.failed());
        assertEquals(NEGATED_EXPECTED, rationale.negatedExpected().toString());
        assertEquals(DirectCause.of(wrappedEvaluation), evaluation.cause().direct());
        assertEquals(List.of(new Evaluated(wrappedEvaluation)), ((CompoundEvaluation) evaluation).children());
    }

    @Test
    void givenNotOfTrue_whenEvaluate_thenCauseIsWrapped() {

        final Evaluation evaluation = not("NOT", t("t")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0));
        assertTraces(evaluation, "NOT -> t");
    }

    @Test
    void givenNotOfFalse_whenEvaluate_thenCauseIsWrapped() {

        final Evaluation evaluation = not("NOT", f("f")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0));
        assertTraces(evaluation, "NOT -> f");
    }

    @Test
    void givenDoubleNegation_whenEvaluate_thenTraceFollowsBothNots() {

        final Evaluation evaluation = not("NOT1", not("NOT2", f("f"))).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertTraces(evaluation, "NOT1 -> NOT2 -> f");
        assertRootCauses(evaluation, child(evaluation, 0, 0));
    }

    @Test
    void givenNotOfTrueAnd_whenEvaluate_thenTraceEndsAtAnd() {

        final Evaluation evaluation = not("NOT", and("AND", t("t1"), t("t2"))).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertTraces(evaluation, "NOT -> AND");
    }

    @Test
    void givenNotOfFalseAnd_whenEvaluate_thenTraceFollowsFirstFalse() {

        final Evaluation evaluation = not("NOT", and("AND", t("t1"), f("f2"))).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertTraces(evaluation, "NOT -> AND -> f2");
    }

    @Test
    void givenNotOfTrueOr_whenEvaluate_thenTraceFollowsFirstTrue() {

        final Evaluation evaluation = not("NOT", or("OR", f("f1"), t("t2"))).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertTraces(evaluation, "NOT -> OR -> t2");
    }

    @Test
    void givenNotOfFalseOr_whenEvaluate_thenTraceEndsAtOr() {

        final Evaluation evaluation = not("NOT", or("OR", f("f1"), f("f2"))).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertTraces(evaluation, "NOT -> OR");
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndWrapped_whenNamed_thenNameAndWrappedUsed() {

        final Expression wrapped = Expressions.of(() -> true);

        final NotExpression expression = NotExpression.named("foo", wrapped);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(wrapped), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> NotExpression.named((String) null, Expressions.of(() -> true)));
        assertThrows(NullPointerException.class, () -> NotExpression.named((Description) null, Expressions.of(() -> true)));
    }
}
