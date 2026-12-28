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
 * An expression that evaluates to true if at most a limited number (k) of its
 * children evaluate to true. For example, an expression with a limit of 2
 * evaluates to true if 2 or fewer of its children evaluate to true. A limit of
 * 0 evaluates to true only if none of the children evaluate to true, and a
 * limit equal to or greater than the number of children always evaluates to
 * true. If there are no children, the expression evaluates to true.
 * <p>
 * Children are evaluated in order, and evaluation stops as soon as the result
 * is certain: once more than the limit number of children evaluate to true
 * (those children are the cause of the result), or once enough children
 * evaluate to false that the limit can no longer be exceeded (the false
 * children are the cause of the result). Any remaining children are skipped.
 *
 * @author Justin Albano
 */
public final class LimitExpression extends CompoundLogicalExpression {

    static final String DEFAULT_NAME = "Limit";

    private final int limit;

    /**
     * Creates a new limit expression.
     *
     * @param name
     *         The name of the expression.
     * @param limit
     *         The maximum number of children that may evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or the supplied
     *         children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied limit is negative, or the expression would exceed
     *         {@link Expression#MAXIMUM_DEPTH}.
     */
    LimitExpression(
            final Description name,
            final int limit,
            final List<? extends Expression> children
    ) {
        super(name, children);
        this.limit = requireNonNegative(name, limit);
    }

    /**
     * Creates a limit expression with a default name.
     *
     * @param limit
     *         The maximum number of children that may evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A limit expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children list is {@code null} or the list contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied limit is negative.
     */
    static LimitExpression unnamed(
            final int limit,
            final List<? extends Expression> children
    ) {
        return new LimitExpression(defaultName(limit), limit, children);
    }

    /**
     * Creates a limit expression with a default name.
     *
     * @param limit
     *         The maximum number of children that may evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A limit expression with a default name.
     *
     * @throws NullPointerException
     *         The supplied children array is {@code null} or the array contains
     *         any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied limit is negative.
     */
    static LimitExpression unnamed(final int limit, final Expression... children) {
        return new LimitExpression(defaultName(limit), limit, List.of(children));
    }

    /**
     * Creates a limit expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param limit
     *         The maximum number of children that may evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A limit expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied limit is negative.
     */
    public static LimitExpression named(
            final String name,
            final int limit,
            final List<? extends Expression> children
    ) {
        return new LimitExpression(Phrase.of(name), limit, children);
    }

    /**
     * Creates a limit expression with the supplied name.
     *
     * @param name
     *         The name of the expression.
     * @param limit
     *         The maximum number of children that may evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A limit expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children array is {@code null} or the array
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied limit is negative.
     */
    public static LimitExpression named(
            final String name,
            final int limit,
            final Expression... children
    ) {
        return new LimitExpression(Phrase.of(name), limit, List.of(children));
    }

    /**
     * Creates a limit expression with the supplied name.
     * <p>
     * The name is a description, such as a {@link Phrase} created by
     * {@link Names}, whose values are laid out by the formatter.
     *
     * @param name
     *         The name of the expression.
     * @param limit
     *         The maximum number of children that may evaluate to true. Must
     *         not be negative.
     * @param children
     *         The sub-expressions of the expression.
     *
     * @return A limit expression with the supplied name.
     *
     * @throws NullPointerException
     *         The supplied name or children list is {@code null} or the list
     *         contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The supplied limit is negative.
     */
    public static LimitExpression named(
            final Description name,
            final int limit,
            final List<? extends Expression> children
    ) {
        return new LimitExpression(name, limit, children);
    }

    private static Phrase defaultName(final int limit) {
        return Phrase.of(DEFAULT_NAME + " " + limit);
    }

    /**
     * Obtains the maximum number of children that may evaluate to true.
     *
     * @return The maximum number of children that may evaluate to true.
     */
    public int limit() {
        return limit;
    }

    @Override
    public CompoundEvaluation evaluate(final EvaluationConfiguration configuration) {
        return CompoundEvaluator.evaluate(
                this, configuration,
                "at most " + CompoundEvaluator.pass(limit),
                "more than " + limit + " pass",
                StopRule.atMost(limit),
                tally -> tally.hasAtMostTrues(limit)
        );
    }

    @Override
    public boolean equals(final Object o) {
        // The superclass guarantees that the other object has the same class
        return super.equals(o) && limit == ((LimitExpression) o).limit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), limit);
    }

    @Override
    public String toString() {
        return "LimitExpression[name=" + name().text() + ", limit=" + limit + ", children=" + children() + "]";
    }
}
