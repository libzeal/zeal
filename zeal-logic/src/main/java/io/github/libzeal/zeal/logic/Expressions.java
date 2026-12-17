package io.github.libzeal.zeal.logic;

import java.util.Arrays;
import java.util.List;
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

    /**
     * Creates a new expression that is the logical NOT of the supplied
     * expression.
     *
     * @param expression
     *         The expression to negate.
     *
     * @return The logical NOT of the supplied expression.
     *
     * @throws NullPointerException
     *         The supplied expression is {@code null}.
     */
    public static NotExpression not(final Expression expression) {
        return NotExpression.unnamed(expression);
    }

    /**
     * Creates a new expression that is the logical AND of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to AND.
     *
     * @return The logical AND of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static AndExpression and(final Expression... expressions) {
        return AndExpression.unnamed(Arrays.asList(expressions));
    }

    /**
     * Creates a new expression that is the logical AND of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to AND.
     *
     * @return The logical AND of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static AndExpression and(final List<? extends Expression> expressions) {
        return AndExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical OR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to OR.
     *
     * @return The logical OR of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static OrExpression or(final Expression... expressions) {
        return OrExpression.unnamed(Arrays.asList(expressions));
    }

    /**
     * Creates a new expression that is the logical OR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to OR.
     *
     * @return The logical OR of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static OrExpression or(final List<? extends Expression> expressions) {
        return OrExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical NAND of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to NAND.
     *
     * @return The logical NAND of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static NandExpression nand(final Expression... expressions) {
        return NandExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical NAND of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to NAND.
     *
     * @return The logical NAND of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static NandExpression nand(final List<? extends Expression> expressions) {
        return NandExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical NOR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to NOR.
     *
     * @return The logical NOR of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static NorExpression nor(final Expression... expressions) {
        return NorExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical NOR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to NOR.
     *
     * @return The logical NOR of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static NorExpression nor(final List<? extends Expression> expressions) {
        return NorExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical XOR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to XOR.
     *
     * @return The logical XOR of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static XorExpression xor(final Expression... expressions) {
        return XorExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical XOR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to XOR.
     *
     * @return The logical XOR of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static XorExpression xor(final List<? extends Expression> expressions) {
        return XorExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical XNOR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to XNOR.
     *
     * @return The logical XNOR of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static XnorExpression xnor(final Expression... expressions) {
        return XnorExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that is the logical XNOR of the supplied
     * expressions.
     *
     * @param expressions
     *         The expressions to XNOR.
     *
     * @return The logical XNOR of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static XnorExpression xnor(final List<? extends Expression> expressions) {
        return XnorExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that evaluates to true if more than half of the
     * supplied expressions evaluate to true.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return A majority expression of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static MajorityExpression majority(final Expression... expressions) {
        return MajorityExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that evaluates to true if more than half of the
     * supplied expressions evaluate to true.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return A majority expression of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static MajorityExpression majority(final List<? extends Expression> expressions) {
        return MajorityExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that evaluates to true if fewer than half of the
     * supplied expressions evaluate to true.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return A minority expression of the supplied expressions.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static MinorityExpression minority(final Expression... expressions) {
        return MinorityExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that evaluates to true if fewer than half of the
     * supplied expressions evaluate to true.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return A minority expression of the supplied expressions.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static MinorityExpression minority(final List<? extends Expression> expressions) {
        return MinorityExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that evaluates to true if at least the supplied
     * threshold of the supplied expressions evaluate to true.
     *
     * @param threshold
     *         The minimum number of expressions that must evaluate to true.
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires at least the supplied threshold of
     * the supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative.
     */
    public static ThresholdExpression threshold(final int threshold, final Expression... expressions) {
        return ThresholdExpression.unnamed(threshold, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if at least the supplied
     * threshold of the supplied expressions evaluate to true.
     *
     * @param threshold
     *         The minimum number of expressions that must evaluate to true.
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires at least the supplied threshold of
     * the supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative.
     */
    public static ThresholdExpression threshold(final int threshold, final List<? extends Expression> expressions) {
        return ThresholdExpression.unnamed(threshold, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if at most the supplied
     * limit of the supplied expressions evaluate to true.
     *
     * @param limit
     *         The maximum number of expressions that may evaluate to true.
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that allows at most the supplied limit of the
     * supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied limit is negative.
     */
    public static LimitExpression limit(final int limit, final Expression... expressions) {
        return LimitExpression.unnamed(limit, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if at most the supplied
     * limit of the supplied expressions evaluate to true.
     *
     * @param limit
     *         The maximum number of expressions that may evaluate to true.
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that allows at most the supplied limit of the
     * supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied limit is negative.
     */
    public static LimitExpression limit(final int limit, final List<? extends Expression> expressions) {
        return LimitExpression.unnamed(limit, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if exactly the supplied
     * count of the supplied expressions evaluate to true.
     *
     * @param count
     *         The exact number of expressions that must evaluate to true.
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires exactly the supplied count of the
     * supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied count is negative.
     */
    public static ExactlyExpression exactly(final int count, final Expression... expressions) {
        return ExactlyExpression.unnamed(count, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if exactly the supplied
     * count of the supplied expressions evaluate to true.
     *
     * @param count
     *         The exact number of expressions that must evaluate to true.
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires exactly the supplied count of the
     * supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied count is negative.
     */
    public static ExactlyExpression exactly(final int count, final List<? extends Expression> expressions) {
        return ExactlyExpression.unnamed(count, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if exactly one of the
     * supplied expressions evaluates to true. This method is an alias for
     * {@code exactly(1, expressions)}.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires exactly one of the supplied
     * expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     * @see #exactly(int, Expression...)
     */
    public static ExactlyExpression exactlyOne(final Expression... expressions) {
        return ExactlyExpression.unnamed(1, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if exactly one of the
     * supplied expressions evaluates to true. This method is an alias for
     * {@code exactly(1, expressions)}.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires exactly one of the supplied
     * expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     * @see #exactly(int, List)
     */
    public static ExactlyExpression exactlyOne(final List<? extends Expression> expressions) {
        return ExactlyExpression.unnamed(1, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if all of the supplied
     * expressions evaluate to true or all of them evaluate to false.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires all of the supplied expressions to
     * agree.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     */
    public static UnanimityExpression unanimous(final Expression... expressions) {
        return UnanimityExpression.unnamed(expressions);
    }

    /**
     * Creates a new expression that evaluates to true if all of the supplied
     * expressions evaluate to true or all of them evaluate to false.
     *
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires all of the supplied expressions to
     * agree.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     */
    public static UnanimityExpression unanimous(final List<? extends Expression> expressions) {
        return UnanimityExpression.unnamed(expressions);
    }
}
