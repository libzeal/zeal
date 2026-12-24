package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.BooleanExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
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
import static org.mockito.Mockito.*;

class NorExpressionTest {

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
                () -> new NorExpression(Names.of("foo"), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new NorExpression(Names.of("foo"), children)
        );
    }

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> NorExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals(NorExpression.DEFAULT_NAME, NorExpression.unnamed(List.of()).name().text());
        assertEquals(NorExpression.DEFAULT_NAME, NorExpression.unnamed().name().text());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final NorExpression expression = new NorExpression(Names.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNoChildren_whenEvaluate_thenResultIsTrueAndCauseIsSelf() {

        final Evaluation evaluation = nor("NOR").evaluate();
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals("NOR", evaluation.name().text());
        assertEquals(NorExpression.EXPECTED, rationale.expected().text());
        assertEquals(NorExpression.NEGATED_EXPECTED, rationale.negatedExpected().text());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().text());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NOR");
    }

    @Test
    void givenAllFalse_whenEvaluate_thenResultIsTrueAndCauseIsSelf() {

        final Evaluation evaluation = nor("NOR", f("f1"), f("f2")).evaluate();
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(NorExpression.EXPECTED, rationale.expected().text());
        assertEquals(NorExpression.NEGATED_EXPECTED, rationale.negatedExpected().text());
        assertEquals(formatActual(new Tally(0, 2, 0)), rationale.actual().text());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NOR");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenTrueInMiddle_whenEvaluate_thenResultIsFalseAndRemainingSkipped() {

        final Evaluation evaluation = nor("NOR", f("f1"), t("t2"), f("f3")).evaluate();
        final Evaluation t2 = child(evaluation, 1);
        final Skipped f3 = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertEquals(formatActual(new Tally(1, 1, 1)), evaluation.rationale().actual().text());
        assertCause(evaluation, t2);
        assertTraces(evaluation, "NOR -> t2");

        assertEquals("f3", f3.name().text());
        assertCause(f3, t2);
        assertTraces(f3, "t2");
    }

    @Test
    void givenTrueBeforeFalse_whenEvaluate_thenFalseIsNotEvaluated() {

        final Expression passing = TestExpressions.expression(true);
        final Expression failing = TestExpressions.expression(false);

        final Evaluation evaluation = new NorExpression(Names.of("NOR"), List.of(passing, failing)).evaluate();

        assertFalse(evaluation.isTrue());
        verify(passing, times(1)).evaluate();
        verify(failing, never()).evaluate();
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
                    !new OrExpression(Names.of("OR"), children).evaluate().isTrue(),
                    new NorExpression(Names.of("NOR"), children).evaluate().isTrue()
            );
        }
    }

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final BooleanExpression child = new BooleanExpression(() -> true);
        final List<BooleanExpression> children = List.of(child);

        final NorExpression expression = NorExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression child = new BooleanExpression(() -> true);
        final List<BooleanExpression> children = List.of(child);

        final NorExpression expression = NorExpression.named("foo", children);

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final NorExpression expression = NorExpression.named("foo", first, second);

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> NorExpression.named(null, new BooleanExpression(() -> true)));
    }
}
