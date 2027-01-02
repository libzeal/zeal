package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.sdk.SizeConditions;
import io.github.libzeal.zeal.values.sequence.BaseOrderedSequenceValue;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * A value used to evaluate {@link List}s.
 *
 * @param <T>
 *         The type of the elements in the {@link List}.
 *
 * @author Justin Albano
 */
public final class ListValue<T extends @Nullable Object> extends BaseOrderedSequenceValue<List<T>, T, ListValue<T>> {

    // These conditions have no arguments, so every value shares them
    private static final Condition<List<?>> IS_EMPTY = SizeConditions.isEmpty(List::size);
    private static final Condition<List<?>> IS_NOT_EMPTY = SizeConditions.isNotEmpty(List::size);

    /**
     * Creates a new list value with the supplied subject.
     *
     * @param subject
     *         The desired subject.
     */
    public ListValue(final @Nullable List<T> subject) {
        super(subject, "List value", new ListOperations<>());
    }

    @Override
    public ListValue<T> isEmpty() {
        return append(IS_EMPTY);
    }

    @Override
    public ListValue<T> isNotEmpty() {
        return append(IS_NOT_EMPTY);
    }
}
