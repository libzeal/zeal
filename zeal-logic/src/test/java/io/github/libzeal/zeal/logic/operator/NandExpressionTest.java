package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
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

class NandExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(
                NullPointerException.class,
                () -> new NandExpression(null, children)
        );
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new NandExpression(ConditionName.of("foo"), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new NandExpression(ConditionName.of("foo"), children)
        );
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final NandExpression expression = new NandExpression(ConditionName.of("foo"), children);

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
                () -> NandExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals(NandExpression.DEFAULT_NAME, NandExpression.unnamed(List.of()).name().toString());
        assertEquals(NandExpression.DEFAULT_NAME, NandExpression.unnamed().name().toString());
    }

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final NandExpression expression = NandExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenNoChildren_whenEvaluate_thenResultIsFalseAndCauseIsSelf() {

        final Evaluation evaluation = nand("NAND").evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals("NAND", evaluation.name().toString());
        assertEquals(Criterion.notAll().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.notAll().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NAND");
    }

    @Test
    void givenAllTrue_whenEvaluate_thenResultIsFalseAndCauseIsSelf() {

        final Evaluation evaluation = nand("NAND", t("t1"), t("t2")).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(Criterion.notAll().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.notAll().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(2, 0, 0)), rationale.actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NAND");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenFalseInMiddle_whenEvaluate_thenResultIsTrueAndRemainingSkipped() {

        final Evaluation evaluation = nand("NAND", t("t1"), f("f2"), t("t3")).evaluate(defaults());
        final Evaluation f2 = child(evaluation, 1);
        final Skipped t3 = skipped(evaluation, 2);

        assertTrue(evaluation.isTrue());
        assertEquals(formatActual(new Tally(1, 1, 1)), evaluation.rationale().actual().toString());
        assertCause(evaluation, f2);
        assertTraces(evaluation, "NAND -> f2");

        assertEquals("t3", t3.name().toString());
        assertCause(t3, f2);
        assertTraces(t3, "f2");
    }

    @Test
    void givenFalseBeforeTrue_whenEvaluate_thenTrueIsNotEvaluated() {

        final CountingTest failing = new CountingTest(false);
        final CountingTest passing = new CountingTest(true);

        final Evaluation evaluation = new NandExpression(ConditionName.of("NAND"), List.of(failing.expression(), passing.expression())).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(1, failing.count());
        assertEquals(0, passing.count());
    }

    @Test
    void givenSameChildren_whenEvaluate_thenResultIsNegationOfAnd() {

        final List<List<Expression>> cases = List.of(
                List.of(),
                List.of(t("a")),
                List.of(f("a")),
                List.of(t("a"), t("b")),
                List.of(t("a"), f("b")),
                List.of(f("a"), t("b")),
                List.of(f("a"), f("b"))
        );

        for (final List<Expression> children : cases) {
            assertEquals(
                    !new AndExpression(ConditionName.of("AND"), children).evaluate(defaults()).isTrue(),
                    new NandExpression(ConditionName.of("NAND"), children).evaluate(defaults()).isTrue()
            );
        }
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final NandExpression expression = NandExpression.named("foo", children);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final NandExpression expression = NandExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> NandExpression.named(null, Expressions.of(() -> true)));
    }
}
