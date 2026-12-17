package io.github.libzeal.zeal.logic;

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
        UnanimityExpression {

    private final String name;
    private final List<Expression> children;
    private final int depth;

    CompoundLogicalExpression(final String name, final List<? extends Expression> children) {

        this.name = requireNonNull(name);
        this.children = List.copyOf(children);
        this.depth = Depth.of(this);

        if (depth > MAXIMUM_DEPTH) {
            throw new InvalidExpressionException("Expression '" + name
                    + "' exceeds the maximum depth of " + MAXIMUM_DEPTH);
        }
    }

    // Used by the counting expressions (such as at least k) to validate k
    static int requireNonNegative(final String name, final int count) {

        if (count < 0) {
            throw new InvalidExpressionException("Count of expression '" + name
                    + "' must not be negative, but was " + count);
        }

        return count;
    }

    @Override
    public final String name() {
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
        return getClass().getSimpleName() + "[name=" + name + ", children=" + children + "]";
    }
}
