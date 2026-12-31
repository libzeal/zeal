package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class EquivalenceExpressionTest {

    private static final Expression A = Expressions.tautology();
    private static final Expression B = Expressions.contradiction();

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullArguments_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new EquivalenceExpression(null, A, B));
        assertThrows(NullPointerException.class, () -> new EquivalenceExpression(ConditionName.of("foo"), null, B));
        assertThrows(NullPointerException.class, () -> new EquivalenceExpression(ConditionName.of("foo"), A, null));
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void whenUnnamed_thenDefaultNameAndOperandsUsed() {

        final EquivalenceExpression expression = EquivalenceExpression.unnamed(A, B);

        assertEquals("Iff", expression.name().toString());
        assertSame(A, expression.left());
        assertSame(B, expression.right());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void whenNamed_thenNameAndOperandsUsed() {

        final EquivalenceExpression expression = EquivalenceExpression.named("foo", A, B);

        assertEquals("foo", expression.name().toString());
        assertSame(A, expression.left());
        assertSame(B, expression.right());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> EquivalenceExpression.named((String) null, A, B));
        assertThrows(NullPointerException.class, () -> EquivalenceExpression.named((Description) null, A, B));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenNameAndOperandsIncluded() {
        assertEquals(
                "EquivalenceExpression[name=foo, left=" + A + ", right=" + B + "]",
                new EquivalenceExpression(ConditionName.of("foo"), A, B).toString()
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyOperands_whenEvaluate_thenTrueOnlyWhenBothAgree() {
        assertTrue(iff("E", t("a"), t("b")).evaluate(defaults()).isTrue());
        assertFalse(iff("E", t("a"), f("b")).evaluate(defaults()).isTrue());
        assertFalse(iff("E", f("a"), t("b")).evaluate(defaults()).isTrue());
        assertTrue(iff("E", f("a"), f("b")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenOperands_whenEvaluate_thenRationaleUsed() {

        final Evaluation evaluation = iff("E", t("a"), t("b")).evaluate(defaults());

        assertEquals(Criterion.equivalent().expected().toString(), evaluation.rationale().expected().toString());
        assertEquals(Criterion.equivalent().negatedExpected().toString(), evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenAgreement_whenEvaluate_thenCauseIsSelf() {
        assertCauseIsSelf(iff("E", t("a"), t("b")).evaluate(defaults()));
        assertCauseIsSelf(iff("E", f("a"), f("b")).evaluate(defaults()));
    }

    @Test
    void givenDisagreement_whenEvaluate_thenBothAreCause() {

        final Evaluation evaluation = iff("E", t("a"), f("b")).evaluate(defaults());

        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
    }
}
