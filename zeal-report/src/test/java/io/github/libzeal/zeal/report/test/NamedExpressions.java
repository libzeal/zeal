package io.github.libzeal.zeal.report.test;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.Expressions;
import io.github.libzeal.zeal.logic.operator.AndExpression;
import io.github.libzeal.zeal.logic.operator.MajorityExpression;
import io.github.libzeal.zeal.logic.operator.NorExpression;
import io.github.libzeal.zeal.logic.operator.NotExpression;
import io.github.libzeal.zeal.logic.operator.OrExpression;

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

    public static Expression nor(final String name, final Expression... children) {
        return NorExpression.named(name, List.of(children));
    }

    public static Expression majority(final String name, final Expression... children) {
        return MajorityExpression.named(name, List.of(children));
    }
}
