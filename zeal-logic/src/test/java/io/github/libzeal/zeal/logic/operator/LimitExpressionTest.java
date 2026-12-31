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

class LimitExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new LimitExpression(null, 1, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new LimitExpression(ConditionName.of("foo"), 1, null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new LimitExpression(ConditionName.of("foo"), 1, children));
    }

    @Test
    void givenNegativeLimit_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        final InvalidExpressionException exception = assertThrows(
                InvalidExpressionException.class,
                () -> new LimitExpression(ConditionName.of("foo"), -1, children)
        );

        assertEquals("Count of expression 'foo' must not be negative, but was -1", exception.getMessage());
    }

    @Test
    void whenConstruct_thenLimitRetained() {
        assertEquals(2, new LimitExpression(ConditionName.of("foo"), 2, List.of()).limit());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final LimitExpression expression = new LimitExpression(ConditionName.of("foo"), 1, children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeLimit_whenUnnamed_thenExceptionThrown() {
        assertThrows(InvalidExpressionException.class, () -> LimitExpression.unnamed(-1));
    }

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> LimitExpression.unnamed(1, (Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameIncludesLimit() {
        assertEquals("Limit 2", LimitExpression.unnamed(2, List.of()).name().toString());
        assertEquals("Limit 2", LimitExpression.unnamed(2).name().toString());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndList_whenNamed_thenNameAndLimitAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);

        final LimitExpression expression = LimitExpression.named("foo", 1, List.of(child));

        assertEquals("foo", expression.name().toString());
        assertEquals(1, expression.limit());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndLimitAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final LimitExpression expression = LimitExpression.named("foo", 1, first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(1, expression.limit());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> LimitExpression.named(null, 1, Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameNameAndLimitAndChildren_whenEquals_thenEqualWithSameHashCode() {

        final Expression child = Expressions.contradiction();
        final LimitExpression a = new LimitExpression(ConditionName.of("foo"), 1, List.of(child));
        final LimitExpression b = new LimitExpression(ConditionName.of("foo"), 1, List.of(child));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentLimit_whenEquals_thenNotEqual() {

        final Expression child = Expressions.contradiction();

        assertNotEquals(new LimitExpression(ConditionName.of("foo"), 1, List.of(child)), new LimitExpression(ConditionName.of("foo"), 2, List.of(child)));
    }

    @Test
    void givenDifferentName_whenEquals_thenNotEqual() {
        assertNotEquals(
                new LimitExpression(ConditionName.of("foo"), 1, List.of()),
                new LimitExpression(ConditionName.of("bar"), 1, List.of())
        );
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenNameAndLimitAndChildrenIncluded() {

        final Expression child = Expressions.contradiction();

        assertEquals(
                "LimitExpression[name=foo, limit=1, children=[" + child + "]]",
                new LimitExpression(ConditionName.of("foo"), 1, List.of(child)).toString()
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyChildrenAndLimit_whenEvaluate_thenTrueOnlyWhenAtMostLimitAreTrue() {
        for (int limit = 0; limit <= 7; limit++) {

            final int k = limit;

            forEachCombination(6, (children, trueCount) -> assertEquals(
                    trueCount <= k,
                    new LimitExpression(ConditionName.of("L"), k, children).evaluate(defaults()).isTrue(),
                    () -> "limit " + k + ": " + children
            ));
        }
    }

    @Test
    void givenLimit_whenEvaluate_thenRationaleIncludesLimit() {

        final Evaluation evaluation = atMost("L", 2).evaluate(defaults());

        assertEquals("at most 2 pass", evaluation.rationale().expected().toString());
        assertEquals("more than 2 pass", evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenLimitExceededBeforeEnd_whenEvaluate_thenTrueChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = atMost("L", 1, t("a"), f("b"), t("c"), t("d")).evaluate(defaults());
        final Skipped d = skipped(evaluation, 3);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 2));
        assertCause(d, child(evaluation, 0), child(evaluation, 2));
    }

    @Test
    void givenLimitNoLongerExceedableBeforeEnd_whenEvaluate_thenFalseChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = atMost("L", 1, f("a"), f("b"), f("c"), t("d")).evaluate(defaults());
        final Skipped d = skipped(evaluation, 3);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1), child(evaluation, 2));
        assertCause(d, child(evaluation, 0), child(evaluation, 1), child(evaluation, 2));
    }

    @Test
    void givenLimitAtLeastChildren_whenEvaluate_thenTrueAndEveryChildEvaluated() {

        final Evaluation evaluation = atMost("L", 2, t("a"), t("b")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTrue(skippedDescendants(evaluation).isEmpty());
    }

    @Test
    void givenNoChildren_whenEvaluate_thenTrue() {
        assertTrue(atMost("L", 0).evaluate(defaults()).isTrue());
    }

    @Test
    void givenLimitOfOne_whenEvaluate_thenRationaleUsesSingularVerb() {

        final Evaluation evaluation = atMost("L", 1).evaluate(defaults());

        assertEquals("at most 1 passes", evaluation.rationale().expected().toString());
        assertEquals("more than 1 pass", evaluation.rationale().negatedExpected().toString());
    }
}
