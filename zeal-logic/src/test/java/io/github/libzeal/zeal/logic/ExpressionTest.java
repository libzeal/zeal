package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.unary.UnaryAndExpression;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExpressionTest {

    @Test
    void givenNameNotOverridden_whenName_thenNameIsDefault() {

        final Expression expression = new UnaryAndExpression<>() {

            @Override
            public Object subject() {
                return "subject";
            }

            @Override
            public List<Expression> children() {
                return List.of();
            }
        };

        assertEquals(Expression.DEFAULT_NAME, expression.name());
    }
}
