package io.github.libzeal.zeal.values.core;

import org.jspecify.annotations.Nullable;

/**
 * A value whose subject can be ranked (greater than, less than, etc.) against
 * other values, such as a number, a string, or a date.
 * <p>
 * Some subjects have no order, such as {@code NaN}. These subjects are neither
 * less than, equal to, nor greater than any other value, so all of the
 * comparisons fail. Therefore, {@link #isLessThan} is not always the opposite
 * of {@link #isGreaterThanOrEqualTo}.
 *
 * @param <T>
 *         The type of the subject.
 * @param <V>
 *         The type of the implementing value (used for fluent interfaces).
 *
 * @author Justin Albano
 * @see ComparableLike
 */
public interface Ranked<T, V extends Ranked<T, V>> {

    /**
     * Checks if the subject is less than the supplied value. The condition
     * fails if this value is {@code null}.
     *
     * @param value
     *         The value to compare.
     *
     * @return This value (fluent interface).
     */
    V isLessThan(@Nullable T value);

    /**
     * Checks if the subject is less than or equal to the supplied value. The
     * condition fails if this value is {@code null}.
     *
     * @param value
     *         The value to compare.
     *
     * @return This value (fluent interface).
     */
    V isLessThanOrEqualTo(@Nullable T value);

    /**
     * Checks if the subject is greater than the supplied value. The condition
     * fails if this value is {@code null}.
     *
     * @param value
     *         The value to compare.
     *
     * @return This value (fluent interface).
     */
    V isGreaterThan(@Nullable T value);

    /**
     * Checks if the subject is greater than or equal to the supplied value. The
     * condition fails if this value is {@code null}.
     *
     * @param value
     *         The value to compare.
     *
     * @return This value (fluent interface).
     */
    V isGreaterThanOrEqualTo(@Nullable T value);

    /**
     * Checks if the subject is between the supplied bounds, which are included.
     * For example, the ages of Frodo (33) and Bilbo (111) are both between 33
     * and 111. The condition fails if either bound is {@code null}.
     *
     * @param lower
     *         The lower bound (inclusive).
     * @param upper
     *         The upper bound (inclusive).
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The lower bound is greater than the upper bound, or either bound
     *         has no order, such as {@code NaN}.
     */
    V isBetween(@Nullable T lower, @Nullable T upper);

    /**
     * Checks if the subject is not between the supplied bounds, which are
     * included. Therefore, a subject that is equal to either bound fails.
     * <p>
     * A subject that has no order, such as {@code NaN}, is not between any
     * bounds, so the condition passes. The condition fails if either bound is
     * {@code null}.
     *
     * @param lower
     *         The lower bound (inclusive).
     * @param upper
     *         The upper bound (inclusive).
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The lower bound is greater than the upper bound, or either bound
     *         has no order, such as {@code NaN}.
     */
    V isNotBetween(@Nullable T lower, @Nullable T upper);
}
