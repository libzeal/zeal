package io.github.libzeal.zeal.assertion.test;

import io.github.libzeal.zeal.logic.operator.Operators;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description.Text;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.unary.CompoundUnaryExpression;
import io.github.libzeal.zeal.logic.unary.TerminalUnaryExpression;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;

import java.time.Duration;

import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

public class Expressions {

    @SuppressWarnings("unchecked")
    public static UnaryExpression<Object> expression() {
        return mock(TerminalUnaryExpression.class);
    }

    public static UnaryExpression<Object> expressionWithNullEvaluation() {

        final UnaryExpression<Object> expression = expression();

        doReturn(null).when(expression).evaluate();

        return expression;
    }

    public static Expression terminalExpression(final boolean result) {
        return result ? io.github.libzeal.zeal.logic.Expressions.tautology() : io.github.libzeal.zeal.logic.Expressions.contradiction();
    }

    public static Expression compoundExpression(final boolean result) {
        return compoundExpression(result ? io.github.libzeal.zeal.logic.Expressions.tautology() : io.github.libzeal.zeal.logic.Expressions.contradiction());
    }

    // A real compound evaluation records its elapsed time, which appears in the formatted message. The evaluation is
    // fixed so that repeated calls to evaluate produce the same message.
    @SuppressWarnings("unchecked")
    public static Expression compoundExpression(final Expression... children) {

        final CompoundUnaryExpression<Object> expression = mock(CompoundUnaryExpression.class);

        doReturn(Operators.and(children).evaluate()).when(expression).evaluate();
        doReturn(new Object()).when(expression).subject();

        return expression;
    }

    @SuppressWarnings("unchecked")
    public static UnaryExpression<Object> compoundUnaryExpression(final boolean result, final Object subject) {

        final UnaryExpression<Object> expression = mock(CompoundUnaryExpression.class);
        final Expression child = result ? io.github.libzeal.zeal.logic.Expressions.tautology() : io.github.libzeal.zeal.logic.Expressions.contradiction();

        doReturn(Operators.and(child).evaluate()).when(expression).evaluate();
        doReturn(subject).when(expression).subject();

        return expression;
    }

    public static UnaryExpression<Object> expression(final boolean result, final Object subject) {

        final UnaryExpression<Object> expression = expression();
        final Evaluation evaluation = new TerminalEvaluation(
                result, Names.of("foo"), new SimpleRationale(Text.of("foo"), null, Text.of("bar"), Text.of("baz"), null),
                Duration.ZERO
        );

        doReturn(evaluation).when(expression).evaluate();
        doReturn(subject).when(expression).subject();

        return expression;
    }
}
