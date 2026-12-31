package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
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

class MajorityExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new MajorityExpression(null, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new MajorityExpression(ConditionName.of("foo"), null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new MajorityExpression(ConditionName.of("foo"), children));
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final MajorityExpression expression = new MajorityExpression(ConditionName.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> MajorityExpression.unnamed((Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals("Majority", MajorityExpression.unnamed(List.of()).name().toString());
        assertEquals("Majority", MajorityExpression.unnamed().name().toString());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndList_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);

        final MajorityExpression expression = MajorityExpression.named("foo", List.of(child));

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final MajorityExpression expression = MajorityExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> MajorityExpression.named(null, Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyChildren_whenEvaluate_thenTrueOnlyWhenMoreThanHalfAreTrue() {
        forEachCombination(6, (children, trueCount) -> assertEquals(
                2 * trueCount > children.size(),
                new MajorityExpression(ConditionName.of("M"), children).evaluate(defaults()).isTrue(),
                children::toString
        ));
    }

    @Test
    void givenNoChildren_whenEvaluate_thenFalseAndCauseIsSelf() {

        final Evaluation evaluation = majority("M").evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertEquals(Criterion.moreThanHalf(5).expected().toString(), evaluation.rationale().expected().toString());
        assertEquals(Criterion.moreThanHalf(5).negatedExpected().toString(), evaluation.rationale().negatedExpected().toString());
        assertCauseIsSelf(evaluation);
    }

    @Test
    void givenTie_whenEvaluate_thenFalse() {
        assertFalse(majority("M", t("a"), f("b")).evaluate(defaults()).isTrue());
        assertFalse(majority("M", t("a"), t("b"), f("c"), f("d")).evaluate(defaults()).isTrue());
    }

    @Test
    void givenMoreThanHalfTrueBeforeEnd_whenEvaluate_thenTrueChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = majority("M", t("a"), f("b"), t("c"), t("d"), f("e")).evaluate(defaults());
        final Skipped e = skipped(evaluation, 4);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 2), child(evaluation, 3));
        assertCause(e, child(evaluation, 0), child(evaluation, 2), child(evaluation, 3));
        assertEquals(formatActual(new Tally(3, 1, 1)), evaluation.rationale().actual().toString());
    }

    @Test
    void givenHalfFalseBeforeEnd_whenEvaluate_thenFalseChildrenAreCauseAndRestSkipped() {

        final Evaluation evaluation = majority("M", f("a"), f("b"), t("c"), t("d")).evaluate(defaults());
        final Skipped c = skipped(evaluation, 2);
        final Skipped d = skipped(evaluation, 3);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
        assertCause(c, child(evaluation, 0), child(evaluation, 1));
        assertCause(d, child(evaluation, 0), child(evaluation, 1));
    }
}
