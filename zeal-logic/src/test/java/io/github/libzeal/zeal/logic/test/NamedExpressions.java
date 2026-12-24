package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.operator.BetweenExpression;
import io.github.libzeal.zeal.logic.operator.EquivalenceExpression;
import io.github.libzeal.zeal.logic.operator.ExactlyExpression;
import io.github.libzeal.zeal.logic.operator.IfThenElseExpression;
import io.github.libzeal.zeal.logic.operator.ImplicationExpression;
import io.github.libzeal.zeal.logic.operator.LimitExpression;
import io.github.libzeal.zeal.logic.operator.MajorityExpression;
import io.github.libzeal.zeal.logic.operator.MinorityExpression;
import io.github.libzeal.zeal.logic.operator.NandExpression;
import io.github.libzeal.zeal.logic.operator.NorExpression;
import io.github.libzeal.zeal.logic.operator.NotExpression;
import io.github.libzeal.zeal.logic.operator.OrExpression;
import io.github.libzeal.zeal.logic.operator.ThresholdExpression;
import io.github.libzeal.zeal.logic.operator.UnanimityExpression;
import io.github.libzeal.zeal.logic.operator.XnorExpression;
import io.github.libzeal.zeal.logic.operator.XorExpression;

import java.util.List;

public class NamedExpressions {

    private NamedExpressions() {}

    public static Expression t(final String name) {
        return Expressions.of(name, () -> true);
    }

    public static Expression f(final String name) {
        return Expressions.of(name, () -> false);
    }

    public static Expression and(final String name, final Expression... children) {
        return AndExpression.named(name, List.of(children));
    }

    public static Expression or(final String name, final Expression... children) {
        return OrExpression.named(name, List.of(children));
    }

    public static Expression not(final String name, final Expression wrapped) {
        return NotExpression.named(name, wrapped);
    }

    public static Expression nand(final String name, final Expression... children) {
        return NandExpression.named(name, List.of(children));
    }

    public static Expression nor(final String name, final Expression... children) {
        return NorExpression.named(name, List.of(children));
    }

    public static Expression xor(final String name, final Expression... children) {
        return XorExpression.named(name, List.of(children));
    }

    public static Expression xnor(final String name, final Expression... children) {
        return XnorExpression.named(name, List.of(children));
    }

    public static Expression majority(final String name, final Expression... children) {
        return MajorityExpression.named(name, List.of(children));
    }

    public static Expression minority(final String name, final Expression... children) {
        return MinorityExpression.named(name, List.of(children));
    }

    public static Expression atLeast(final String name, final int threshold, final Expression... children) {
        return ThresholdExpression.named(name, threshold, List.of(children));
    }

    public static Expression atMost(final String name, final int limit, final Expression... children) {
        return LimitExpression.named(name, limit, List.of(children));
    }

    public static Expression exactly(final String name, final int count, final Expression... children) {
        return ExactlyExpression.named(name, count, List.of(children));
    }

    public static Expression unanimous(final String name, final Expression... children) {
        return UnanimityExpression.named(name, List.of(children));
    }

    public static Expression between(final String name, final int minimum, final int maximum,
                                     final Expression... children) {
        return BetweenExpression.named(name, minimum, maximum, List.of(children));
    }

    public static Expression implies(final String name, final Expression antecedent, final Expression consequent) {
        return ImplicationExpression.named(name, antecedent, consequent);
    }

    public static Expression iff(final String name, final Expression left, final Expression right) {
        return EquivalenceExpression.named(name, left, right);
    }

    public static Expression ifThenElse(final String name, final Expression condition, final Expression then,
                                        final Expression otherwise) {
        return IfThenElseExpression.named(name, condition, then, otherwise);
    }
}
