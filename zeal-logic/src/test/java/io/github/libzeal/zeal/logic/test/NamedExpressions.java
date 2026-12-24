package io.github.libzeal.zeal.logic.test;

import io.github.libzeal.zeal.logic.describe.Names;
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
        return new AndExpression(Names.of(name), List.of(children));
    }

    public static Expression or(final String name, final Expression... children) {
        return new OrExpression(Names.of(name), List.of(children));
    }

    public static Expression not(final String name, final Expression wrapped) {
        return new NotExpression(Names.of(name), wrapped);
    }

    public static Expression nand(final String name, final Expression... children) {
        return new NandExpression(Names.of(name), List.of(children));
    }

    public static Expression nor(final String name, final Expression... children) {
        return new NorExpression(Names.of(name), List.of(children));
    }

    public static Expression xor(final String name, final Expression... children) {
        return new XorExpression(Names.of(name), List.of(children));
    }

    public static Expression xnor(final String name, final Expression... children) {
        return new XnorExpression(Names.of(name), List.of(children));
    }

    public static Expression majority(final String name, final Expression... children) {
        return new MajorityExpression(Names.of(name), List.of(children));
    }

    public static Expression minority(final String name, final Expression... children) {
        return new MinorityExpression(Names.of(name), List.of(children));
    }

    public static Expression atLeast(final String name, final int threshold, final Expression... children) {
        return new ThresholdExpression(Names.of(name), threshold, List.of(children));
    }

    public static Expression atMost(final String name, final int limit, final Expression... children) {
        return new LimitExpression(Names.of(name), limit, List.of(children));
    }

    public static Expression exactly(final String name, final int count, final Expression... children) {
        return new ExactlyExpression(Names.of(name), count, List.of(children));
    }

    public static Expression unanimous(final String name, final Expression... children) {
        return new UnanimityExpression(Names.of(name), List.of(children));
    }

    public static Expression between(final String name, final int minimum, final int maximum,
                                     final Expression... children) {
        return new BetweenExpression(Names.of(name), minimum, maximum, List.of(children));
    }

    public static Expression implies(final String name, final Expression antecedent, final Expression consequent) {
        return new ImplicationExpression(Names.of(name), antecedent, consequent);
    }

    public static Expression iff(final String name, final Expression left, final Expression right) {
        return new EquivalenceExpression(Names.of(name), left, right);
    }

    public static Expression ifThenElse(final String name, final Expression condition, final Expression then,
                                        final Expression otherwise) {
        return new IfThenElseExpression(Names.of(name), condition, then, otherwise);
    }
}
