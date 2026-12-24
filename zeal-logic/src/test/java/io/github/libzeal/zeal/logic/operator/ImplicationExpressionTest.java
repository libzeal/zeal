package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class ImplicationExpressionTest {

    private static final Expression A = Expressions.tautology();
    private static final Expression B = Expressions.contradiction();

    @Test
    void givenNullArguments_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ImplicationExpression(null, A, B));
        assertThrows(NullPointerException.class, () -> new ImplicationExpression(Names.of("foo"), null, B));
        assertThrows(NullPointerException.class, () -> new ImplicationExpression(Names.of("foo"), A, null));
    }

    @Test
    void whenUnnamed_thenDefaultNameAndOperandsUsed() {

        final ImplicationExpression expression = ImplicationExpression.unnamed(A, B);

        assertEquals("Implies", expression.name().text());
        assertSame(A, expression.antecedent());
        assertSame(B, expression.consequent());
    }

    @Test
    void whenNamed_thenNameAndOperandsUsed() {

        final ImplicationExpression expression = ImplicationExpression.named("foo", A, B);

        assertEquals("foo", expression.name().text());
        assertSame(A, expression.antecedent());
        assertSame(B, expression.consequent());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ImplicationExpression.named((String) null, A, B));
        assertThrows(NullPointerException.class, () -> ImplicationExpression.named((Description) null, A, B));
    }

    @Test
    void whenToString_thenNameAndOperandsIncluded() {
        assertEquals(
                "ImplicationExpression[name=foo, antecedent=" + A + ", consequent=" + B + "]",
                new ImplicationExpression(Names.of("foo"), A, B).toString()
        );
    }

    @Test
    void givenAnyOperands_whenEvaluate_thenFalseOnlyWhenAntecedentPassesAndConsequentFails() {
        assertTrue(implies("I", t("a"), t("b")).evaluate().isTrue());
        assertFalse(implies("I", t("a"), f("b")).evaluate().isTrue());
        assertTrue(implies("I", f("a"), t("b")).evaluate().isTrue());
        assertTrue(implies("I", f("a"), f("b")).evaluate().isTrue());
    }

    @Test
    void givenOperands_whenEvaluate_thenRationaleUsed() {

        final Evaluation evaluation = implies("I", t("a"), t("b")).evaluate();

        assertEquals(ImplicationExpression.EXPECTED, evaluation.rationale().expected().text());
        assertEquals(ImplicationExpression.NEGATED_EXPECTED, evaluation.rationale().negatedExpected().text());
    }

    @Test
    void givenFailedAntecedent_whenEvaluate_thenAntecedentIsCauseAndConsequentSkipped() {

        final Evaluation evaluation = implies("I", f("a"), t("b")).evaluate();
        final Skipped consequent = skipped(evaluation, 1);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0));
        assertCause(consequent, child(evaluation, 0));
    }

    @Test
    void givenFailedAntecedent_whenEvaluate_thenConsequentNotEvaluated() {

        final Expression consequent = TestExpressions.expression(true);

        new ImplicationExpression(Names.of("I"), f("a"), consequent).evaluate();

        verify(consequent, never()).evaluate();
    }

    @Test
    void givenPassedAntecedentAndConsequent_whenEvaluate_thenConsequentIsCause() {

        final Evaluation evaluation = implies("I", t("a"), t("b")).evaluate();

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 1));
    }

    @Test
    void givenPassedAntecedentAndFailedConsequent_whenEvaluate_thenBothAreCause() {

        final Evaluation evaluation = implies("I", t("a"), f("b")).evaluate();

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertRootCauses(evaluation, child(evaluation, 0), child(evaluation, 1));
    }
}
