package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.formatActual;
import static io.github.libzeal.zeal.logic.test.Arguments.listWithSingleNull;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.Combinations.forEachCombination;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class ThresholdExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new ThresholdExpression(null, 1, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ThresholdExpression(ConditionName.of("foo"), 1, null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new ThresholdExpression(ConditionName.of("foo"), 1, children));
    }

    @Test
    void givenNegativeThreshold_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        final InvalidExpressionException exception = assertThrows(
                InvalidExpressionException.class,
                () -> new ThresholdExpression(ConditionName.of("foo"), -1, children)
        );

        assertEquals("Count of expression 'foo' must not be negative, but was -1", exception.getMessage());
    }

    @Test
    void whenConstruct_thenThresholdRetained() {
        assertEquals(2, new ThresholdExpression(ConditionName.of("foo"), 2, List.of()).threshold());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final ThresholdExpression expression = new ThresholdExpression(ConditionName.of("foo"), 1, children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeThreshold_whenUnnamed_thenExceptionThrown() {
        assertThrows(InvalidExpressionException.class, () -> ThresholdExpression.unnamed(-1));
    }

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ThresholdExpression.unnamed(1, (Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameIncludesThreshold() {
        assertEquals("Threshold 2", ThresholdExpression.unnamed(2, List.of()).name().toString());
        assertEquals("Threshold 2", ThresholdExpression.unnamed(2).name().toString());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndList_whenNamed_thenNameAndThresholdAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);

        final ThresholdExpression expression = ThresholdExpression.named("foo", 1, List.of(child));

        assertEquals("foo", expression.name().toString());
        assertEquals(1, expression.threshold());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndThresholdAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final ThresholdExpression expression = ThresholdExpression.named("foo", 1, first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(1, expression.threshold());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ThresholdExpression.named(null, 1, Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameNameAndThresholdAndChildren_whenEquals_thenEqualWithSameHashCode() {

        final Expression child = Expressions.contradiction();
        final ThresholdExpression a = new ThresholdExpression(ConditionName.of("foo"), 1, List.of(child));
        final ThresholdExpression b = new ThresholdExpression(ConditionName.of("foo"), 1, List.of(child));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentThreshold_whenEquals_thenNotEqual() {

        final Expression child = Expressions.contradiction();

        assertNotEquals(new ThresholdExpression(ConditionName.of("foo"), 1, List.of(child)), new ThresholdExpression(ConditionName.of("foo"), 2, List.of(child)));
    }

    @Test
    void givenDifferentName_whenEquals_thenNotEqual() {
        assertNotEquals(
                new ThresholdExpression(ConditionName.of("foo"), 1, List.of()),
                new ThresholdExpression(ConditionName.of("bar"), 1, List.of())
        );
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenNameAndThresholdAndChildrenIncluded() {

        final Expression child = Expressions.contradiction();

        assertEquals(
                "ThresholdExpression[name=foo, threshold=1, children=[" + child + "]]",
                new ThresholdExpression(ConditionName.of("foo"), 1, List.of(child)).toString()
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyChildrenAndThreshold_whenEvaluate_thenTrueOnlyWhenAtLeastThresholdAreTrue() {
        for (int threshold = 0; threshold <= 7; threshold++) {

            final int k = threshold;

            forEachCombination(6, (children, trueCount) -> assertEquals(
                    trueCount >= k,
                    new ThresholdExpression(ConditionName.of("T"), k, children).evaluate(defaults()).isTrue(),
                    () -> "threshold " + k + ": " + children
            ));
        }
    }

    @Test
    void givenThreshold_whenEvaluate_thenRationaleIncludesThreshold() {

        final Evaluation evaluation = atLeast("T", 2).evaluate(defaults());

        assertEquals("at least 2 pass", evaluation.rationale().expected().toString());
        assertEquals("fewer than 2 pass", evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenThresholdReachedBeforeEnd_whenEvaluate_thenTrueChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = atLeast("T", 2, t("a"), f("b"), t("c"), f("d"), t("e")).evaluate(defaults());
        final Skipped d = skipped(evaluation, 3);
        final Skipped e = skipped(evaluation, 4);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 2));
        assertCause(d, child(evaluation, 0), child(evaluation, 2));
        assertCause(e, child(evaluation, 0), child(evaluation, 2));
        assertEquals(formatActual(new Tally(2, 1, 2)), evaluation.rationale().actual().toString());
    }

    @Test
    void givenThresholdUnreachableBeforeEnd_whenEvaluate_thenFalseChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = atLeast("T", 3, f("a"), f("b"), t("c"), t("d")).evaluate(defaults());
        final Skipped c = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertCause(c, child(evaluation, 0), child(evaluation, 1));
    }

    @Test
    void givenZeroThreshold_whenEvaluate_thenTrueAndEveryChildEvaluated() {

        final Evaluation evaluation = atLeast("T", 0, f("a"), f("b")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTrue(skippedDescendants(evaluation).isEmpty());
    }

    @Test
    void givenThresholdGreaterThanChildren_whenEvaluate_thenFalseAndEveryChildEvaluated() {

        final Evaluation evaluation = atLeast("T", 3, t("a"), f("b")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTrue(skippedDescendants(evaluation).isEmpty());
    }

    @Test
    void givenThresholdOfOne_whenEvaluate_thenRationaleUsesSingularVerb() {

        final Evaluation evaluation = atLeast("T", 1).evaluate(defaults());

        assertEquals("at least 1 passes", evaluation.rationale().expected().toString());
        assertEquals("none pass", evaluation.rationale().negatedExpected().toString());
    }
}
