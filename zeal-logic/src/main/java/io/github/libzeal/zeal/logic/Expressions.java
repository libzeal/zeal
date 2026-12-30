package io.github.libzeal.zeal.logic;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;

import java.util.function.BooleanSupplier;

/**
 * A set of common logical expressions.
 *
 * @author Justin Albano
 */
public final class Expressions {

    private Expressions() {
    }

    /**
     * Creates a tautology.
     *
     * @return A tautology.
     */
    public static TerminalExpression tautology() {
        return new Tautology();
    }

    /**
     * Creates a contradiction.
     *
     * @return A contradiction.
     */
    public static TerminalExpression contradiction() {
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
    public static TerminalExpression of(final BooleanSupplier expression) {
        return new BooleanExpression(expression);
    }

    /**
     * Creates an expression with the supplied name using the supplied boolean
     * expression. For example:
     * <pre>{@code
     * Expressions.of("ringIsDestroyed", () -> ring.isDestroyed())
     * }</pre>
     *
     * @param name
     *         The name of the expression.
     * @param expression
     *         The desired boolean expression.
     *
     * @return An expression with the supplied name matching the supplied
     * boolean expression.
     *
     * @throws NullPointerException
     *         The supplied name or expression is {@code null}.
     */
    public static TerminalExpression of(final String name, final BooleanSupplier expression) {
        return of(Phrase.of(name), expression);
    }

    /**
     * Creates an expression with the supplied name using the supplied boolean
     * expression.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link ConditionName}, whose values are laid out by the formatter. For example:
     * <pre>{@code
     * Expressions.of(ConditionName.of("isCarriedBy", bearer), () -> ring.isCarriedBy(bearer))
     * }</pre>
     *
     * @param name
     *         The name of the expression.
     * @param expression
     *         The desired boolean expression.
     *
     * @return An expression with the supplied name matching the supplied
     * boolean expression.
     *
     * @throws NullPointerException
     *         The supplied name or expression is {@code null}.
     */
    public static TerminalExpression of(final Description name, final BooleanSupplier expression) {
        return new BooleanExpression(name, expression);
    }
}
