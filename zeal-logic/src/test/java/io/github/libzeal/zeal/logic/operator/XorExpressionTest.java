package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.BooleanExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.formatActual;
import static io.github.libzeal.zeal.logic.test.Arguments.listWithSingleNull;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class XorExpressionTest {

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
                () -> new XorExpression(Names.of("foo"), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new XorExpression(Names.of("foo"), children)
        );
    }

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> XorExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals(XorExpression.DEFAULT_NAME, XorExpression.unnamed(List.of()).name().text());
        assertEquals(XorExpression.DEFAULT_NAME, XorExpression.unnamed().name().text());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final XorExpression expression = new XorExpression(Names.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNoChildren_whenEvaluate_thenResultIsFalseAndCauseIsSelf() {

        final Evaluation evaluation = xor("XOR").evaluate();
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals("XOR", evaluation.name().text());
        assertEquals(XorExpression.EXPECTED, rationale.expected().text());
        assertEquals(XorExpression.NEGATED_EXPECTED, rationale.negatedExpected().text());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().text());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "XOR");
    }

    @Test
    void givenTwoChildren_whenEvaluate_thenTrueOnlyWhenExactlyOneIsTrue() {
        assertFalse(xor("XOR", t("a"), t("b")).evaluate().isTrue());
        assertTrue(xor("XOR", t("a"), f("b")).evaluate().isTrue());
        assertTrue(xor("XOR", f("a"), t("b")).evaluate().isTrue());
        assertFalse(xor("XOR", f("a"), f("b")).evaluate().isTrue());
    }

    @Test
    void givenOneChild_whenEvaluate_thenResultIsChildResult() {
        assertTrue(xor("XOR", t("a")).evaluate().isTrue());
        assertFalse(xor("XOR", f("a")).evaluate().isTrue());
    }

    @Test
    void givenThreeTrueChildren_whenEvaluate_thenResultIsTrueBecauseCountIsOdd() {

        final Evaluation evaluation = xor("XOR", t("t1"), t("t2"), t("t3")).evaluate();

        assertTrue(evaluation.isTrue());
        assertEquals(formatActual(new Tally(3, 0, 0)), evaluation.rationale().actual().text());
    }

    @Test
    void givenNestedXor_whenEvaluate_thenResultMatchesFlatXor() {

        final boolean nested = xor("XOR", xor("XOR", t("a"), t("b")), t("c")).evaluate().isTrue();
        final boolean flat = xor("XOR", t("a"), t("b"), t("c")).evaluate().isTrue();

        assertEquals(flat, nested);
    }

    @Test
    void givenChildren_whenEvaluate_thenEveryChildIsEvaluated() {

        final Expression first = TestExpressions.expression(true);
        final Expression second = TestExpressions.expression(true);
        final Expression third = TestExpressions.expression(false);

        final CompoundEvaluation evaluation = new XorExpression(Names.of("XOR"), List.of(first, second, third)).evaluate();

        assertFalse(evaluation.isTrue());
        verify(first, times(1)).evaluate();
        verify(second, times(1)).evaluate();
        verify(third, times(1)).evaluate();
        assertTrue(evaluation.children().stream().allMatch(Evaluated.class::isInstance));
    }

    @Test
    void givenChildren_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = xor("XOR", t("t1"), f("f2")).evaluate();

        assertTrue(evaluation.isTrue());
        assertEquals(XorExpression.EXPECTED, evaluation.rationale().expected().text());
        assertEquals(formatActual(new Tally(1, 1, 0)), evaluation.rationale().actual().text());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "XOR");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final BooleanExpression child = new BooleanExpression(() -> true);
        final List<BooleanExpression> children = List.of(child);

        final XorExpression expression = XorExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression child = new BooleanExpression(() -> true);
        final List<BooleanExpression> children = List.of(child);

        final XorExpression expression = XorExpression.named("foo", children);

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final XorExpression expression = XorExpression.named("foo", first, second);

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> XorExpression.named(null, new BooleanExpression(() -> true)));
    }
}
