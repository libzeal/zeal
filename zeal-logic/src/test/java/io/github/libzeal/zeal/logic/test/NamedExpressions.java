package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.BooleanExpression;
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
        return new BooleanExpression(name, () -> true);
    }

    public static Expression f(final String name) {
        return new BooleanExpression(name, () -> false);
    }

    public static Expression and(final String name, final Expression... children) {
        return new AndExpression(name, List.of(children));
    }

    public static Expression or(final String name, final Expression... children) {
        return new OrExpression(name, List.of(children));
    }

    public static Expression not(final String name, final Expression wrapped) {
        return new NotExpression(name, wrapped);
    }

    public static Expression nand(final String name, final Expression... children) {
        return new NandExpression(name, List.of(children));
    }

    public static Expression nor(final String name, final Expression... children) {
        return new NorExpression(name, List.of(children));
    }

    public static Expression xor(final String name, final Expression... children) {
        return new XorExpression(name, List.of(children));
    }

    public static Expression xnor(final String name, final Expression... children) {
        return new XnorExpression(name, List.of(children));
    }

    public static Expression majority(final String name, final Expression... children) {
        return new MajorityExpression(name, List.of(children));
    }

    public static Expression minority(final String name, final Expression... children) {
        return new MinorityExpression(name, List.of(children));
    }

    public static Expression atLeast(final String name, final int threshold, final Expression... children) {
        return new ThresholdExpression(name, threshold, List.of(children));
    }

    public static Expression atMost(final String name, final int limit, final Expression... children) {
        return new LimitExpression(name, limit, List.of(children));
    }

    public static Expression exactly(final String name, final int count, final Expression... children) {
        return new ExactlyExpression(name, count, List.of(children));
    }

    public static Expression unanimous(final String name, final Expression... children) {
        return new UnanimityExpression(name, List.of(children));
    }

    public static Expression between(final String name, final int minimum, final int maximum,
                                     final Expression... children) {
        return new BetweenExpression(name, minimum, maximum, List.of(children));
    }

    public static Expression implies(final String name, final Expression antecedent, final Expression consequent) {
        return new ImplicationExpression(name, antecedent, consequent);
    }

    public static Expression iff(final String name, final Expression left, final Expression right) {
        return new EquivalenceExpression(name, left, right);
    }

    public static Expression ifThenElse(final String name, final Expression condition, final Expression then,
                                        final Expression otherwise) {
        return new IfThenElseExpression(name, condition, then, otherwise);
    }
}
