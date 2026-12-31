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

class UnanimityExpressionTest {

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new UnanimityExpression(null, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new UnanimityExpression(ConditionName.of("foo"), null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new UnanimityExpression(ConditionName.of("foo"), children));
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final UnanimityExpression expression = new UnanimityExpression(ConditionName.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> UnanimityExpression.unnamed((Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals("Unanimous", UnanimityExpression.unnamed(List.of()).name().toString());
        assertEquals("Unanimous", UnanimityExpression.unnamed().name().toString());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndList_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);

        final UnanimityExpression expression = UnanimityExpression.named("foo", List.of(child));

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final UnanimityExpression expression = UnanimityExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> UnanimityExpression.named(null, Expressions.of(() -> true)));
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenAnyChildren_whenEvaluate_thenTrueOnlyWhenAllAgree() {
        forEachCombination(6, (children, trueCount) -> assertEquals(
                trueCount == 0 || trueCount == children.size(),
                new UnanimityExpression(ConditionName.of("U"), children).evaluate(defaults()).isTrue(),
                children::toString
        ));
    }

    @Test
    void givenNoChildren_whenEvaluate_thenTrueAndCauseIsSelf() {

        final Evaluation evaluation = unanimous("U").evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertEquals(Criterion.unanimous().expected().toString(), evaluation.rationale().expected().toString());
        assertEquals(Criterion.unanimous().negatedExpected().toString(), evaluation.rationale().negatedExpected().toString());
        assertCauseIsSelf(evaluation);
    }

    @Test
    void givenAllAgree_whenEvaluate_thenTrueAndCauseIsSelf() {

        final Evaluation allTrue = unanimous("U", t("a"), t("b"), t("c")).evaluate(defaults());
        final Evaluation allFalse = unanimous("U", f("a"), f("b"), f("c")).evaluate(defaults());

        assertTrue(allTrue.isTrue());
        assertTrue(allFalse.isTrue());
        assertCauseIsSelf(allTrue);
        assertCauseIsSelf(allFalse);
    }

    @Test
    void givenDisagreement_whenEvaluate_thenFirstAndDisagreeingChildAreCauseAndRestSkipped() {

        final Evaluation evaluation = unanimous("U", t("a"), t("b"), f("c"), t("d")).evaluate(defaults());
        final Skipped d = skipped(evaluation, 3);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 2));
        assertCause(d, child(evaluation, 0), child(evaluation, 2));
        assertEquals(formatActual(new Tally(2, 1, 1)), evaluation.rationale().actual().toString());
    }

    @Test
    void givenDisagreementFromFalse_whenEvaluate_thenFirstAndDisagreeingChildAreCause() {

        final Evaluation evaluation = unanimous("U", f("a"), t("b")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
    }
}
