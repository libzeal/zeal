package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.operator.AndExpression;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

public class TestExpressions {

    private TestExpressions() {
    }

    public static Expression expression(final boolean expectedResult) {
        return expression("test predicate", expectedResult);
    }

    public static Expression tautology() {
        return expression("test predicate", true);
    }

    public static Expression contradiction() {
        return expression("test predicate", false);
    }

    public static Expression expression(final String name, final boolean expectedResult) {
        return Expressions.of(name, () -> expectedResult);
    }

    public static Evaluation evaluation(final String name, final boolean result) {
        return new TerminalEvaluation(result, ConditionName.of(name), new SimpleRationale("expected", "actual"), Duration.ZERO);
    }

    public static CompoundEvaluation compound(
            final boolean result, final String name, final DirectCause cause,
            final Evaluation... children
    ) {
        return compoundOf(
                result, name, cause, Arrays.stream(children)
                        .map(Evaluated::new)
                        .toArray(SkippableEvaluation[]::new)
        );
    }

    public static CompoundEvaluation compoundOf(
            final boolean result, final String name, final DirectCause cause,
            final SkippableEvaluation... children
    ) {

        final List<Expression> expressions = Arrays.stream(children)
                .map(child -> (Expression) Expressions.of(child.name().toString(), () -> true))
                .toList();

        return CompoundEvaluation.of(
                AndExpression.named(ConditionName.of(name), expressions), result,
                new SimpleRationale("expected", "actual"), Duration.ZERO, cause, List.of(children)
        );
    }
}
