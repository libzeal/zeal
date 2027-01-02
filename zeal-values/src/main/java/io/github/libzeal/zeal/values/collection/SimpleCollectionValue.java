package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.sdk.SizeConditions;
import io.github.libzeal.zeal.values.sequence.BaseSequenceValue;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

/**
 * A value used to evaluate {@link Collection}s.
 *
 * @param <T>
 *         The type of the elements in the {@link Collection}.
 *
 * @author Justin Albano
 */
public final class SimpleCollectionValue<T extends @Nullable Object> extends BaseSequenceValue<Collection<T>, T, SimpleCollectionValue<T>> {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Collection<?>> IS_EMPTY = SizeConditions.isEmpty(Collection::size);
    private static final Condition<Collection<?>> IS_NOT_EMPTY = SizeConditions.isNotEmpty(Collection::size);

    /**
     * Creates a collection value from the supplied subject.
     *
     * @param subject
     *         The desired subject.
     */
    public SimpleCollectionValue(final @Nullable Collection<T> subject) {
        super(subject, "Collection value", new CollectionOperations<>());
    }

    @Override
    public SimpleCollectionValue<T> isEmpty() {
        return append(IS_EMPTY);
    }

    @Override
    public SimpleCollectionValue<T> isNotEmpty() {
        return append(IS_NOT_EMPTY);
    }
}
