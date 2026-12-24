package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.InvalidExpressionException;
import io.github.libzeal.zeal.logic.describe.Description;

import java.util.List;
import java.util.Objects;

import static java.util.Objects.requireNonNull;

/**
 * A basic logical expression composed of one or more child expressions, such as
 * AND, OR, or NOT.
 *
 * @author Justin Albano
 */
public abstract sealed class CompoundLogicalExpression
        implements CompoundExpression
        permits AndExpression,
        OrExpression,
        NotExpression,
        NandExpression,
        NorExpression,
        XorExpression,
        XnorExpression,
        MajorityExpression,
        MinorityExpression,
        ThresholdExpression,
        LimitExpression,
        ExactlyExpression,
        UnanimityExpression,
        BetweenExpression,
        ImplicationExpression,
        EquivalenceExpression,
        IfThenElseExpression {

    private final Description name;
    private final List<Expression> children;
    private final int depth;

    /**
     * Creates a new compound logical expression.
     *
     * @param name
     *         The name of the expression.
     * @param children
     *         The sub-expressions of the expression. This supplied list of
     *         children is copied.
     *
     * @throws NullPointerException
     *         The supplied name or children are {@code null}, or the supplied
     *         children list contains any {@code null}s.
     * @throws InvalidExpressionException
     *         The expression would exceed {@link Expression#MAXIMUM_DEPTH}.
     */
    protected CompoundLogicalExpression(
            final Description name,
            final List<? extends Expression> children
    ) {
        this.name = requireNonNull(name);
        this.children = List.copyOf(children);
        this.depth = CompoundExpression.super.depth();

        if (depth > MAXIMUM_DEPTH) {
            throw new InvalidExpressionException("Expression '" + name.text()
                    + "' exceeds the maximum depth of " + MAXIMUM_DEPTH);
        }
    }

    /**
     * Asserts that the supplied count is non-negative.
     *
     * @param name
     *         The name of the expression (used for formatting the error message
     *         if the assertion fails).
     * @param count
     *         The count to analyze.
     *
     * @return The count if it is non-negative.
     */
    static int requireNonNegative(final Description name, final int count) {

        if (count < 0) {
            throw new InvalidExpressionException("Count of expression '" + name.text()
                    + "' must not be negative, but was " + count);
        }

        return count;
    }

    @Override
    public final Description name() {
        return name;
    }

    @Override
    public final List<Expression> children() {
        return children;
    }

    @Override
    public final int depth() {
        return depth;
    }

    @Override
    public boolean equals(final Object o) {

        if (o instanceof final CompoundLogicalExpression that && getClass() == that.getClass()) {
            return Objects.equals(name, that.name) &&
                    Objects.equals(children, that.children);
        }
        else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), name, children);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[name=" + name.text() + ", children=" + children + "]";
    }
}
