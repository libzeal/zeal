package io.github.libzeal.zeal.logic;

import java.util.function.BooleanSupplier;

/**
 * A set of common logical expressions.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public final class Expressions {

    private Expressions() {
    }

    /**
     * Creates a tautology.
     *
     * @return A tautology.
     */
    public static Tautology tautology() {
        return new Tautology();
    }

    /**
     * Creates a contradiction.
     *
     * @return A contradiction.
     */
    public static Contradiction contradiction() {
        return new Contradiction();
    }

    /**
     * Creates an expression using the supplied boolean expression.
     *
     * @param expression
     *         The desired boolean expression.
     *
     * @return An expression matching the supplied boolean expression.
     *
     * @throws NullPointerException
     *         The supplied expression is {@code null}.
     */
    public static BooleanExpression of(final BooleanSupplier expression) {
        return new BooleanExpression(Expression.DEFAULT_NAME, expression);
    }
}
