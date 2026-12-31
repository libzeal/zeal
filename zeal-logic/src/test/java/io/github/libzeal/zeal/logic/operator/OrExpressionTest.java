package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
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

class OrExpressionTest {

    private String name;
    private OrExpression expression;

    @BeforeEach
    void setUp() {

        name = "foo";

        expression = new OrExpression(ConditionName.of(name), List.of());
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullName_whenConstruct_thenExceptionThrown() {

        final List<Expression> list = List.of();

        assertThrows(
                NullPointerException.class,
                () -> new OrExpression(null, list)
        );
    }

    @Test
    void givenNullPredicateList_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new OrExpression(ConditionName.of(name), null)
        );
    }

    @Test
    void givenNullChildEntry_whenConstruct_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> new OrExpression(ConditionName.of("foo"), children)
        );
    }

    @Test
    void givenMutableChildren_whenConstruct_thenChildrenAreCopied() {

        final Expression child = TestExpressions.tautology();
        final List<Expression> children = new ArrayList<>(List.of(child));

        final OrExpression copied = new OrExpression(ConditionName.of(name), children);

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
                () -> OrExpression.unnamed((List<Expression>) null)
        );
    }

    @Test
    void givenNullVarargsChildren_whenWithDefaultName_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> OrExpression.unnamed((Expression[]) null)
        );
    }

    @Test
    void givenNullChildEntry_whenWithDefaultName_thenExceptionThrown() {

        final List<Expression> children = listWithSingleNull();

        assertThrows(
                NullPointerException.class,
                () -> OrExpression.unnamed(children)
        );
    }

    @Test
    void whenWithDefaultName_thenCorrectNameThrown() {

        final List<Expression> children = List.of();

        final Expression defaultNameExpression = OrExpression.unnamed(children);

        assertEquals(OrExpression.DEFAULT_NAME, defaultNameExpression.name().toString());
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
    void givenNoSubPredicate_whenEvaluate_thenEvaluationIsCorrect() {

        final Evaluation evaluation = expression.evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.any().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.any().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 0, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    @Test
    void givenOnePassingExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression subPredicate = TestExpressions.tautology();

        final Evaluation evaluation = new OrExpression(ConditionName.of(name), List.of(subPredicate)).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.any().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.any().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(1, 0, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    @Test
    void givenOneFailingExpression_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression subPredicate = TestExpressions.expression(false);

        final Evaluation evaluation = new OrExpression(ConditionName.of(name), List.of(subPredicate)).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertFalse(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.any().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.any().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(0, 1, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
    }

    @Test
    void givenOneFailingPredicateBeforePassingPredicate_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression passingSubPredicate = TestExpressions.expression(true);
        final CountingTest failingSubPredicate = new CountingTest(false);

        final List<Expression> children = List.of(failingSubPredicate.expression(), passingSubPredicate);
        final Evaluation evaluation = new OrExpression(ConditionName.of(name), children).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.any().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.any().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(1, 1, 0)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
        assertEquals(1, failingSubPredicate.count());
    }

    @Test
    void givenOnePassingPredicateBeforeFailingPredicate_whenEvaluate_thenEvaluationIsCorrect() {

        final Expression passingSubPredicate = TestExpressions.expression(true);
        final CountingTest failingSubPredicate = new CountingTest(false);

        final List<Expression> children = List.of(passingSubPredicate, failingSubPredicate.expression());
        final Evaluation evaluation = new OrExpression(ConditionName.of(name), children).evaluate(defaults());
        final Rationale rationale = evaluation.rationale();

        assertTrue(evaluation.isTrue());
        assertEquals(name, evaluation.name().toString());
        assertEquals(Criterion.any().expected().toString(), rationale.expected().toString());
        assertEquals(Criterion.any().negatedExpected().toString(), rationale.negatedExpected().toString());
        assertEquals(formatActual(new Tally(1, 0, 1)), rationale.actual().toString());
        assertFalse(rationale.hint().isPresent());
        assertEquals(0, failingSubPredicate.count());
    }

    @Test
    void givenEmptyOr_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = or("OR").evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "OR");
    }

    @Test
    void givenOrWithAllFalse_whenEvaluate_thenCauseIsSelf() {

        final Evaluation evaluation = or("OR", f("f1"), f("f2")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCauseIsSelf(evaluation);
        assertTraces(evaluation, "OR");
        assertRootCauses(evaluation, evaluation);
    }

    @Test
    void givenOrWithOneFalseChild_whenEvaluate_thenCauseIsChild() {

        final Evaluation evaluation = or("OR", f("f1")).evaluate(defaults());

        assertFalse(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 0));
        assertTraces(evaluation, "OR -> f1");
        assertRootCauses(evaluation, child(evaluation, 0));
    }

    @Test
    void givenOrWithTrueInMiddle_whenEvaluate_thenCauseIsFirstTrueAndRemainingSkipped() {

        final Evaluation evaluation = or("OR", f("f1"), t("t2"), f("f3")).evaluate(defaults());
        final Evaluation t2 = child(evaluation, 1);
        final Skipped f3 = skipped(evaluation, 2);

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, t2);
        assertTraces(evaluation, "OR -> t2");

        assertEquals("f3", f3.name().toString());
        assertCause(f3, t2);
        assertTraces(f3, "t2");
    }

    @Test
    void givenOrWithTrueLast_whenEvaluate_thenCauseIsTrueChildOnly() {

        final Evaluation evaluation = or("OR", f("f1"), t("t2")).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertCause(evaluation, child(evaluation, 1));
        assertTraces(evaluation, "OR -> t2");
    }

    @Test
    void givenOrOfFalseAndThenTrueAnd_whenEvaluate_thenTraceEndsAtTrueAnd() {

        final Evaluation evaluation = or(
                "OR",
                and("AND1", t("t1"), f("f2")),
                and("AND2", t("t3"), t("t4"))
        ).evaluate(defaults());

        assertTrue(evaluation.isTrue());
        assertTraces(evaluation, "OR -> AND2");
    }

    @Test
    void givenOrOfTrueAnd_whenEvaluate_thenSkippedSiblingTraceEndsAtTrueAnd() {

        final Evaluation evaluation = or("OR", and("AND", t("t1"), t("t2")), f("f3")).evaluate(defaults());
        final Skipped f3 = skipped(evaluation, 1);

        assertTrue(evaluation.isTrue());
        assertTraces(evaluation, "OR -> AND");

        assertCause(f3, child(evaluation, 0));
        assertTraces(f3, "AND");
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

        final OrExpression expression = OrExpression.unnamed(children);

        assertEquals(List.of(child), expression.children());
    }

    // -------------------------------------------------------------------------
    // named
    // -------------------------------------------------------------------------

    @Test
    void givenNameAndListOfExpressionSubtype_whenNamed_thenNameAndChildrenUsed() {

        final Expression child = Expressions.of(() -> true);
        final List<Expression> children = List.of(child);

        final OrExpression expression = OrExpression.named("foo", children);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(child), expression.children());
    }

    @Test
    void givenNameAndVarargs_whenNamed_thenNameAndChildrenUsed() {

        final Expression first = Expressions.of(() -> true);
        final Expression second = Expressions.of(() -> false);

        final OrExpression expression = OrExpression.named("foo", first, second);

        assertEquals("foo", expression.name().toString());
        assertEquals(List.of(first, second), expression.children());
    }

    @Test
    void givenNullName_whenNamed_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> OrExpression.named(null, Expressions.of(() -> true)));
    }
}
