package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.test.CountingTest;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class IfThenElseExpressionTest {

    private static final Expression C = Expressions.tautology();
    private static final Expression T = Expressions.contradiction();
    private static final Expression E = Expressions.tautology();

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullArguments_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new IfThenElseExpression(null, C, T, E));
        assertThrows(NullPointerException.class, () -> new IfThenElseExpression(ConditionName.of("foo"), null, T, E));
        assertThrows(NullPointerException.class, () -> new IfThenElseExpression(ConditionName.of("foo"), C, null, E));
        assertThrows(NullPointerException.class, () -> new IfThenElseExpression(ConditionName.of("foo"), C, T, null));
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void whenUnnamed_thenDefaultNameAndOperandsUsed() {

        final IfThenElseExpression expression = IfThenElseExpression.unnamed(C, T, E);

        assertEquals("If-Then-Else", expression.name().toString());
        assertSame(C, expression.condition());
        assertSame(T, expression.then());
        assertSame(E, expression.otherwise());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void whenNamed_thenNameAndOperandsUsed() {

        final IfThenElseExpression expression = IfThenElseExpression.named("foo", C, T, E);

        assertEquals("foo", expression.name().toString());
        assertSame(C, expression.condition());
        assertSame(T, expression.then());
        assertSame(E, expression.otherwise());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> IfThenElseExpression.named((String) null, C, T, E));
        assertThrows(NullPointerException.class, () -> IfThenElseExpression.named((Description) null, C, T, E));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenNameAndOperandsIncluded() {
        assertEquals(
                "IfThenElseExpression[name=foo, condition=" + C + ", then=" + T + ", otherwise=" + E + "]",
                new IfThenElseExpression(ConditionName.of("foo"), C, T, E).toString()
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyOperands_whenEvaluate_thenResultIsChosenBranch() {
        for (int combination = 0; combination < 8; combination++) {

            final boolean condition = (combination & 1) != 0;
            final boolean then = (combination & 2) != 0;
            final boolean otherwise = (combination & 4) != 0;

            final Evaluation evaluation = ifThenElse(
                    "ITE",
                    condition ? t("c") : f("c"),
                    then ? t("t") : f("t"),
                    otherwise ? t("e") : f("e")
            ).evaluate(defaults());

            assertEquals(condition ? then : otherwise, evaluation.isTrue(), "Combination " + combination);
        }
    }

    @Test
    void givenPassedCondition_whenEvaluate_thenElseSkippedAndConditionAndThenAreCause() {

        final Evaluation evaluation = ifThenElse("ITE", t("c"), f("t"), t("e")).evaluate(defaults());
        final Skipped otherwise = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertCause(otherwise, child(evaluation, 0));
        assertEquals("condition passed, then failed", evaluation.rationale().actual().toString());
    }

    @Test
    void givenFailedCondition_whenEvaluate_thenThenSkippedAndConditionAndElseAreCause() {

        final Evaluation evaluation = ifThenElse("ITE", f("c"), f("t"), t("e")).evaluate(defaults());
        final Skipped then = skipped(evaluation, 1);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 2));
        assertCause(then, child(evaluation, 0));
        assertEquals("condition failed, else passed", evaluation.rationale().actual().toString());
    }

    @Test
    void givenOperands_whenEvaluate_thenRationaleUsed() {

        final Evaluation evaluation = ifThenElse("ITE", t("c"), t("t"), t("e")).evaluate(defaults());

        assertEquals(IfThenElseExpression.EXPECTED, evaluation.rationale().expected().toString());
        assertEquals(IfThenElseExpression.NEGATED_EXPECTED, evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenCondition_whenEvaluate_thenOnlyChosenBranchEvaluated() {

        final CountingTest thenWhenFalse = new CountingTest(true);
        final CountingTest otherwiseWhenTrue = new CountingTest(true);

        new IfThenElseExpression(ConditionName.of("ITE"), f("c"), thenWhenFalse.expression(), t("e")).evaluate(defaults());
        new IfThenElseExpression(ConditionName.of("ITE"), t("c"), t("t"), otherwiseWhenTrue.expression()).evaluate(defaults());

        assertEquals(0, thenWhenFalse.count());
        assertEquals(0, otherwiseWhenTrue.count());
    }
}
