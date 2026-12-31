package io.github.libzeal.zeal.values.sdk;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

// The operations of a list that can hold elements of different types
final class ObjectListOperations implements OrderedSequenceOperations<Object, List<Object>> {

    @Override
    public int size(final List<Object> haystack) {
        return haystack.size();
    }

    @Override
    public boolean includes(final List<Object> haystack, final @Nullable Object needle) {
        return indexOf(haystack, needle) >= 0;
    }

    @Override
    public int occurrences(final List<Object> haystack, final @Nullable Object needle) {
        return Collections.frequency(haystack, needle);
    }

    @Override
    public Observed<Object> findFirstSatisfying(
            final List<Object> haystack,
            final Predicate<? super Object> predicate
    ) {
        return haystack.stream()
                .filter(predicate)
                .findFirst()
                .map(Observed::found)
                .orElseGet(Observed::missing);
    }

    @Override
    public Observed<Object> lastElement(final List<Object> haystack, final @Nullable Object desired) {
        return atIndex(haystack, haystack.size() - 1, desired);
    }

    @Override
    public Observed<Object> atIndex(final List<Object> haystack, final int index, final @Nullable Object desired) {
        return index >= 0 && index < haystack.size() ? Observed.found(haystack.get(index)) : Observed.missing();
    }

    @Override
    public int indexOf(final List<Object> haystack, final @Nullable Object needle) {
        return new ArrayList<>(haystack).indexOf(needle);
    }

    @Override
    public int lastIndexOf(final List<Object> haystack, final @Nullable Object needle) {
        return new ArrayList<>(haystack).lastIndexOf(needle);
    }
}
