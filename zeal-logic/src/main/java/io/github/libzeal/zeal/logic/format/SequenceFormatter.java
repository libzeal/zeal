package io.github.libzeal.zeal.logic.format;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

import static java.util.Objects.requireNonNull;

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
        return Abbreviator.collection(elements);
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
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
        return Abbreviator.value(requireNonNull(elements));
    }
}
