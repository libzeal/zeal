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

class NorExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(
                NullPointerException.class,
                () -> new NorExpression(null, children)
        );
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new NorExpression(ConditionName.of("foo"), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new NorExpression(ConditionName.of("foo"), children)
        );
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final NorExpression expression = new NorExpression(ConditionName.of("foo"), children);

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
                () -> NorExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals(NorExpression.DEFAULT_NAME, NorExpression.unnamed(List.of()).name().toString());
        assertEquals(NorExpression.DEFAULT_NAME, NorExpression.unnamed().name().toString());
    }

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final NorExpression expression = NorExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenNoChildren_whenEvaluate_thenResultIsTrueAndCauseIsSelf() {

        final Evaluation evaluation = nor("NOR").evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals("NOR", evaluation.name().toString());
        assertEquals(Criterion.none().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.none().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NOR");
    }

    @Test
    void givenAllFalse_whenEvaluate_thenResultIsTrueAndCauseIsSelf() {

        final Evaluation evaluation = nor("NOR", f("f1"), f("f2")).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(Criterion.none().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.none().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 2, 0)), rationale.actual().toString());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NOR");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenTrueInMiddle_whenEvaluate_thenResultIsFalseAndRemainingSkipped() {

        final Evaluation evaluation = nor("NOR", f("f1"), t("t2"), f("f3")).evaluate(defaults());
        final Evaluation t2 = child(evaluation, 1);
        final Skipped f3 = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertEquals(formatActual(new Tally(1, 1, 1)), evaluation.rationale().actual().toString());
        assertCause(evaluation, t2);
        assertTraces(evaluation, "NOR -> t2");

        assertEquals("f3", f3.name().toString());
        assertCause(f3, t2);
        assertTraces(f3, "t2");
    }

    @Test
    void givenTrueBeforeFalse_whenEvaluate_thenFalseIsNotEvaluated() {

        final CountingTest passing = new CountingTest(true);
        final CountingTest failing = new CountingTest(false);

        final Evaluation evaluation = new NorExpression(ConditionName.of("NOR"), List.of(passing.expression(), failing.expression())).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(1, passing.count());
        assertEquals(0, failing.count());
    }

    @Test
    void givenSameChildren_whenEvaluate_thenResultIsNegationOfOr() {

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
                    !new OrExpression(ConditionName.of("OR"), children).evaluate(defaults()).isTrue(),
                    new NorExpression(ConditionName.of("NOR"), children).evaluate(defaults()).isTrue()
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

        final NorExpression expression = NorExpression.named("foo", children);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final NorExpression expression = NorExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> NorExpression.named(null, Expressions.of(() -> true)));
    }
}
