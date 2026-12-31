package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.operator.CompoundEvaluator.Tally;
import io.github.libzeal.zeal.logic.test.CountingTest;
import io.github.libzeal.zeal.logic.test.TestExpressions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration.defaults;
import static io.github.libzeal.zeal.logic.operator.CompoundEvaluator.formatActual;
import static io.github.libzeal.zeal.logic.test.Arguments.listWithSingleNull;
import static io.github.libzeal.zeal.logic.test.CauseAssertions.*;
import static io.github.libzeal.zeal.logic.test.NamedExpressions.*;
import static org.junit.jupiter.api.Assertions.*;

class AndExpressionTest {

    private String name;
    private AndExpression expression;

    @BeforeEach
    void setUp() {

        name = "foo";

        expression = new AndExpression(ConditionName.of(name), List.of());
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = List.of();

        assertThrows(
                NullPointerException.class,
                () -> new AndExpression(null, children)
        );
    }

    @Test
    void givenNullExpressionList_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new AndExpression(ConditionName.of(name), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new AndExpression(ConditionName.of("foo"), children)
        );
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final AndExpression copied = new AndExpression(ConditionName.of(name), children);

        children.clear();

        assertEquals(List.of(child), copied.children());
    }

    // -------------------------------------------------------------------------
    // with
    // -------------------------------------------------------------------------

    @Test
    void givenNullListChildren_whenWithDefaultName_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> AndExpression.unnamed((List<Expression>) null)
        );
    }

    @Test
    void givenNullVarargsChildren_whenWithDefaultName_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> AndExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void givenNullChildEntry_whenWithDefaultName_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> AndExpression.unnamed(children)
        );
    }

    @Test
    void whenWithDefaultName_thenCorrectNameThrown() {

        final List<Expression> children = List.of();

        final Expression defaultNameExpression = AndExpression.unnamed(children);

        assertEquals(AndExpression.DEFAULT_NAME, defaultNameExpression.name().toString());
    }

    // -------------------------------------------------------------------------
    // name
    // -------------------------------------------------------------------------

    @Test
    void givenValidName_whenName_thenNameIsCorrect() {
        assertEquals(name, expression.name().toString());
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @Test
    void givenNoSubExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Evaluation evaluation = expression.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.all().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.all().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    @Test
    void givenOnePassingExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression subExpression = TestExpressions.expression(true);

        final Evaluation evaluation = new AndExpression(ConditionName.of(name), List.of(subExpression)).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.all().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.all().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(1, 0, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    @Test
    void givenOneFailingExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression subExpression = TestExpressions.expression(false);

        final Evaluation evaluation = new AndExpression(ConditionName.of(name), List.of(subExpression)).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.all().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.all().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 1, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    @Test
    void givenOneFailingExpressionBeforePassingExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final CountingTest passingSubExpression = new CountingTest(true);
        final Expression failingSubExpression = TestExpressions.expression(false);

        final List<Expression> children = List.of(failingSubExpression, passingSubExpression.expression());
        final Evaluation evaluation = new AndExpression(ConditionName.of(name), children).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.all().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.all().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 1, 1)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
        assertEquals(0, passingSubExpression.count());
    }

    @Test
    void givenOnePassingExpressionBeforeFailingExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression passingSubExpression = TestExpressions.expression(true);
        final CountingTest failingSubExpression = new CountingTest(false);

        final List<Expression> children = List.of(passingSubExpression, failingSubExpression.expression());
        final Evaluation evaluation = new AndExpression(ConditionName.of(name), children).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.all().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.all().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(1, 1, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
        assertEquals(1, failingSubExpression.count());
    }

    @Test
    void givenEmptyAnd_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = and("AND").evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "AND");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenAndWithAllTrue_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = and("AND", t("t1"), t("t2")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "AND");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenAndWithFalseInMiddle_whenEvaluate_thenCauseIsFirstFalseAndRemainingSkipped() {

        final Evaluation evaluation = and("AND", t("t1"), f("f2"), t("t3")).evaluate(defaults());
        final Evaluation f2 = child(evaluation, 1);
        final Skipped t3 = skipped(evaluation, 2);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, f2);
        assertTraces(evaluation, "AND -> f2");
        assertRootCauses(evaluation, f2);

        assertEquals("t3", t3.name().toString());
        assertCause(t3, f2);
        assertTraces(t3, "f2");
        assertRootCauses(t3, f2);
    }

    @Test
    void givenAndWithSingleFalse_whenEvaluate_thenCauseIsFalseChild() {

        final Evaluation evaluation = and("AND", f("f1")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0));
        assertTraces(evaluation, "AND -> f1");
    }

    @Test
    void givenAndWithFalseLast_whenEvaluate_thenCauseIsFalseChildOnly() {

        final Evaluation evaluation = and("AND", t("t1"), f("f2")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 1));
        assertTraces(evaluation, "AND -> f2");
    }

    @Test
    void givenAndOfTrueOrAndFalse_whenEvaluate_thenTraceFollowsFalseChild() {

        final Evaluation evaluation = and("AND", or("OR", f("f1"), t("t2")), f("f3")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertTraces(evaluation, "AND -> f3");
        assertTraces(child(evaluation, 0), "OR -> t2");
    }

    @Test
    void givenAndOfFalseOr_whenEvaluate_thenTraceEndsAtOr() {

        final Evaluation evaluation = and("AND", or("OR", f("f1"), f("f2")), t("t3")).evaluate(defaults());
        final Skipped t3 = skipped(evaluation, 1);

        assertFalse(evaluation.isTrue());
        assertTraces(evaluation, "AND -> OR");
        assertRootCauses(evaluation, child(evaluation, 0));

        assertCause(t3, child(evaluation, 0));
        assertTraces(t3, "OR");
        assertRootCauses(t3, child(evaluation, 0));
    }

    @Test
    void givenDeeplyNestedAnd_whenEvaluate_thenTraceReachesDeepestFalse() {

        final Evaluation evaluation = and(
                "AND1",
                and("AND2", t("t1"), and("AND3", t("t2"), f("f3"))),
                t("t4")
        ).evaluate(defaults());
        final Skipped t4 = skipped(evaluation, 1);

        assertFalse(evaluation.isTrue());
        assertTraces(evaluation, "AND1 -> AND2 -> AND3 -> f3");
        assertRootCauses(evaluation, child(evaluation, 0, 1, 1));
        assertTraces(t4, "AND2 -> AND3 -> f3");
    }

    @Test
    void givenAndOfNegatedTrueOr_whenEvaluate_thenTraceReachesTrueRootCause() {

        final Evaluation evaluation = and("AND", not("NOT", or("OR", f("f1"), t("t2"))), t("t3")).evaluate(defaults());
        final Skipped t3 = skipped(evaluation, 1);

        assertFalse(evaluation.isTrue());
        assertTraces(evaluation, "AND -> NOT -> OR -> t2");
        assertTrue(evaluation.cause().rootCauses().getFirst().isTrue());
        assertTraces(t3, "NOT -> OR -> t2");
    }

    @Test
    void givenMixedTree_whenEvaluate_thenTracesEndAtDecidingCompound() {

        final Evaluation evaluation = and(
                "AND1",
                or("OR", f("f1"), and("AND2", t("t2"), f("f3"), t("t4"))),
                not("NOT", t("t5"))
        ).evaluate(defaults());
        final Evaluation or = child(evaluation, 0);
        final Evaluation f3 = child(evaluation, 0, 1, 1);
        final Skipped t4 = skipped(evaluation, 0, 1, 2);
        final Skipped not = skipped(evaluation, 1);
        final List<Skipped> descendants = skippedDescendants(evaluation);

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, or);
        assertTraces(evaluation, "AND1 -> OR");
        assertRootCauses(evaluation, or);

        assertCause(t4, f3);
        assertTraces(t4, "f3");

        assertCause(not, or);
        assertTraces(not, "OR");

        assertEquals(List.of("t4", "NOT", "t5"), descendants.stream().map(skipped -> skipped.name().toString()).toList());
        assertCause(descendants.get(2), or);
        assertTraces(descendants.get(2), "OR");
    }

    @Test
    void givenSkippedCompound_whenEvaluate_thenEveryDescendantIsCausedByDecider() {

        final Evaluation evaluation = and(
                "AND1",
                f("f1"),
                or("OR", t("t2"), and("AND2", t("t3"), t("t4")))
        ).evaluate(defaults());
        final Evaluation f1 = child(evaluation, 0);
        final List<Skipped> descendants = skippedDescendants(evaluation);

        assertTraces(evaluation, "AND1 -> f1");
        assertEquals(List.of("OR", "t2", "AND2", "t3", "t4"), descendants.stream().map(skipped -> skipped.name().toString()).toList());

        for (final Skipped descendant : descendants) {
            assertCause(descendant, f1);
            assertTraces(descendant, "f1");
            assertRootCauses(descendant, f1);
        }
    }

    @Test
    void givenSkippedNot_whenEvaluate_thenNotAndWrappedAreCausedByDecider() {

        final Evaluation evaluation = and("AND", f("f1"), not("NOT", t("t2"))).evaluate(defaults());
        final Evaluation f1 = child(evaluation, 0);
        final List<Skipped> descendants = skippedDescendants(evaluation);

        assertEquals(List.of("NOT", "t2"), descendants.stream().map(skipped -> skipped.name().toString()).toList());
        assertCause(descendants.get(0), f1);
        assertCause(descendants.get(1), f1);
    }

    @Test
    void givenFalseBeforeRemainingChildren_whenEvaluate_thenRemainingChildrenAreSkippedInOrder() {

        final Evaluation evaluation = and("AND", t("t1"), f("f2"), t("t3"), f("f4")).evaluate(defaults());
        final CompoundEvaluation compound = assertInstanceOf(CompoundEvaluation.class, evaluation);

        assertEquals(List.of(child(evaluation, 0), child(evaluation, 1)), compound.evaluated());
        assertEquals("t3", skipped(evaluation, 2).name().toString());
        assertEquals("f4", skipped(evaluation, 3).name().toString());
    }

    // -------------------------------------------------------------------------
    // children
    // -------------------------------------------------------------------------

    @Test
    void givenExpression_whenModifyChildren_thenExceptionThrown() {

        final List<Expression> children = expression.children();
        final Expression child = TestExpressions.tautology();

        assertThrows(
                UnsupportedOperationException.class,
                () -> children.add(child)
        );
    }

    // -------------------------------------------------------------------------
    // unnamed
    // -------------------------------------------------------------------------

    @Test
    void givenListOfExpressionSubtype_whenUnnamed_thenChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final AndExpression expression = AndExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final AndExpression expression = AndExpression.named("foo", children);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final AndExpression expression = AndExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> AndExpression.named(null, Expressions.of(() -> true)));
    }
}
