package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import io.github.libzeal.zeal.logic.test.CountingTest;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.formatActual;
import static io.github.libzeal.zeal.logic.test.Arguments.listWithSingleNull;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class XnorExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(
                NullPointerException.class,
                () -> new XnorExpression(null, children)
        );
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new XnorExpression(ConditionName.of("foo"), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new XnorExpression(ConditionName.of("foo"), children)
        );
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final XnorExpression expression = new XnorExpression(ConditionName.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> XnorExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals(XnorExpression.DEFAULT_NAME, XnorExpression.unnamed(List.of()).name().toString());
        assertEquals(XnorExpression.DEFAULT_NAME, XnorExpression.unnamed().name().toString());
    }

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final XnorExpression expression = XnorExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenNoChildren_whenEvaluate_thenResultIsTrueAndCauseIsSelf() {

        final Evaluation evaluation = xnor("XNOR").evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals("XNOR", evaluation.name().toString());
        assertEquals(Criterion.even().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.even().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "XNOR");
    }

    @Test
    void givenTwoChildren_whenEvaluate_thenTrueOnlyWhenBothAreEqual() {
        assertTrue(xnor("XNOR", t("a"), t("b")).evaluate(defaults()).isTrue());
        assertFalse(xnor("XNOR", t("a"), f("b")).evaluate(defaults()).isTrue());
        assertFalse(xnor("XNOR", f("a"), t("b")).evaluate(defaults()).isTrue());
        assertTrue(xnor("XNOR", f("a"), f("b")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenOneChild_whenEvaluate_thenResultIsNegatedChildResult() {
        assertFalse(xnor("XNOR", t("a")).evaluate(defaults()).isTrue());
        assertTrue(xnor("XNOR", f("a")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenThreeTrueChildren_whenEvaluate_thenResultIsFalseBecauseCountIsOdd() {

        final Evaluation evaluation = xnor("XNOR", t("t1"), t("t2"), t("t3")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(formatActual(new Tally(3, 0, 0)), evaluation.rationale().actual().toString());
    }

    @Test
    void givenTwoOfThreeTrueChildren_whenEvaluate_thenResultIsTrueBecauseCountIsEven() {

        final Evaluation evaluation = xnor("XNOR", t("t1"), f("f2"), t("t3")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(formatActual(new Tally(2, 1, 0)), evaluation.rationale().actual().toString());
    }

    @Test
    void givenAnyThreeChildren_whenEvaluate_thenResultIsNegatedXor() {

        for (int combination = 0; combination < 8; combination++) {

            final Expression a = child("a", combination, 0);
            final Expression b = child("b", combination, 1);
            final Expression c = child("c", combination, 2);

            final boolean xnor = xnor("XNOR", a, b, c).evaluate(defaults()).isTrue();
            final boolean xor = xor("XOR", a, b, c).evaluate(defaults()).isTrue();

            assertEquals(!xor, xnor, "Combination " + combination);
        }
    }

    @Test
    void givenChildren_whenEvaluate_thenEveryChildIsEvaluated() {

        final CountingTest first = new CountingTest(true);
        final CountingTest second = new CountingTest(true);
        final CountingTest third = new CountingTest(false);

        final CompoundEvaluation evaluation = new XnorExpression(ConditionName.of("XNOR"), List.of(first.expression(), second.expression(), third.expression())).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(1, first.count());
        assertEquals(1, second.count());
        assertEquals(1, third.count());
        assertTrue(evaluation.children().stream().allMatch(Evaluated.class::isInstance));
    }

    @Test
    void givenChildren_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = xnor("XNOR", t("t1"), f("f2")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(Criterion.even().expected().toString(), evaluation.rationale().expected().toString());
        assertEquals(formatActual(new Tally(1, 1, 0)), evaluation.rationale().actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "XNOR");
        assertRootCauses(evaluation, evaluation);
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final XnorExpression expression = XnorExpression.named("foo", children);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final XnorExpression expression = XnorExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> XnorExpression.named(null, Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private static Expression child(final String name, final int combination, final int bit) {
        return (combination & (1 << bit)) != 0 ? t(name) : f(name);
    }
}
