package io.github.libzeal.zeal.logic.format;

import org.jspecify.annotations.Nullable;

import java.lang.reflect.Array;
import java.util.*;

/**
 * A utility class containing methods that format the elements of sequences,
 * such as {@link Collection}s and arrays, as short, single-line lists. Each
 * element is abbreviated using {@link ValueFormatter#abbreviate(Object)},
 * followed by a count of the remaining elements:
 * <pre>{@code
 * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)
 * }</pre>
 *
 * @author Justin Albano
 */
public final class SequenceFormatter {

    private static final String SEPARATOR = ", ";

    private SequenceFormatter() {
    }

    /**
     * Formats the elements of a collection as a short, single-line list. The
     * first elements are shown, each abbreviated using
     * {@link ValueFormatter#abbreviate(Object)}, followed by a count of the
     * remaining elements:
     * <pre>{@code
     * [OPEN, PENDING]
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)
     * }</pre>
     * Unlike {@link ValueFormatter#abbreviate(Object)}, this method iterates
     * the supplied collection, so it should only be used for collections that
     * are safe to iterate (avoid use with single-use iterators and
     * collections).
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied collection is {@code null}.
     */
    public static String abbreviate(final Collection<?> elements) {
        return join(elements.iterator(), elements.size(), 0);
    }

    /**
     * Formats the elements of an {@code Object} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [OPEN, CLOSED, (null)]
     * }</pre>
     * Each element is abbreviated using
     * {@link ValueFormatter#abbreviate(Object)}, so nested arrays are also
     * shown element by element, up to a fixed depth.
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final @Nullable Object[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of an {@code int} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+90 more)
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final int[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of a {@code long} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+90 more)
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final long[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of a {@code double} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [0.5, 1.5, 2.5, 3.5, 4.5, 5.5, 6.5, 7.5, 8.5, 9.5, ...] (+90 more)
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final double[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of a {@code float} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [0.5, 1.5, 2.5, 3.5, 4.5, 5.5, 6.5, 7.5, 8.5, 9.5, ...] (+90 more)
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final float[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of a {@code short} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+90 more)
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final short[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of a {@code byte} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+90 more)
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final byte[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of a {@code char} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [a, b, c, d, e, f, g, h, i, j, ...] (+16 more)
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final char[] elements) {
        return abbreviateArray(elements, 0);
    }

    /**
     * Formats the elements of a {@code boolean} array as a short, single-line
     * list. The first elements are shown, followed by a count of the remaining
     * elements:
     * <pre>{@code
     * [true, false]
     * }</pre>
     *
     * @param elements
     *         The elements to format.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String abbreviate(final boolean[] elements) {
        return abbreviateArray(elements, 0);
    }

    static String abbreviateArray(final Object array, final int depth) {
        return join(arrayIterator(array), Array.getLength(array), depth);
    }

    /**
     * Joins the first elements of a sequence into a short, single-line list,
     * followed by a count of the elements that are not shown:
     * <pre>{@code
     * [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, ...] (+40 more)
     * }</pre>
     * Each shown element is abbreviated using
     * {@link ValueFormatter#abbreviate(Object)} and then shortened, so that a
     * nested array cannot make a single element arbitrarily long.
     *
     * @param elements
     *         The elements to show. Only the first elements are read, so this
     *         iterator may supply fewer elements than {@code size}, such as
     *         when only the first elements of an array are copied.
     * @param size
     *         The total number of elements in the sequence. This is supplied
     *         separately from the elements, since the iterator cannot tell how
     *         many elements are left without reading them all. The number of
     *         elements not shown is {@code size} minus the number shown.
     * @param depth
     *         How deeply this sequence is nested within arrays, starting at
     *         {@code 0} for the sequence being formatted. Each element is
     *         abbreviated at {@code depth + 1}, and nested arrays beyond a
     *         fixed depth are shown using their own string representations
     *         rather than element by element. This ensures that an array that
     *         contains itself does not recurse indefinitely.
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

            final String abbreviated = ValueFormatter.abbreviate(elements.next(), depth + 1);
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

    private static Iterator<@Nullable Object> arrayIterator(final Object array) {

        final int length = Math.min(Array.getLength(array), FormatLimits.MAX_ABBREVIATED_ELEMENTS);
        final List<@Nullable Object> elements = new ArrayList<>(length);

        for (int i = 0; i < length; i++) {
            elements.add(Array.get(array, i));
        }

        return elements.iterator();
    }
}
