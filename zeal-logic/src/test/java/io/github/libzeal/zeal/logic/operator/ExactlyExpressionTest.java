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

class ExactlyExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new ExactlyExpression(null, 1, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new ExactlyExpression(ConditionName.of("foo"), 1, null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new ExactlyExpression(ConditionName.of("foo"), 1, children));
    }

    @Test
    void givenNegativeCount_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        final InvalidExpressionException exception = assertThrows(
                InvalidExpressionException.class,
                () -> new ExactlyExpression(ConditionName.of("foo"), -1, children)
        );

        assertEquals("Count of expression 'foo' must not be negative, but was -1", exception.getMessage());
    }

    @Test
    void whenConstruct_thenCountRetained() {
        assertEquals(2, new ExactlyExpression(ConditionName.of("foo"), 2, List.of()).count());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final ExactlyExpression expression = new ExactlyExpression(ConditionName.of("foo"), 1, children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeCount_whenUnnamed_thenExceptionThrown() {
        assertThrows(InvalidExpressionException.class, () -> ExactlyExpression.unnamed(-1));
    }

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ExactlyExpression.unnamed(1, (Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameIncludesCount() {
        assertEquals("Exactly 2", ExactlyExpression.unnamed(2, List.of()).name().toString());
        assertEquals("Exactly 2", ExactlyExpression.unnamed(2).name().toString());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndList_whenNamed_thenNameAndCountAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);

        final ExactlyExpression expression = ExactlyExpression.named("foo", 1, List.of(child));

        assertEquals("foo", expression.name().toString());
        assertEquals(1, expression.count());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndCountAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final ExactlyExpression expression = ExactlyExpression.named("foo", 1, first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(1, expression.count());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> ExactlyExpression.named(null, 1, Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // equals
    // -------------------------------------------------------------------------

    @Test
    void givenSameNameAndCountAndChildren_whenEquals_thenEqualWithSameHashCode() {

        final Expression child = Expressions.contradiction();
        final ExactlyExpression a = new ExactlyExpression(ConditionName.of("foo"), 1, List.of(child));
        final ExactlyExpression b = new ExactlyExpression(ConditionName.of("foo"), 1, List.of(child));

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    void givenDifferentCount_whenEquals_thenNotEqual() {

        final Expression child = Expressions.contradiction();

        assertNotEquals(new ExactlyExpression(ConditionName.of("foo"), 1, List.of(child)), new ExactlyExpression(ConditionName.of("foo"), 2, List.of(child)));
    }

    @Test
    void givenDifferentName_whenEquals_thenNotEqual() {
        assertNotEquals(
                new ExactlyExpression(ConditionName.of("foo"), 1, List.of()),
                new ExactlyExpression(ConditionName.of("bar"), 1, List.of())
        );
    }

    // -------------------------------------------------------------------------
    // toString
    // -------------------------------------------------------------------------

    @Test
    void whenToString_thenNameAndCountAndChildrenIncluded() {

        final Expression child = Expressions.contradiction();

        assertEquals(
                "ExactlyExpression[name=foo, count=1, children=[" + child + "]]",
                new ExactlyExpression(ConditionName.of("foo"), 1, List.of(child)).toString()
        );
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyChildrenAndCount_whenEvaluate_thenTrueOnlyWhenExactlyCountAreTrue() {
        for (int count = 0; count <= 7; count++) {

            final int k = count;

            forEachCombination(6, (children, trueCount) -> assertEquals(
                    trueCount == k,
                    new ExactlyExpression(ConditionName.of("E"), k, children).evaluate(defaults()).isTrue(),
                    () -> "count " + k + ": " + children
            ));
        }
    }

    @Test
    void givenCount_whenEvaluate_thenRationaleIncludesCount() {

        final Evaluation evaluation = exactly("E", 2).evaluate(defaults());

        assertEquals("exactly 2 pass", evaluation.rationale().expected().toString());
        assertEquals("fewer than 2 or more than 2 pass", evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenCountExceededBeforeEnd_whenEvaluate_thenTrueChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = exactly("E", 1, t("a"), t("b"), f("c")).evaluate(defaults());
        final Skipped c = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertCause(c, child(evaluation, 0), child(evaluation, 1));
    }

    @Test
    void givenCountUnreachableBeforeEnd_whenEvaluate_thenFalseChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = exactly("E", 3, f("a"), f("b"), t("c"), t("d")).evaluate(defaults());
        final Skipped c = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertCause(c, child(evaluation, 0), child(evaluation, 1));
    }

    @Test
    void givenCountReached_whenEvaluate_thenEveryChildEvaluated() {

        final Evaluation evaluation = exactly("E", 1, t("a"), f("b"), f("c")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTrue(skippedDescendants(evaluation).isEmpty());
    }

    @Test
    void givenNoChildren_whenEvaluate_thenTrueOnlyForZeroCount() {
        assertTrue(exactly("E", 0).evaluate(defaults()).isTrue());
        assertFalse(exactly("E", 1).evaluate(defaults()).isTrue());
    }

    @Test
    void givenCountOfOne_whenEvaluate_thenRationaleUsesSingularVerb() {

        final Evaluation evaluation = exactly("E", 1).evaluate(defaults());

        assertEquals("exactly 1 passes", evaluation.rationale().expected().toString());
        assertEquals("none or more than 1 pass", evaluation.rationale().negatedExpected().toString());
    }

    @Test
    void givenCountOfZero_whenEvaluate_thenNegatedRationaleIsAtLeastOne() {
        assertEquals("at least one passes", exactly("E", 0).evaluate(defaults()).rationale().negatedExpected().toString());
    }
}
