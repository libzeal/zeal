package io.github.libzeal.zeal.assertion.test;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.UnaryAndExpression;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;

import java.util.List;

public class Expressions {

    public static Expression terminalExpression(final boolean result) {
        return result ? io.github.libzeal.zeal.logic.Expressions.tautology() : io.github.libzeal.zeal.logic.Expressions.contradiction();
    }

    public static Expression compoundExpression(final boolean result) {
        return compoundExpression(terminalExpression(result));
    }

    public static Expression compoundExpression(final Expression... children) {
        return Operators.and(children);
    }

    public static UnaryExpression<Object> compoundUnaryExpression(final boolean result, final Object subject) {
        return new UnaryAndExpression<>() {

            @Override
            public Object subject() {
                return subject;
            }

            @Override
            public List<Expression> children() {
                return List.of(terminalExpression(result));
            }
        };
    }

    public static UnaryExpression<Object> expression(final boolean result, final Object subject) {
        return (result ? Condition.tautology() : Condition.contradiction()).bind(subject);
    }
}
