package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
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

class MinorityExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new MinorityExpression(null, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new MinorityExpression(ConditionName.of("foo"), null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new MinorityExpression(ConditionName.of("foo"), children));
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final MinorityExpression expression = new MinorityExpression(ConditionName.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> MinorityExpression.unnamed((Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals("Minority", MinorityExpression.unnamed(List.of()).name().toString());
        assertEquals("Minority", MinorityExpression.unnamed().name().toString());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndList_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);

        final MinorityExpression expression = MinorityExpression.named("foo", List.of(child));

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final MinorityExpression expression = MinorityExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> MinorityExpression.named(null, Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyChildren_whenEvaluate_thenTrueOnlyWhenFewerThanHalfAreTrue() {
        forEachCombination(6, (children, trueCount) -> assertEquals(
                2 * trueCount < children.size(),
                new MinorityExpression(ConditionName.of("M"), children).evaluate(defaults()).isTrue(),
                children::toString
        ));
    }

    @Test
    void givenNoChildren_whenEvaluate_thenFalseAndCauseIsSelf() {

        final Evaluation evaluation = minority("M").evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(Criterion.fewerThanHalf(5).expected().toString(), evaluation.rationale().expected().toString());
        assertEquals(Criterion.fewerThanHalf(5).negatedExpected().toString(), evaluation.rationale().negatedExpected().toString());
        assertCauseIsSelf(evaluation);
    }

    @Test
    void givenTie_whenEvaluate_thenFalse() {
        assertFalse(minority("M", t("a"), f("b")).evaluate(defaults()).isTrue());
        assertFalse(minority("M", t("a"), t("b"), f("c"), f("d")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenHalfTrueBeforeEnd_whenEvaluate_thenTrueChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = minority("M", t("a"), t("b"), f("c"), f("d")).evaluate(defaults());
        final Skipped c = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertCause(c, child(evaluation, 0), child(evaluation, 1));
    }

    @Test
    void givenMoreThanHalfFalseBeforeEnd_whenEvaluate_thenFalseChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = minority("M", f("a"), f("b"), f("c"), t("d")).evaluate(defaults());
        final Skipped d = skipped(evaluation, 3);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1), child(evaluation, 2));
        assertCause(d, child(evaluation, 0), child(evaluation, 1), child(evaluation, 2));
    }
}
