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
 * An expression that evaluates to true if exactly a given number (k) of its
 * children evaluate to true (also called an Exactly-k expression). For example,
 * an expression with a count of 2 evaluates to true if exactly 2 of its
 * children evaluate to true. A count of 0 evaluates to true only if none of the
 * children evaluate to true, and a count greater than the number of children
 * always evaluates to false. If there are no children, the expression evaluates
 * to true only if the count (k) is 0.
 * <p>
 * Children are evaluated in order, and evaluation stops as soon as the result
 * is certain to be false: once more than the count number of children evaluate
 * to true (those children are the cause of the result), or once too many
 * children evaluate to false for the count to be reached (the false children
 * are the cause of the result). Any remaining children are skipped. A true
 * result can never stop early, since any remaining child could still evaluate
 * to true.
 *
 * @author Justin Albano
 */
public final class ExactlyExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Exactly";

    private final int count;

    /**
     * Creates a new exact count expression.
     *
     * @param name
     *         The name of the expression.
     * @param count
     *         The exact number of children that must evaluate to true. Must not
     *         be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or the supplied
     *         children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied count is negative, or the expression would exceed
     *         {@link Expression#MAXIMUM_DEPTH}.
     */
    ExactlyExpression(final Description name, final int count, final List<? extends Expression> children) {
        super(name, children);
        this.count = requireNonNegative(name, count);
    }

    /**
     * Creates an exact count expression with a default name.
     *
     * @param count
     *         The exact number of children that must evaluate to true. Must not
     *         be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return An exact count expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied count is negative.
     */
    static ExactlyExpression unnamed(
            final int count,
            final List<? extends Expression> children
    ) {
        return new ExactlyExpression(defaultName(count), count, children);
    }

    /**
     * Creates an exact count expression with a default name.
     *
     * @param count
     *         The exact number of children that must evaluate to true. Must not
     *         be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return An exact count expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children array is {@code null} or the array contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied count is negative.
     */
    static ExactlyExpression unnamed(final int count, final Expression... children) {
        return new ExactlyExpression(defaultName(count), count, List.of(children));
    }

    /**
     * Creates an exact count expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param count
     *         The exact number of children that must evaluate to true. Must not
     *         be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return An exact count expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied count is negative.
     */
    public static ExactlyExpression named(
            final String name,
            final int count,
            final List<? extends Expression> children
    ) {
        return new ExactlyExpression(Phrase.of(name), count, children);
    }

    /**
     * Creates an exact count expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param count
     *         The exact number of children that must evaluate to true. Must not
     *         be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return An exact count expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children array is {@code null} or the array
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied count is negative.
     */
    public static ExactlyExpression named(final String name, final int count, final Expression... children) {
        return new ExactlyExpression(Phrase.of(name), count, List.of(children));
    }

    /**
     * Creates an exact count expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param count
     *         The exact number of children that must evaluate to true. Must not
     *         be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return An exact count expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied count is negative.
     */
    public static ExactlyExpression named(
            final Description name,
            final int count,
            final List<? extends Expression> children
    ) {
        return new ExactlyExpression(name, count, children);
    }

    private static Phrase defaultName(final int count) {
        return Phrase.of(DEFAULT_NAME + " " + count);
    }

    /**
     * Obtains the exact number of children that must evaluate to true. This
     * value constitutes the {@code k} value in the Exactly-k expression.
     *
     * @return The exact number of children that must evaluate to true.
     */
    public int count() {
        return count;
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                "exactly " + CompoundEvaluator.pass(count),
                negatedExpected(count),
                StopRule.exactly(count),
                tally -> tally.hasExactlyTrues(count)
        );
    }

    private static String negatedExpected(final int count) {
        return switch (count) {
            case 0 -> "at least one passes";
            case 1 -> "none or more than 1 pass";
            default ->
                    "fewer than " + count + " or more than " + count + " pass";
        };
    }

    @Override
    public boolean equals(final Object o) {
        // The superclass guarantees that the other object has the same class
        return super.equals(o) && count == ((ExactlyExpression) o).count;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), count);
    }

    @Override
    public String toString() {
        return "ExactlyExpression[name=" + name().text() + ", count=" + count + ", children=" + children() + "]";
    }
}
