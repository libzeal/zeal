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

class XorExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(
                NullPointerException.class,
                () -> new XorExpression(null, children)
        );
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new XorExpression(ConditionName.of("foo"), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new XorExpression(ConditionName.of("foo"), children)
        );
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final XorExpression expression = new XorExpression(ConditionName.of("foo"), children);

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
                () -> XorExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals(XorExpression.DEFAULT_NAME, XorExpression.unnamed(List.of()).name().toString());
        assertEquals(XorExpression.DEFAULT_NAME, XorExpression.unnamed().name().toString());
    }

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final XorExpression expression = XorExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenNoChildren_whenEvaluate_thenResultIsFalseAndCauseIsSelf() {

        final Evaluation evaluation = xor("XOR").evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals("XOR", evaluation.name().toString());
        assertEquals(Criterion.odd().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.odd().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "XOR");
    }

    @Test
    void givenTwoChildren_whenEvaluate_thenTrueOnlyWhenExactlyOneIsTrue() {
        assertFalse(xor("XOR", t("a"), t("b")).evaluate(defaults()).isTrue());
        assertTrue(xor("XOR", t("a"), f("b")).evaluate(defaults()).isTrue());
        assertTrue(xor("XOR", f("a"), t("b")).evaluate(defaults()).isTrue());
        assertFalse(xor("XOR", f("a"), f("b")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenOneChild_whenEvaluate_thenResultIsChildResult() {
        assertTrue(xor("XOR", t("a")).evaluate(defaults()).isTrue());
        assertFalse(xor("XOR", f("a")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenThreeTrueChildren_whenEvaluate_thenResultIsTrueBecauseCountIsOdd() {

        final Evaluation evaluation = xor("XOR", t("t1"), t("t2"), t("t3")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(formatActual(new Tally(3, 0, 0)), evaluation.rationale().actual().toString());
    }

    @Test
    void givenNestedXor_whenEvaluate_thenResultMatchesFlatXor() {

        final boolean nested = xor("XOR", xor("XOR", t("a"), t("b")), t("c")).evaluate(defaults()).isTrue();
        final boolean flat = xor("XOR", t("a"), t("b"), t("c")).evaluate(defaults()).isTrue();

        assertEquals(flat, nested);
    }

    @Test
    void givenChildren_whenEvaluate_thenEveryChildIsEvaluated() {

        final CountingTest first = new CountingTest(true);
        final CountingTest second = new CountingTest(true);
        final CountingTest third = new CountingTest(false);

        final CompoundEvaluation evaluation = new XorExpression(ConditionName.of("XOR"), List.of(first.expression(), second.expression(), third.expression())).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(1, first.count());
        assertEquals(1, second.count());
        assertEquals(1, third.count());
        assertTrue(evaluation.children().stream().allMatch(Evaluated.class::isInstance));
    }

    @Test
    void givenChildren_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = xor("XOR", t("t1"), f("f2")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(Criterion.odd().expected().toString(), evaluation.rationale().expected().toString());
        assertEquals(formatActual(new Tally(1, 1, 0)), evaluation.rationale().actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "XOR");
        assertRootCauses(evaluation, evaluation);
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final XorExpression expression = XorExpression.named("foo", children);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final XorExpression expression = XorExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> XorExpression.named(null, Expressions.of(() -> true)));
    }
}
