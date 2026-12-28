package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;

import java.util.List;
import java.util.Objects;

/**
 * An expression that evaluates to true if the number of its children that
 * evaluate to true is between a minimum and a maximum (inclusive). For example,
 * an expression with a minimum of 2 and a maximum of 4 evaluates to true if 2,
 * 3, or 4 of its children evaluate to true. If there are no children, the
 * expression evaluates to true only if the minimum is 0.
 * <p>
 * Children are evaluated in order, and evaluation stops as soon as the result
 * is certain:
 * <ol>
 *     <li>Once more than the maximum number of children evaluate to true
 *     (those children are the cause of the result).</li>
 *     <li>Once too many children evaluate to false for the minimum to be
 *     reached (the false children are the cause of the result).</li>
 *     <li>Once the minimum is reached and too few children remain to exceed
 *     the maximum. The cause is the true children (unless the minimum is 0)
 *     and the false children (unless the maximum is at least the number of
 *     children).</li>
 * </ol>
 * Any remaining children are skipped.
 *
 * @author Justin Albano
 */
public final class BetweenExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Between";

    private final int minimum;
    private final int maximum;

    /**
     * Creates a new between expression.
     *
     * @param name
     *         The name of the expression.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive). Must not be negative.
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive). Must not be less than the minimum.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or the supplied
     *         children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative, the supplied maximum is less
     *         than the minimum, or the expression would exceed
     *         {@link Expression#MAXIMUM_DEPTH}.
     */
    BetweenExpression(
            final Description name,
            final int minimum,
            final int maximum,
            final List<? extends Expression> children
    ) {
        super(name, children);
        this.minimum = requireNonNegative(name, minimum);
        this.maximum = requireAtLeastMinimum(name, minimum, maximum);
    }

    /**
     * Creates a between expression with a default name.
     *
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive). Must not be negative.
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive). Must not be less than the minimum.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A between expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative or the supplied maximum is less
     *         than the minimum.
     */
    static BetweenExpression unnamed(
            final int minimum,
            final int maximum,
            final List<? extends Expression> children
    ) {
        return new BetweenExpression(
                defaultName(minimum, maximum),
                minimum,
                maximum,
                children
        );
    }

    /**
     * Creates a between expression with a default name.
     *
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive). Must not be negative.
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive). Must not be less than the minimum.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A between expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children array is {@code null} or the array contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative or the supplied maximum is less
     *         than the minimum.
     */
    static BetweenExpression unnamed(
            final int minimum,
            final int maximum,
            final Expression... children
    ) {
        return new BetweenExpression(
                defaultName(minimum, maximum),
                minimum,
                maximum,
                List.of(children)
        );
    }

    /**
     * Creates a between expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive). Must not be negative.
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive). Must not be less than the minimum.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A between expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative or the supplied maximum is less
     *         than the minimum.
     */
    public static BetweenExpression named(
            final String name,
            final int minimum,
            final int maximum,
            final List<? extends Expression> children
    ) {
        return new BetweenExpression(Phrase.of(name), minimum, maximum, children);
    }

    /**
     * Creates a between expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive). Must not be negative.
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive). Must not be less than the minimum.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A between expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children array is {@code null} or the array
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative or the supplied maximum is less
     *         than the minimum.
     */
    public static BetweenExpression named(
            final String name,
            final int minimum,
            final int maximum,
            final Expression... children
    ) {
        return new BetweenExpression(Phrase.of(name), minimum, maximum, List.of(children));
    }

    /**
     * Creates a between expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive). Must not be negative.
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive). Must not be less than the minimum.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A between expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied minimum is negative or the supplied maximum is less
     *         than the minimum.
     */
    public static BetweenExpression named(
            final Description name,
            final int minimum,
            final int maximum,
            final List<? extends Expression> children
    ) {
        return new BetweenExpression(name, minimum, maximum, children);
    }

    private static Phrase defaultName(final int minimum, final int maximum) {
        return Phrase.of(DEFAULT_NAME + " " + minimum + " and " + maximum);
    }

    private static int requireAtLeastMinimum(final Description name, final int minimum, final int maximum) {

        if (maximum < minimum) {
            throw new InvalidExpressionException("Maximum of expression '" + name.text()
                    + "' must not be less than its minimum, but was " + maximum + " (minimum " + minimum + ")");
        }

        return maximum;
    }

    /**
     * Obtains the minimum number of children that must evaluate to true
     * (inclusive).
     *
     * @return The minimum number of children that must evaluate to true.
     */
    public int minimum() {
        return minimum;
    }

    /**
     * Obtains the maximum number of children that may evaluate to true
     * (inclusive).
     *
     * @return The maximum number of children that may evaluate to true.
     */
    public int maximum() {
        return maximum;
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                "between " + minimum + " and " + maximum + " pass (inclusive)",
                negatedExpected(minimum, maximum),
                StopRule.between(minimum, maximum),
                tally -> tally.hasTruesBetween(minimum, maximum)
        );
    }

    /**
     * Creates the negated expected text, which states the failing counts
     * outright, such as {@code "none or more than 4 pass"}.
     *
     * @param minimum
     *         The minimum number of children that must evaluate to true
     *         (inclusive).
     * @param maximum
     *         The maximum number of children that may evaluate to true
     *         (inclusive).
     *
     * @return The negated expected text.
     */
    private static String negatedExpected(final int minimum, final int maximum) {

        final String above = "more than " + maximum + " pass";

        return switch (minimum) {
            case 0 -> above;
            case 1 -> "none or " + above;
            default -> "fewer than " + minimum + " or " + above;
        };
    }

    @Override
    public boolean equals(final Object o) {
        // The superclass guarantees that the other object has the same class
        return super.equals(o)
                && minimum == ((BetweenExpression) o).minimum
                && maximum == ((BetweenExpression) o).maximum;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), minimum, maximum);
    }

    @Override
    public String toString() {
        return "BetweenExpression[name=" + name().text() + ", minimum=" + minimum
                + ", maximum=" + maximum + ", children=" + children() + "]";
    }
}
