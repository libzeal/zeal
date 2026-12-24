package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.evaluation.SimpleRationale;
import io.github.libzeal.zeal.logic.evaluation.TerminalEvaluation;
import io.github.libzeal.zeal.logic.unary.TerminalUnaryExpression;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExpressionTest {

    @Test
    void givenNameNotOverridden_whenName_thenNameIsDefault() {

        final Expression expression = new TerminalUnaryExpression<>() {

            @Override
            public Object subject() {
                return "subject";
            }

            @Override
            public TerminalEvaluation evaluate() {
                return new TerminalEvaluation(true, Expression.DEFAULT_NAME, new SimpleRationale("", ""), Duration.ZERO);
            }
        };

        assertEquals(Expression.DEFAULT_NAME, expression.name());
    }
}
