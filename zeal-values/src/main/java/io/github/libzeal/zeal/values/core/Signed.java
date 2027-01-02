package io.github.libzeal.zeal.values.core;

/**
 * A value whose subject has a sign, such as a number or a duration. Zero is
 * neither positive nor negative.
 *
 * @param <V>
 *         The type of the implementing value (used for fluent interfaces).
 *
 * @author Justin Albano
 */
public interface Signed<V extends Signed<V>> {

    /**
     * Checks if the subject is equal to zero.
     *
     * @return This value (fluent interface).
     */
    V isZero();

    /**
     * Checks if the subject is not equal to zero.
     *
     * @return This value (fluent interface).
     */
    V isNotZero();

    /**
     * Checks if the subject is positive (greater than zero).
     *
     * @return This value (fluent interface).
     */
    V isPositive();

    /**
     * Checks if the subject is not positive (less than or equal to zero).
     *
     * @return This value (fluent interface).
     */
    V isNotPositive();

    /**
     * Checks if the subject is negative (less than zero).
     *
     * @return This value (fluent interface).
     */
    V isNegative();

    /**
     * Checks if the subject is not negative (greater than or equal to zero).
     *
     * @return This value (fluent interface).
     */
    V isNotNegative();
}
