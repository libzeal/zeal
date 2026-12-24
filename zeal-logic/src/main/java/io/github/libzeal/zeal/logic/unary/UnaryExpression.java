package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.operator.NotExpression;
import org.jspecify.annotations.Nullable;

/**
 * An expression that has a single subject.
 * <p>
 * The subject of an expression is the object on which the expression is the
 * evaluated. For example, if the expression evaluates whether a value is
 * {@code null}, then the evaluation is executed against the subject of this
 * expression.
 *
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
public sealed interface UnaryExpression<S> extends Expression
        permits TerminalUnaryExpression, CompoundUnaryExpression {

    /**
     * Obtains the subject of the expression.
     *
     * @return The subject of the expression.
     */
    @Nullable S subject();

    /**
     * Creates the negation of this expression, which evaluates to true when
     * this expression evaluates to false. By default, the negation wraps this
     * expression in a NOT expression with the supplied name. Expressions that
     * can describe their own negation, can override this method to produce a
     * single expression with the rationale of the negation.
     *
     * @param name
     *         The name of the negation.
     *
     * @return The negation of this expression.
     *
     * @throws NullPointerException
     *         The supplied name is {@code null}.
     */
    default UnaryExpression<S> negated(final Description name) {
        return new UnaryCompoundAdapter<>(subject(), NotExpression.named(name, this));
    }
}
