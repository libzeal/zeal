package io.github.libzeal.zeal.logic.format;

import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.StringJoiner;
import java.util.function.IntFunction;
import java.util.stream.IntStream;

/**
 * A utility class that abbreviates values, which {@link ValueFormatter} and
 * {@link SequenceFormatter} delegate to. Arrays are abbreviated element by
 * element, while every other value has its own string representation shortened.
 * Collections are not iterated unless they are passed directly to
 * {@link #collection(Collection)}, since iterating may be expensive or have
 * side effects (such as with lazy or single-use collections).
 * <p>
 * Arrays can be nested within arrays, so abbreviating an array can recurse.
 * Each recursion tracks its depth: how many levels the current value is nested
 * within the value being abbreviated. The value passed to an entry point has a
 * depth of {@code 0}, and each element is one level deeper. For example, in
 * {@code [[1, 2], [3]]}, the outer array has a depth of {@code 0} and the inner
 * arrays have a depth of {@code 1}. Arrays nested beyond a fixed depth are
 * shown using their own string representations, rather than element by element,
 * for two reasons:
 * <ol>
 *     <li>An array that contains itself cannot recurse indefinitely.</li>
 *     <li>Nested arrays do not multiply the work of abbreviating, since each
 *     level reads up to a fixed number of elements, while the detail of deeply
 *     nested elements is shortened away anyway.</li>
 * </ol>
 * The depth is handled entirely within this class, so the public formatters
 * only expose methods without a depth.
 *
 * @author Justin Albano
 */
final class Abbreviator {

    private static final int MAX_DEPTH = 3;
    private static final String SEPARATOR = ", ";

    private Abbreviator() {
    }

    /**
     * Abbreviates a value as a short, single-line string (see
     * {@link ValueFormatter#abbreviate(Object)}). An array is abbreviated
     * element by element (see {@link SequenceFormatter}), while any other value
     * has its own string representation shortened.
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
     * Abbreviates the elements of a collection as a short, single-line list
     * (see {@link SequenceFormatter#abbreviate(Collection)}). Unlike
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
     * array beyond the maximum depth) has its own string representation
     * shortened.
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

        if (depth >= MAX_DEPTH) {
            return shortened(o);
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
            case null, default -> shortened(o);
        };
    }

    private static String shortened(final @Nullable Object o) {
        return TextLayout.fitValue(ValueFormatter.stringify(o), FormatLimits.MAX_ABBREVIATED_LENGTH);
    }

    /**
     * Abbreviates the elements of a primitive array, which are read lazily
     * through the supplied function. Each element is boxed only when it is
     * shown.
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
     * Joins the first elements of a sequence into a short, single-line list,
     * followed by a count of the elements that are not shown:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)
     * }</pre>
     * Each shown element is abbreviated one level deeper and then shortened, so
     * that a nested array cannot make a single element arbitrarily long.
     *
     * @param elements
     *         The elements to show. Only the first elements are read, so the
     *         iterator may be lazy, reading each element only when it is
     *         shown.
     * @param size
     *         The total number of elements in the sequence. This is supplied
     *         separately from the elements, since the iterator cannot tell how
     *         many elements are left without reading them all. The number of
     *         elements not shown is {@code size} minus the number shown.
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

        int shown = 0;

        while (shown < FormatLimits.MAX_ABBREVIATED_ELEMENTS && elements.hasNext()) {

            final String abbreviated = value(elements.next(), depth + 1);
            final String shortened = TextLayout.shorten(abbreviated, FormatLimits.MAX_ABBREVIATED_LENGTH);

            joiner.add(shortened);

            shown++;
        }

        final int hidden = size - shown;

        if (hidden == 0) {
            return joiner.toString();
        }

        joiner.add(TextLayout.ELLIPSIS);

        return joiner + " " + TextLayout.caption(hidden, "more");
    }
}
