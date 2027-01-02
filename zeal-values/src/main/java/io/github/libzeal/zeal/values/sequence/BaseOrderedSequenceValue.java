package io.github.libzeal.zeal.values.sequence;

import io.github.libzeal.zeal.values.sdk.OrderedSequenceConditions;
import io.github.libzeal.zeal.values.sdk.OrderedSequenceOperations;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * A value that represents a sequence of ordered elements. The conditions are
 * based on the operations supplied by the subclass (see
 * {@link OrderedSequenceOperations}).
 *
 * @param <S>
 *         The type of the sequence.
 * @param <T>
 *         The type of the elements of the sequence.
 * @param <V>
 *         The type of the subclass (used for fluent interfaces).
 *
 * @author Justin Albano
 */
public abstract class BaseOrderedSequenceValue<S, T extends @Nullable Object, V extends BaseOrderedSequenceValue<S, T, V>>
        extends BaseSequenceValue<S, T, V> {

    private final OrderedSequenceOperations<T, S> operations;

    /**
     * Creates a base ordered sequence value.
     *
     * @param subject
     *         The subject of the value.
     * @param name
     *         The name of the value.
     * @param operations
     *         The operations to use in the value.
     *
     * @throws NullPointerException
     *         The name or operations are {@code null}.
     */
    protected BaseOrderedSequenceValue(final @Nullable S subject, final String name, final OrderedSequenceOperations<T, S> operations) {
        super(subject, name, operations);
        this.operations = requireNonNull(operations);
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ordered sequence override the default behavior provided by general
     * sequences and include a hint that specifies the index that the desired
     * element was found at if the desired element is found.
     */
    @Override
    public V includes(final @Nullable T desired) {
        return append(
                OrderedSequenceConditions.includes(desired, operations)
        );
    }

    /**
     * {@inheritDoc}
     * <p>
     * Ordered sequence override the default behavior provided by general
     * sequences and include a hint that specifies the index that the desired
     * element was found at if the desired element is found.
     */
    @Override
    public V excludes(final @Nullable T desired) {
        return append(
                OrderedSequenceConditions.excludes(desired, operations)
        );
    }

    /**
     * Checks that the desired element occurs at the desired index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The desired index.
     *
     * @return The value to allow for method chaining.
     */
    public V hasAtIndex(final @Nullable T desired, final int index) {
        return append(
                OrderedSequenceConditions.hasAtIndex(desired, index, operations)
        );
    }

    /**
     * Checks that the desired element does not occur at the desired index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The index where the desired element should not occur.
     *
     * @return The value to allow for method chaining.
     */
    public V doesNotHaveAtIndex(final @Nullable T desired, final int index) {
        return append(
                OrderedSequenceConditions.doesNotHaveAtIndex(desired, index, operations)
        );
    }

    /**
     * Checks that the last occurrence of the desired element is at the desired
     * index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The expected index of the last occurrence of the desired element.
     *         An index of {@code -1} checks that the desired element does not
     *         occur in the sequence.
     *
     * @return The value to allow for method chaining.
     */
    public V lastIndexOfIs(final @Nullable T desired, final int index) {
        return append(
                OrderedSequenceConditions.lastIndexOfIs(desired, index, operations)
        );
    }

    /**
     * Checks that the last occurrence of the desired element is not at the
     * desired index.
     *
     * @param desired
     *         The desired element.
     * @param index
     *         The index that the last occurrence of the desired element should
     *         not be at.
     *
     * @return The value to allow for method chaining.
     */
    public V lastIndexOfIsNot(final @Nullable T desired, final int index) {
        return append(
                OrderedSequenceConditions.lastIndexOfIsNot(desired, index, operations)
        );
    }

    /**
     * Checks that the sequence starts with the supplied element.
     *
     * @param desired
     *         The desired starting element.
     *
     * @return This value (fluent interface).
     */
    public V startsWith(final @Nullable T desired) {
        return append(
                OrderedSequenceConditions.startsWith(desired, operations)
        );
    }

    /**
     * Checks that the sequence does not start with the supplied element.
     *
     * @param desired
     *         The element that the sequence should not start with.
     *
     * @return This value (fluent interface).
     */
    public V doesNotStartWith(final @Nullable T desired) {
        return append(
                OrderedSequenceConditions.doesNotStartWith(desired, operations)
        );
    }

    /**
     * Checks that the sequence ends with the supplied element.
     *
     * @param desired
     *         The desired ending element.
     *
     * @return This value (fluent interface).
     */
    public V endsWith(final @Nullable T desired) {
        return append(
                OrderedSequenceConditions.endsWith(desired, operations)
        );
    }

    /**
     * Checks that the sequence does not end with the supplied element.
     *
     * @param desired
     *         The element that the sequence should not end with.
     *
     * @return This value (fluent interface).
     */
    public V doesNotEndWith(final @Nullable T desired) {
        return append(
                OrderedSequenceConditions.doesNotEndWith(desired, operations)
        );
    }
}
