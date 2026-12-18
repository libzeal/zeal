package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;

import java.util.Arrays;
import java.util.List;

/**
 * A set of common logical operators.
 *
 * @author Justin Albano
 */
public final class Operators {

    private Operators() {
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

    /**
     * Creates a new expression that evaluates to true if the number of the
     * supplied expressions that evaluate to true is between the supplied
     * minimum and maximum (inclusive).
     *
     * @param minimum
     *         The minimum number of expressions that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of expressions that may evaluate to true
     *         (inclusive).
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires between the minimum and maximum,
     * inclusively, of the supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         Any of the supplied expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative or the supplied maximum is less
     *         than the minimum.
     */
    public static BetweenExpression between(final int minimum, final int maximum, final Expression... expressions) {
        return BetweenExpression.unnamed(minimum, maximum, expressions);
    }

    /**
     * Creates a new expression that evaluates to true if the number of the
     * supplied expressions that evaluate to true is between the supplied
     * minimum and maximum (inclusive).
     *
     * @param minimum
     *         The minimum number of expressions that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of expressions that may evaluate to true
     *         (inclusive).
     * @param expressions
     *         The expressions to check.
     *
     * @return An expression that requires between the minimum and maximum,
     * inclusively, of the supplied expressions to evaluate to true.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or any of the supplied
     *         expressions is {@code null}.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative or the supplied maximum is less
     *         than the minimum.
     */
    public static BetweenExpression between(final int minimum, final int maximum, final List<? extends Expression> expressions) {
        return BetweenExpression.unnamed(minimum, maximum, expressions);
    }

    /**
     * Creates a new expression where the supplied antecedent implies the
     * supplied consequent. The expression evaluates to false only if the
     * antecedent evaluates to true and the consequent evaluates to false (true
     * in every other case).
     *
     * @param antecedent
     *         The antecedent expression ({@code a} in {@code a implies b}).
     * @param consequent
     *         The consequent expression ({@code b} in {@code a implies b}).
     *
     * @return An expression where the antecedent implies the consequent.
     *
     * @throws NullPointerException
     *         The supplied antecedent or consequent is {@code null}.
     * @see ImplicationExpression
     */
    public static ImplicationExpression implies(final Expression antecedent, final Expression consequent) {
        return ImplicationExpression.unnamed(antecedent, consequent);
    }

    /**
     * Creates a new expression that evaluates to true if the supplied
     * expressions are equivalent: both evaluate to true or both evaluate to
     * false (if and only if).
     *
     * @param left
     *         The first expression.
     * @param right
     *         The second expression.
     *
     * @return An expression where the supplied expressions are equivalent.
     *
     * @throws NullPointerException
     *         The supplied left or right expression is {@code null}.
     */
    public static EquivalenceExpression iff(final Expression left, final Expression right) {
        return EquivalenceExpression.unnamed(left, right);
    }

    /**
     * Creates a new expression that evaluates to the result of the supplied
     * then branch if the supplied condition evaluates to true, or the result of
     * the supplied else branch otherwise. For example, given the expression:
     * <pre>{@code if condition then b otherwise c}</pre>
     * the result of the expression is the result of the expression {@code b} if
     * {@code condition} is true or the result of the expression {@code c} if
     * {@code condition} is false.
     * <p>
     * Only the chosen branch is evaluated.
     *
     * @param condition
     *         The expression that chooses the branch.
     * @param then
     *         The branch that is evaluated if the condition evaluates to true
     *         ({@code b}).
     * @param otherwise
     *         The branch that is evaluated if the condition evaluates to false
     *         ({@code c)}.
     *
     * @return An expression that chooses between the supplied branches.
     *
     * @throws NullPointerException
     *         The supplied condition, then branch, or else branch is
     *         {@code null}.
     */
    public static IfThenElseExpression ifThenElse(
            final Expression condition,
            final Expression then,
            final Expression otherwise
    ) {
        return IfThenElseExpression.unnamed(condition, then, otherwise);
    }
}
