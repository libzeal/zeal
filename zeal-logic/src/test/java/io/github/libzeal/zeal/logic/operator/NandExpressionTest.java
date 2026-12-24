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

class NandExpressionTest {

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
                () -> new NandExpression(Names.of("foo"), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new NandExpression(Names.of("foo"), children)
        );
    }

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> NandExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals(NandExpression.DEFAULT_NAME, NandExpression.unnamed(List.of()).name().text());
        assertEquals(NandExpression.DEFAULT_NAME, NandExpression.unnamed().name().text());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final NandExpression expression = new NandExpression(Names.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNoChildren_whenEvaluate_thenResultIsFalseAndCauseIsSelf() {

        final Evaluation evaluation = nand("NAND").evaluate();
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals("NAND", evaluation.name().text());
        assertEquals(NandExpression.EXPECTED, rationale.expected().text());
        assertEquals(NandExpression.NEGATED_EXPECTED, rationale.negatedExpected().text());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().text());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NAND");
    }

    @Test
    void givenAllTrue_whenEvaluate_thenResultIsFalseAndCauseIsSelf() {

        final Evaluation evaluation = nand("NAND", t("t1"), t("t2")).evaluate();
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(NandExpression.EXPECTED, rationale.expected().text());
        assertEquals(NandExpression.NEGATED_EXPECTED, rationale.negatedExpected().text());
        assertEquals(formatActual(new Tally(2, 0, 0)), rationale.actual().text());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "NAND");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenFalseInMiddle_whenEvaluate_thenResultIsTrueAndRemainingSkipped() {

        final Evaluation evaluation = nand("NAND", t("t1"), f("f2"), t("t3")).evaluate();
        final Evaluation f2 = child(evaluation, 1);
        final Skipped t3 = skipped(evaluation, 2);

        assertTrue(evaluation.isTrue());
        assertEquals(formatActual(new Tally(1, 1, 1)), evaluation.rationale().actual().text());
        assertCause(evaluation, f2);
        assertTraces(evaluation, "NAND -> f2");

        assertEquals("t3", t3.name().text());
        assertCause(t3, f2);
        assertTraces(t3, "f2");
    }

    @Test
    void givenFalseBeforeTrue_whenEvaluate_thenTrueIsNotEvaluated() {

        final Expression failing = TestExpressions.expression(false);
        final Expression passing = TestExpressions.expression(true);

        final Evaluation evaluation = new NandExpression(Names.of("NAND"), List.of(failing, passing)).evaluate();

        assertTrue(evaluation.isTrue());
        verify(failing, times(1)).evaluate();
        verify(passing, never()).evaluate();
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
                    !new AndExpression(Names.of("AND"), children).evaluate().isTrue(),
                    new NandExpression(Names.of("NAND"), children).evaluate().isTrue()
            );
        }
    }

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final BooleanExpression child = new BooleanExpression(() -> true);
        final List<BooleanExpression> children = List.of(child);

        final NandExpression expression = NandExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression child = new BooleanExpression(() -> true);
        final List<BooleanExpression> children = List.of(child);

        final NandExpression expression = NandExpression.named("foo", children);

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final NandExpression expression = NandExpression.named("foo", first, second);

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> NandExpression.named(null, new BooleanExpression(() -> true)));
    }
}
