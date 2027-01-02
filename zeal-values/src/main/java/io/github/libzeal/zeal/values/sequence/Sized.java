package io.github.libzeal.zeal.values.sequence;

/**
 * A value with a finite size.
 *
 * @param <V>
 *         The type of the implementing value (used for fluent interfaces).
 *
 * @author Justin Albano
 */
public interface Sized<V extends Sized<V>> {

    /**
     * Checks if the value is empty.
     *
     * @return This value (fluent interface).
     */
    V isEmpty();

    /**
     * Checks if the value is not empty.
     *
     * @return This value (fluent interface).
     */
    V isNotEmpty();

    /**
     * Checks if the value has the supplied size.
     *
     * @param size
     *         The desired size.
     *
     * @return This value (fluent interface).
     */
    V hasSizeOf(int size);

    /**
     * Checks if the value does not have the supplied size.
     *
     * @param size
     *         The undesired size.
     *
     * @return This value (fluent interface).
     */
    V doesNotHaveSizeOf(int size);

    /**
     * Checks if the value is longer than the supplied size.
     *
     * @param size
     *         The desired lower bound.
     *
     * @return This value (fluent interface).
     */
    V isLongerThan(int size);

    /**
     * Checks if the value is longer than or equal to the supplied size.
     *
     * @param size
     *         The desired lower bound.
     *
     * @return This value (fluent interface).
     */
    V isLongerThanOrEqualTo(int size);

    /**
     * Checks if the value is shorter than the supplied size.
     *
     * @param size
     *         The desired upper bound.
     *
     * @return This value (fluent interface).
     */
    V isShorterThan(int size);

    /**
     * Checks if the value is shorter than or equal to the supplied size.
     *
     * @param size
     *         The desired upper bound.
     *
     * @return This value (fluent interface).
     */
    V isShorterThanOrEqualTo(int size);

    /**
     * Checks if the size of the value is between the supplied bounds, which are
     * included.
     *
     * @param lower
     *         The lower bound (inclusive).
     * @param upper
     *         The upper bound (inclusive).
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The lower bound is greater than the upper bound.
     */
    V hasSizeBetween(int lower, int upper);

    /**
     * Checks if the size of the value is not between the supplied bounds, which
     * are included. Therefore, a size that is equal to either bound fails.
     *
     * @param lower
     *         The lower bound (inclusive).
     * @param upper
     *         The upper bound (inclusive).
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The lower bound is greater than the upper bound.
     */
    V doesNotHaveSizeBetween(int lower, int upper);
}
