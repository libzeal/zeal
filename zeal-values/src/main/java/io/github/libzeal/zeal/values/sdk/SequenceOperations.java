package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.values.sequence.BaseSequenceValue;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Predicate;

/**
 * A common set of operations for all sequences. These operations are used by
 * {@link BaseSequenceValue} or third party implementations to perform common
 * operations.
 *
 * @param <T>
 *         The type of the elements in the sequence.
 * @param <S>
 *         The type of the sequence. This type is also the type of the subject
 *         of the value and the type of the haystack when searching.
 *
 * @author Justin Albano
 */
public interface SequenceOperations<T extends @Nullable Object, S> {

    /**
     * Obtains the size of the supplied haystack.
     *
     * @param haystack
     *         The sequence to measure the size of.
     *
     * @return The size of the supplied haystack.
     */
    int size(S haystack);

    /**
     * Checks if the supplied needle is included in the supplied haystack.
     *
     * @param haystack
     *         The sequence to search.
     * @param needle
     *         The desired element.
     *
     * @return True if the supplied needle is found in the supplied haystack;
     * false otherwise.
     */
    boolean includes(S haystack, @Nullable T needle);

    /**
     * Finds the number of occurrences of the supplied needle in the supplied
     * haystack.
     *
     * @param haystack
     *         The haystack to search.
     * @param needle
     *         The desired element.
     *
     * @return The number of occurrences of the supplied needle in the supplied
     * haystack.
     */
    int occurrences(S haystack, @Nullable T needle);

    /**
     * Finds the first element of the supplied haystack that satisfies the
     * supplied predicate, in the iteration order of the haystack (if the
     * haystack has an order). The search stops at the first matching element,
     * so the predicate is not tested against the elements that follow it.
     *
     * @param haystack
     *         The sequence to search.
     * @param predicate
     *         The predicate that the matching element should satisfy.
     *
     * @return The first element of the supplied haystack that satisfies the
     * supplied predicate, or a missing value if no element satisfies it. The
     * found element may be {@code null}, if the haystack contains {@code null}
     * elements.
     */
    Observed<T> findFirstSatisfying(S haystack, Predicate<? super T> predicate);

    /**
     * Obtains a list of the supplied needles that were found in the supplied
     * haystack. This resulting list is a subset (or matching) set to the
     * needles provided.
     *
     * @param haystack
     *         The sequence to search.
     * @param needles
     *         The desired elements.
     *
     * @return A list containing the supplied needles that were found in the
     * supplied haystack.
     */
    default List<@Nullable T> findAllIn(final S haystack, final Collection<? extends @Nullable T> needles) {

        final List<@Nullable T> found = new ArrayList<>();

        for (final @Nullable T needle : needles) {
            if (includes(haystack, needle)) {
                found.add(needle);
            }
        }

        return found;
    }
}
