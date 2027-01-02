package io.github.libzeal.zeal.values.collection;

import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.values.sdk.Observed;
import io.github.libzeal.zeal.values.sdk.OrderedSequenceOperations;
import io.github.libzeal.zeal.values.sdk.SizeConditions;
import io.github.libzeal.zeal.values.sequence.BaseOrderedSequenceValue;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * A value used to evaluate arrays.
 *
 * @param <T>
 *         The type of the elements in the array.
 *
 * @author Justin Albano
 */
public final class ArrayValue<T extends @Nullable Object> extends BaseOrderedSequenceValue<T[], T, ArrayValue<T>> {

    // These conditions have no arguments, so every value shares them
    private static final Condition<@Nullable Object[]> IS_EMPTY = SizeConditions.isEmpty(array -> array.length);
    private static final Condition<@Nullable Object[]> IS_NOT_EMPTY = SizeConditions.isNotEmpty(array -> array.length);

    /**
     * Creates a new array value using the supplied subject.
     *
     * @param subject
     *         The desired subject.
     */
    public ArrayValue(final T @Nullable [] subject) {
        super(subject, "Array value", new ArrayOperations<>());
    }

    @Override
    public ArrayValue<T> isEmpty() {
        return append(IS_EMPTY);
    }

    @Override
    public ArrayValue<T> isNotEmpty() {
        return append(IS_NOT_EMPTY);
    }

    private static final class ArrayOperations<T extends @Nullable Object>
            implements OrderedSequenceOperations<T, T[]> {

        private final ListOperations<T> list = new ListOperations<>();

        @Override
        public int size(final T[] haystack) {
            return list.size(Arrays.asList(haystack));
        }

        @Override
        public boolean includes(final T[] haystack, final @Nullable T needle) {
            return list.includes(Arrays.asList(haystack), needle);
        }

        @Override
        public int occurrences(final T[] haystack, final @Nullable T needle) {
            return list.occurrences(Arrays.asList(haystack), needle);
        }

        @Override
        public Observed<T> findFirstSatisfying(final T[] haystack, final Predicate<? super T> predicate) {
            return list.findFirstSatisfying(Arrays.asList(haystack), predicate);
        }

        @Override
        public int indexOf(final T[] haystack, final @Nullable T needle) {
            return list.indexOf(Arrays.asList(haystack), needle);
        }

        @Override
        public int lastIndexOf(final T[] haystack, final @Nullable T needle) {
            return list.lastIndexOf(Arrays.asList(haystack), needle);
        }

        @Override
        public Observed<T> atIndex(final T[] haystack, final int index, final @Nullable T desired) {
            return list.atIndex(Arrays.asList(haystack), index, desired);
        }

        @Override
        public Observed<T> lastElement(final T[] haystack, final @Nullable T desired) {
            return list.lastElement(Arrays.asList(haystack), desired);
        }
    }
}
