package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.unary.Condition;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A chain of expressions where new expressions can be inserted at the head
 * (prepend) or the tail (append). This chain is used by implementations of
 * {@link ObjectValue} for storing the conditions that will be bound when the
 * value is evaluated.
 *
 * @param <S>
 *         The type of the subject.
 *
 * @author Justin Albano
 */
class UnaryExpressionChain<S> {

    private final List<Condition<? super S>> conditions;

    private UnaryExpressionChain(final List<Condition<? super S>> conditions) {
        this.conditions = requireNonNull(conditions);
    }

    public UnaryExpressionChain() {
        this(new ArrayList<>());
    }

    public UnaryExpressionChain<S> append(final Condition<? super S> condition) {

        conditions.add(condition);

        return this;
    }

    public UnaryExpressionChain<S> prepend(final Condition<? super S> condition) {

        conditions.addFirst(condition);

        return this;
    }

    /**
     * Checks if the chain has no conditions.
     *
     * @return True if the chain has no conditions; false otherwise.
     */
    public boolean isEmpty() {
        return conditions.isEmpty();
    }

    /**
     * Creates a copy of this chain with each of its conditions masked (see
     * {@link Condition#masked()}).
     *
     * @return The masked chain.
     */
    public UnaryExpressionChain<S> masked() {

        final List<Condition<? super S>> masked = new ArrayList<>(conditions.size());

        for (final Condition<? super S> condition : conditions) {
            masked.add(condition.masked());
        }

        return new UnaryExpressionChain<>(masked);
    }

    /**
     * Binds the subject to the stored conditions, producing a list of
     * expressions. The expressions in the returned list correspond to the
     * conditions stored in the chain (the subject is applied to each condition
     * and the resulting expressions are stored in the same order in the
     * returned list).
     *
     * @param subject
     *         The subject to bind.
     *
     * @return A list of expressions corresponding to the conditions in the
     * chain bound to the supplied subject.
     */
    public List<Expression> bind(final @Nullable S subject) {

        final Expression[] bound = new Expression[conditions.size()];

        for (int i = 0; i < bound.length; i++) {
            bound[i] = conditions.get(i).bind(subject);
        }

        return Collections.unmodifiableList(Arrays.asList(bound));
    }
}
