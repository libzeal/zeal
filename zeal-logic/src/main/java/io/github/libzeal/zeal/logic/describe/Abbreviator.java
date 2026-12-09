package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.StringJoiner;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

/**
 * A utility class that abbreviates values. Arrays are abbreviated element by
 * element, showing their first elements followed by a count of the rest, while
 * every other value is described using its own string representation.
 * Collections are not iterated unless they are passed directly to
 * {@link #collection(Collection)}, since iterating may be expensive or have
 * side effects (such as with lazy or single-use collections).
 * <p>
 * Abbreviating only bounds abnormally large values (see {@link CaptureLimits}),
 * so typical values are described in full. Fitting a value into the available
 * space is left to the evaluation formatters. In practice, this limits the
 * amount of data captured, while the formatter is responsible for limiting the
 * data shown. For example, if a String were 100,000 characters, we might only
 * capture the first 10,000 to limit the consumed memory, while the formatter
 * may only show the first 120 since additional characters would go beyond the
 * configured line width.
 * <p>
 * Arrays can be nested within arrays, so abbreviating an array can recurse.
 * Each recursion tracks its depth: how many levels the current value is nested
 * within the value being abbreviated. The value passed to an entry point has a
 * depth of {@code 0}, and each element is one level deeper. For example, in
 * {@code [[1, 2], [3]]}, the outer array has a depth of {@code 0} and the inner
 * arrays have a depth of {@code 1}. Arrays nested beyond a fixed depth are
 * described using their own string representations, rather than element by
 * element, for two reasons:
 * <ol>
 *     <li>An array that contains itself cannot recurse indefinitely.</li>
 *     <li>Nested arrays do not multiply the work of abbreviating, since each
 *     level reads up to a fixed number of elements.</li>
 * </ol>
 * The depth is handled entirely within this class, so the public describers
 * only expose methods without a depth.
 *
 * @author Justin Albano
 */
final class Abbreviator {

    private static final String SEPARATOR = ", ";

    private Abbreviator() {
    }

    /**
     * Abbreviates a value as a single string (see
     * {@link ValueDescriber#inline(Object)}). An array is abbreviated element
     * by element (see {@link SequenceDescriber}), while any other value is
     * described using its own string representation.
     *
     * @param o
     *         The value to abbreviate.
     *
     * @return The abbreviated value (as a string).
     */
    static String value(final @Nullable Object o) {
        return value(o, 0);
    }

    /**
     * Abbreviates the elements of a collection as a list (see
     * {@link SequenceDescriber#inline(Collection)}). Unlike
     * {@link #value(Object)}, this iterates the supplied collection.
     *
     * @param elements
     *         The elements to abbreviate.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied collection is {@code null}.
     */
    static String collection(final Collection<?> elements) {
        return join(elements.iterator(), elements.size(), 0);
    }

    /**
     * Abbreviates a value at the supplied depth. Arrays within the maximum
     * depth are abbreviated element by element, while any other value (or an
     * array beyond the maximum depth) is described using its own string
     * representation.
     *
     * @param o
     *         The value to abbreviate.
     * @param depth
     *         How many levels the value is nested within the value being
     *         abbreviated ({@code 0} for the value passed to an entry point).
     *
     * @return The abbreviated value (as a string).
     */
    private static String value(final @Nullable Object o, final int depth) {

        if (depth >= CaptureLimits.MAX_DEPTH) {
            return ValueDescriber.stringify(o);
        }

        return switch (o) {
            case Object[] a ->
                    join(Arrays.asList(a).iterator(), a.length, depth);
            case int[] a -> array(a.length, i -> a[i], depth);
            case long[] a -> array(a.length, i -> a[i], depth);
            case double[] a -> array(a.length, i -> a[i], depth);
            case float[] a -> array(a.length, i -> a[i], depth);
            case short[] a -> array(a.length, i -> a[i], depth);
            case byte[] a -> array(a.length, i -> a[i], depth);
            case char[] a -> array(a.length, i -> a[i], depth);
            case boolean[] a -> array(a.length, i -> a[i], depth);
            case null, default -> ValueDescriber.stringify(o);
        };
    }

    /**
     * Abbreviates the elements of a primitive array, which are read lazily
     * through the supplied function. Each element is boxed only when it is
     * read.
     *
     * @param length
     *         The length of the array.
     * @param elementAt
     *         A function that obtains the element of the array at an index.
     * @param depth
     *         How many levels the array is nested within the value being
     *         abbreviated.
     *
     * @return The abbreviated elements (as a string).
     */
    private static String array(final int length, final IntFunction<?> elementAt, final int depth) {

        final Iterator<?> elements = IntStream.range(0, length)
                .mapToObj(elementAt)
                .iterator();

        return join(elements, length, depth);
    }

    /**
     * Joins the first elements of a sequence into a list, followed by a count
     * of the elements that are not included:
     * <pre>{@code
     * [1, 2, 3, 4, ...] (+40 more)
     * }</pre>
     * Each element is abbreviated one level deeper. The joined list is capped
     * at the maximum captured length, so that many large elements cannot make
     * it arbitrarily long.
     *
     * @param elements
     *         The elements to include. Only the first elements are read, so the
     *         iterator may be lazy, reading each element only when it is
     *         included.
     * @param size
     *         The total number of elements in the sequence. This is supplied
     *         separately from the elements, since the iterator cannot tell how
     *         many elements are left without reading them all. The number of
     *         elements not included is {@code size} minus the number included.
     * @param depth
     *         How many levels the sequence is nested within the value being
     *         abbreviated ({@code 0} for the value passed to an entry point).
     *         Each element is abbreviated at {@code depth + 1}.
     *
     * @return The joined elements (as a string).
     */
    private static String join(
            final Iterator<?> elements,
            final int size,
            final int depth
    ) {
        final StringJoiner joiner = new StringJoiner(SEPARATOR, "[", "]");

        int included = 0;

        while (included < CaptureLimits.MAX_ELEMENTS && elements.hasNext()) {
            joiner.add(value(elements.next(), depth + 1));
            included++;
        }

        final int remaining = size - included;

        if (remaining > 0) {
            joiner.add(Truncation.ELLIPSIS);
        }

        final String joined = Description.Text.of(joiner.toString()).text();

        return remaining == 0 ? joined : joined + " " + Truncation.caption(remaining, "more");
    }
}
