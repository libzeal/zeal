package io.github.libzeal.zeal.values.sdk;

/**
 * The operations used to rank the subject of a value against other values.
 * <p>
 * The operations of a type with values that have no order, such as {@code NaN},
 * return {@code false} for those values.
 *
 * @param <T>
 *         The type of the values.
 *
 * @author Justin Albano
 * @see RankedConditions
 */
public interface RankOperations<T> {

    /**
     * Obtains operations that use the natural order of a type, which is defined
     * by {@link Comparable#compareTo(Object)}.
     *
     * @param <T>
     *         The type of the values.
     *
     * @return The operations.
     */
    static <T extends Comparable<? super T>> RankOperations<T> natural() {
        return new NaturalOrder<>();
    }

    /**
     * Checks if the first value is less than the second value.
     *
     * @param a
     *         The first value.
     * @param b
     *         The second value.
     *
     * @return True if the first value is less than the second value; false
     * otherwise.
     */
    boolean lt(T a, T b);

    /**
     * Checks if the first value is less than or equal to the second value.
     *
     * @param a
     *         The first value.
     * @param b
     *         The second value.
     *
     * @return True if the first value is less than or equal to the second
     * value; false otherwise.
     */
    boolean lte(T a, T b);

    /**
     * Checks if the first value is greater than the second value.
     *
     * @param a
     *         The first value.
     * @param b
     *         The second value.
     *
     * @return True if the first value is greater than the second value; false
     * otherwise.
     */
    default boolean gt(final T a, final T b) {
        return lt(b, a);
    }

    /**
     * Checks if the first value is greater than or equal to the second value.
     *
     * @param a
     *         The first value.
     * @param b
     *         The second value.
     *
     * @return True if the first value is greater than or equal to the second
     * value; false otherwise.
     */
    default boolean gte(final T a, final T b) {
        return lte(b, a);
    }
}
