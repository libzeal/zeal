package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.BooleanExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.formatActual;
import static io.github.libzeal.zeal.logic.test.Arguments.listWithSingleNull;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.Combinations.forEachCombination;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class UnanimityExpressionTest {

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(NullPointerException.class, () -> new UnanimityExpression(null, children));
    }

    @Test
    void givenNullChildren_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new UnanimityExpression(Names.of("foo"), null));
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(NullPointerException.class, () -> new UnanimityExpression(Names.of("foo"), children));
    }

    @Test
    void givenNullVarargsChildren_whenUnnamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> UnanimityExpression.unnamed((Expression[]) null));
    }

    @Test
    void whenUnnamed_thenDefaultNameUsed() {
        assertEquals("Unanimous", UnanimityExpression.unnamed(List.of()).name().text());
        assertEquals("Unanimous", UnanimityExpression.unnamed().name().text());
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final UnanimityExpression expression = new UnanimityExpression(Names.of("foo"), children);

        children.clear();

        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndList_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression child = new BooleanExpression(() -> true);

        final UnanimityExpression expression = UnanimityExpression.named("foo", List.of(child));

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final BooleanExpression first = new BooleanExpression(() -> true);
        final BooleanExpression second = new BooleanExpression(() -> false);

        final UnanimityExpression expression = UnanimityExpression.named("foo", first, second);

        assertEquals("foo", expression.name().text());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> UnanimityExpression.named(null, new BooleanExpression(() -> true)));
    }

    @Test
    void givenAnyChildren_whenEvaluate_thenTrueOnlyWhenAllAgree() {
        forEachCombination(6, (children, trueCount) -> assertEquals(
                trueCount == 0 || trueCount == children.size(),
                new UnanimityExpression(Names.of("U"), children).evaluate().isTrue(),
                children::toString
        ));
    }

    @Test
    void givenNoChildren_whenEvaluate_thenTrueAndCauseIsSelf() {

        final Evaluation evaluation = unanimous("U").evaluate();

        assertTrue(evaluation.isTrue());
        assertEquals(UnanimityExpression.EXPECTED, evaluation.rationale().expected().text());
        assertEquals(UnanimityExpression.NEGATED_EXPECTED, evaluation.rationale().negatedExpected().text());
        assertCauseIsSelf(evaluation);
    }

    @Test
    void givenAllAgree_whenEvaluate_thenTrueAndCauseIsSelf() {

        final Evaluation allTrue = unanimous("U", t("a"), t("b"), t("c")).evaluate();
        final Evaluation allFalse = unanimous("U", f("a"), f("b"), f("c")).evaluate();

        assertTrue(allTrue.isTrue());
        assertTrue(allFalse.isTrue());
        assertCauseIsSelf(allTrue);
        assertCauseIsSelf(allFalse);
    }

    @Test
    void givenDisagreement_whenEvaluate_thenFirstAndDisagreeingChildAreCauseAndRestSkipped() {

        final Evaluation evaluation = unanimous("U", t("a"), t("b"), f("c"), t("d")).evaluate();
        final Skipped d = skipped(evaluation, 3);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 2));
        assertCause(d, child(evaluation, 0), child(evaluation, 2));
        assertEquals(formatActual(new Tally(2, 1, 1)), evaluation.rationale().actual().text());
    }

    @Test
    void givenDisagreementFromFalse_whenEvaluate_thenFirstAndDisagreeingChildAreCause() {

        final Evaluation evaluation = unanimous("U", f("a"), t("b")).evaluate();

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0), child(evaluation, 1));
    }
}
