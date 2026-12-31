package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.test.Arguments.listWithSingleNull;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.Combinations.forEachCombination;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class BetweenExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new BetweenExpression(null, 1, 2, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new BetweenExpression(ConditionName.of("foo"), 1, 2, null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new BetweenExpression(ConditionName.of("foo"), 1, 2, children));
    }

    @Test
    void givenNegativeMinimum_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        final InvalidExpressionException exception = assertThrows(
                InvalidExpressionException.class,
                () -> new BetweenExpression(ConditionName.of("foo"), -1, 2, children)
        );

        assertEquals("Count of expression 'foo' must not be negative, but was -1", exception.getMessage());
    }

    @Test
    void givenMaximumLessThanMinimum_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        final InvalidExpressionException exception = assertThrows(
                InvalidExpressionException.class,
                () -> new BetweenExpression(ConditionName.of("foo"), 3, 2, children)
        );

        assertEquals("Maximum of expression 'foo' must not be less than its minimum, but was 2 (minimum 3)",
                exception.getMessage());
    }

    @Test
    void givenEqualMinimumAndMaximum_whenConstruct_thenAllowed() {
        assertEquals(2, new BetweenExpression(ConditionName.of("foo"), 2, 2, List.of()).maximum());
    }

    @Test
    void whenConstruct_thenRangeRetained() {

        final BetweenExpression expression = new BetweenExpression(ConditionName.of("foo"), 2, 4, List.of());

        assertEquals(2, expression.minimum());
        assertEquals(4, expression.maximum());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final BetweenExpression expression = new BetweenExpression(ConditionName.of("foo"), 1, 2, children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> BetweenExpression.unnamed(1, 2, (Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameIncludesRange() {
        assertEquals("Between 2 and 4", BetweenExpression.unnamed(2, 4, List.of()).name().toString());
        assertEquals("Between 2 and 4", BetweenExpression.unnamed(2, 4).name().toString());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndList_whenNamed_thenNameAndRangeAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);

        final BetweenExpression expression = BetweenExpression.named("foo", 1, 2, List.of(child));

        assertEquals("foo", expression.name().toString());
        assertEquals(1, expression.minimum());
        assertEquals(2, expression.maximum());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndRangeAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final BetweenExpression expression = BetweenExpression.named("foo", 1, 2, first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> BetweenExpression.named(null, 1, 2,
                Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameNameRangeAndChildren_whenEquals_thenEqualWithSameHashCode() {

        final Expression child = Expressions.contradiction();
        final BetweenExpression a = new BetweenExpression(ConditionName.of("foo"), 1, 2, List.of(child));
        final BetweenExpression b = new BetweenExpression(ConditionName.of("foo"), 1, 2, List.of(child));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentRange_whenEquals_thenNotEqual() {

        final Expression child = Expressions.contradiction();

        assertNotEquals(new BetweenExpression(ConditionName.of("foo"), 1, 2, List.of(child)), new BetweenExpression(ConditionName.of("foo"), 0, 2,
                List.of(child)));
        assertNotEquals(new BetweenExpression(ConditionName.of("foo"), 1, 2, List.of(child)), new BetweenExpression(ConditionName.of("foo"), 1, 3,
                List.of(child)));
    }

    @Test
    void givenDifferentName_whenEquals_thenNotEqual() {
        assertNotEquals(
                new BetweenExpression(ConditionName.of("foo"), 1, 3, List.of()),
                new BetweenExpression(ConditionName.of("bar"), 1, 3, List.of())
        );
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenNameAndRangeAndChildrenIncluded() {

        final Expression child = Expressions.contradiction();

        assertEquals(
                "BetweenExpression[name=foo, minimum=1, maximum=2, children=[" + child + "]]",
                new BetweenExpression(ConditionName.of("foo"), 1, 2, List.of(child)).toString()
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyChildrenAndRange_whenEvaluate_thenTrueOnlyWhenTrueCountIsInRange() {
        for (int minimum = 0; minimum <= 7; minimum++) {
            for (int maximum = minimum; maximum <= 8; maximum++) {

                final int min = minimum;
                final int max = maximum;

                forEachCombination(6, (children, trueCount) -> assertEquals(
                        trueCount >= min && trueCount <= max,
                        new BetweenExpression(ConditionName.of("B"), min, max, children).evaluate(defaults()).isTrue(),
                        () -> "between " + min + " and " + max + ": " + children
                ));
            }
        }
    }

    @Test
    void givenRange_whenEvaluate_thenRationaleStatesRange() {

        final Evaluation evaluation = between("B", 2, 4).evaluate(defaults());

        assertEquals("between 2 and 4 pass (inclusive)", evaluation.rationale().expected().toString());
        assertEquals("fewer than 2 or more than 4 pass", evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenSmallMinimum_whenEvaluate_thenNegatedRationaleSimplified() {
        assertEquals("none or more than 4 pass", between("B", 1, 4).evaluate(defaults()).rationale().negatedExpected().toString());
        assertEquals("more than 4 pass", between("B", 0, 4).evaluate(defaults()).rationale().negatedExpected().toString());
    }

    @Test
    void givenMaximumExceededBeforeEnd_whenEvaluate_thenTrueChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = between("B", 1, 2, t("a"), t("b"), t("c"), f("d")).evaluate(defaults());
        final Skipped d = skipped(evaluation, 3);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1), child(evaluation, 2));
        assertCause(d, child(evaluation, 0), child(evaluation, 1), child(evaluation, 2));
    }

    @Test
    void givenMinimumUnreachableBeforeEnd_whenEvaluate_thenFalseChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = between("B", 3, 4, f("a"), f("b"), t("c"), t("d")).evaluate(defaults());
        final Skipped c = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertCause(c, child(evaluation, 0), child(evaluation, 1));
    }

    @Test
    void givenCertainlyInsideBeforeEnd_whenEvaluate_thenTrueAndFalseChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = between("B", 1, 2, t("a"), f("b"), f("c"), f("d"), t("e")).evaluate(defaults());
        final Skipped e = skipped(evaluation, 4);
        final Evaluation[] cause = {child(evaluation, 0), child(evaluation, 1), child(evaluation, 2),
                child(evaluation, 3)};

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, cause);
        assertCause(e, cause);
    }

    @Test
    void givenZeroMinimumAndCertainlyInside_whenEvaluate_thenOnlyFalseChildrenAreCause() {

        final Evaluation evaluation = between("B", 0, 1, f("a"), f("b"), f("c"), t("d")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1), child(evaluation, 2));
        skipped(evaluation, 3);
    }

    @Test
    void givenMaximumAtLeastChildrenAndCertainlyInside_whenEvaluate_thenOnlyTrueChildrenAreCause() {

        final Evaluation evaluation = between("B", 2, 5, f("a"), t("b"), t("c"), f("d")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 1), child(evaluation, 2));
        skipped(evaluation, 3);
    }

    @Test
    void givenResultCertainBeforeEvaluation_whenEvaluate_thenEveryChildEvaluatedAndCauseIsSelf() {

        final Evaluation evaluation = between("B", 0, 5, t("a"), f("b")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTrue(skippedDescendants(evaluation).isEmpty());
    }
}
