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
 * An expression that evaluates to true if at least a threshold number (k) of
 * its children evaluate to true. For example, an expression with a threshold of
 * 2 evaluates to true if 2 or more of its children evaluate to true. A
 * threshold of 0 always evaluates to true, and a threshold greater than the
 * number of children always evaluates to false. If there are no children, the
 * expression evaluates to true only if the threshold is 0.
 * <p>
 * Children are evaluated in order, and evaluation stops as soon as the result
 * is certain: once the threshold number of children evaluate to true (those
 * children are the cause of the result), or once too many children evaluate to
 * false for the threshold to be reached (the false children are the cause of
 * the result). Any remaining children are skipped.
 *
 * @author Justin Albano
 */
public final class ThresholdExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Threshold";

    private final int threshold;

    /**
     * Creates a new threshold expression.
     *
     * @param name
     *         The name of the expression.
     * @param threshold
     *         The minimum number of children that must evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or the supplied
     *         children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative, or the expression would
     *         exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    ThresholdExpression(final Description name, final int threshold, final List<? extends Expression> children) {
        super(name, children);
        this.threshold = requireNonNegative(name, threshold);
    }

    /**
     * Creates a threshold expression with a default name.
     *
     * @param threshold
     *         The minimum number of children that must evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A threshold expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative.
     */
    static ThresholdExpression unnamed(final int threshold, final List<? extends Expression> children) {
        return new ThresholdExpression(defaultName(threshold), threshold, children);
    }

    /**
     * Creates a threshold expression with a default name.
     *
     * @param threshold
     *         The minimum number of children that must evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A threshold expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children array is {@code null} or the array contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative.
     */
    static ThresholdExpression unnamed(final int threshold, final Expression... children) {
        return new ThresholdExpression(defaultName(threshold), threshold, List.of(children));
    }

    /**
     * Creates a threshold expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param threshold
     *         The minimum number of children that must evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A threshold expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative.
     */
    public static ThresholdExpression named(final String name, final int threshold, final List<? extends Expression> children) {
        return new ThresholdExpression(Phrase.of(name), threshold, children);
    }

    /**
     * Creates a threshold expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param threshold
     *         The minimum number of children that must evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A threshold expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children array is {@code null} or the array
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative.
     */
    public static ThresholdExpression named(final String name, final int threshold, final Expression... children) {
        return new ThresholdExpression(Phrase.of(name), threshold, List.of(children));
    }

    /**
     * Creates a threshold expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param threshold
     *         The minimum number of children that must evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A threshold expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied threshold is negative.
     */
    public static ThresholdExpression named(final Description name, final int threshold, final List<? extends Expression> children) {
        return new ThresholdExpression(name, threshold, children);
    }

    private static Phrase defaultName(final int threshold) {
        return Phrase.of(DEFAULT_NAME + " " + threshold);
    }

    /**
     * Obtains the minimum number of children that must evaluate to true.
     *
     * @return The minimum number of children that must evaluate to true.
     */
    public int threshold() {
        return threshold;
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                "at least " + CompoundEvaluator.pass(threshold),
                threshold == 1 ? "none pass" : "fewer than " + CompoundEvaluator.pass(threshold),
                StopRule.atLeast(threshold),
                tally -> tally.hasAtLeastTrues(threshold)
        );
    }

    @Override
    public boolean equals(final Object o) {
        // The superclass guarantees that the other object has the same class
        return super.equals(o) && threshold == ((ThresholdExpression) o).threshold;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), threshold);
    }

    @Override
    public String toString() {
        return "ThresholdExpression[name=" + name().text() + ", threshold=" + threshold + ", children=" + children() + "]";
    }
}
