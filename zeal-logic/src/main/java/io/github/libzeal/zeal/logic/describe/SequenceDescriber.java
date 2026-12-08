package io.github.libzeal.zeal.logic.describe;

import org.jspecify.annotations.Nullable;

import java.util.Collection;

import static java.util.Objects.requireNonNull;

/**
 * A utility class containing methods that describe the elements of sequences,
 * such as {@link Collection}s and arrays, as lists. Each element is abbreviated
 * using {@link ValueDescriber#inline(Object)}, followed by a count of the
 * remaining elements:
 * <pre>{@code
 * [1, 2, 3, 4, ...] (+40 more)
 * }</pre>
 *
 * @author Justin Albano
 */
public final class SequenceDescriber {

    private SequenceDescriber() {
    }

    /**
     * Describes the elements of a collection as a list. The first elements are
     * included, each described using {@link ValueDescriber#inline(Object)},
     * followed by a count of the remaining elements:
     * <pre>{@code
     * [OPEN, PENDING]
     * [1, 2, 3, 4, ...] (+40 more)
     * }</pre>
     * Unlike {@link ValueDescriber#inline(Object)}, this method iterates the
     * supplied collection, so it should only be used for collections that are
     * safe to iterate (avoid use with single-use iterators and collections).
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied collection is {@code null}.
     */
    public static String inline(final Collection<?> elements) {
        return Abbreviator.collection(elements);
    }

    /**
     * Describes the elements of an {@code Object} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [OPEN, CLOSED, (null)]
     * }</pre>
     * Each element is abbreviated using {@link ValueDescriber#inline(Object)},
     * so nested arrays are also shown element by element, up to a fixed depth.
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final @Nullable Object[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of an {@code int} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [1, 2, 3, 4, ...] (+75 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final int[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of a {@code long} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [1, 2, 3, 4, ...] (+75 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final long[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of a {@code double} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [0.5, 1.5, 2.5, 4.5, ...] (+75 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final double[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of a {@code float} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [0.5, 1.5, 2.5, 4.5, ...] (+75 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final float[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of a {@code short} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [1, 2, 3, 4, ...] (+75 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final short[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of a {@code byte} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [1, 2, 3, 4, ...] (+75 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final byte[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of a {@code char} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [a, b, c, d, ...] (+10 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final char[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }

    /**
     * Describes the elements of a {@code boolean} array as a list. The first
     * elements are included, followed by a count of the remaining elements:
     * <pre>{@code
     * [true, false, ...] (+5 more)
     * }</pre>
     *
     * @param elements
     *         The elements to describe.
     *
     * @return The abbreviated elements (as a string).
     *
     * @throws NullPointerException
     *         The supplied array is {@code null}.
     */
    public static String inline(final boolean[] elements) {
        return Abbreviator.value(requireNonNull(elements));
    }
}
