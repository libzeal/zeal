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

class ImplicationExpressionTest {

    private static final Expression A = Expressions.tautology();
    private static final Expression B = Expressions.contradiction();

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullArguments_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ImplicationExpression(null, A, B));
        assertThrows(NullPointerException.class, () -> new ImplicationExpression(ConditionName.of("foo"), null, B));
        assertThrows(NullPointerException.class, () -> new ImplicationExpression(ConditionName.of("foo"), A, null));
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void whenUnnamed_thenDefaultNameAndOperandsUsed() {

        final ImplicationExpression expression = ImplicationExpression.unnamed(A, B);

        assertEquals("Implies", expression.name().toString());
        assertSame(A, expression.antecedent());
        assertSame(B, expression.consequent());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void whenNamed_thenNameAndOperandsUsed() {

        final ImplicationExpression expression = ImplicationExpression.named("foo", A, B);

        assertEquals("foo", expression.name().toString());
        assertSame(A, expression.antecedent());
        assertSame(B, expression.consequent());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ImplicationExpression.named((String) null, A, B));
        assertThrows(NullPointerException.class, () -> ImplicationExpression.named((Description) null, A, B));
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenNameAndOperandsIncluded() {
        assertEquals(
                "ImplicationExpression[name=foo, antecedent=" + A + ", consequent=" + B + "]",
                new ImplicationExpression(ConditionName.of("foo"), A, B).toString()
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyOperands_whenEvaluate_thenFalseOnlyWhenAntecedentPassesAndConsequentFails() {
        assertTrue(implies("I", t("a"), t("b")).evaluate(defaults()).isTrue());
        assertFalse(implies("I", t("a"), f("b")).evaluate(defaults()).isTrue());
        assertTrue(implies("I", f("a"), t("b")).evaluate(defaults()).isTrue());
        assertTrue(implies("I", f("a"), f("b")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenOperands_whenEvaluate_thenRationaleUsed() {

        final Evaluation evaluation = implies("I", t("a"), t("b")).evaluate(defaults());

        assertEquals(Criterion.implied().expected().toString(), evaluation.rationale().expected().toString());
        assertEquals(Criterion.implied().negatedExpected().toString(), evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenFailedAntecedent_whenEvaluate_thenAntecedentIsCauseAndConsequentSkipped() {

        final Evaluation evaluation = implies("I", f("a"), t("b")).evaluate(defaults());
        final Skipped consequent = skipped(evaluation, 1);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0));
        assertCause(consequent, child(evaluation, 0));
    }

    @Test
    void givenFailedAntecedent_whenEvaluate_thenConsequentNotEvaluated() {

        final CountingTest consequent = new CountingTest(true);

        new ImplicationExpression(ConditionName.of("I"), f("a"), consequent.expression()).evaluate(defaults());

        assertEquals(0, consequent.count());
    }

    @Test
    void givenPassedAntecedentAndConsequent_whenEvaluate_thenConsequentIsCause() {

        final Evaluation evaluation = implies("I", t("a"), t("b")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 1));
    }

    @Test
    void givenPassedAntecedentAndFailedConsequent_whenEvaluate_thenBothAreCause() {

        final Evaluation evaluation = implies("I", t("a"), f("b")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertRootCauses(evaluation, child(evaluation, 0), child(evaluation, 1));
    }
}
