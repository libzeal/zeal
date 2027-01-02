package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.values.BaseValue;
import org.jspecify.annotations.Nullable;

/**
 * A value representing a boxed {@link Number}.
 *
 * @param <N>
 *         The {@link Number} type.
 * @param <V>
 *         The value type (the implementation type of this class).
 *
 * @author Justin Albano
 */
public abstract sealed class BaseNumberValue<N extends Number, V extends BaseNumberValue<N, V>>
        extends BaseValue<N, V>
        implements Ranked<N, V>, Signed<V>
        permits BaseWholeNumberValue, BaseFloatingPointValue {

    private final NumberConditions<N> conditions;

    BaseNumberValue(final @Nullable N subject, final String name, final NumberConditions<N> conditions) {
        super(subject, name);
        this.conditions = conditions;
    }

    /**
     * Checks if the subject is less than the supplied value.
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isLessThan(final @Nullable N value) {
        return append(conditions.isLessThan(value));
    }

    /**
     * Checks if the subject is greater than the supplied value.
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isGreaterThan(final @Nullable N value) {
        return append(conditions.isGreaterThan(value));
    }

    /**
     * Checks if the subject is less than or equal to the supplied value.
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isLessThanOrEqualTo(final @Nullable N value) {
        return append(conditions.isLessThanOrEqualTo(value));
    }

    /**
     * Checks if the subject is greater than or equal to the supplied value.
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isGreaterThanOrEqualTo(final @Nullable N value) {
        return append(conditions.isGreaterThanOrEqualTo(value));
    }

    /**
     * Checks if the subject is equal to the maximum {@link N} value.
     *
     * @return This value (fluent interface).
     */
    public V isMaxValue() {
        return append(conditions.isMaxValue());
    }

    /**
     * Checks if the subject is equal to the minimum {@link N} value.
     *
     * @return This value (fluent interface).
     */
    public V isMinValue() {
        return append(conditions.isMinValue());
    }

    /**
     * Checks if the subject is equal to 0.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isZero() {
        return append(conditions.isZero());
    }

    /**
     * Checks if the subject is not equal to 0.
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isNotZero() {
        return append(conditions.isNotZero());
    }

    /**
     * Checks if the subject is positive (greater than 0).
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isPositive() {
        return append(conditions.isPositive());
    }

    /**
     * Checks if the subject is not positive (less than or equal to 0).
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isNotPositive() {
        return append(conditions.isNotPositive());
    }

    /**
     * Checks if the subject is negative (less than 0).
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isNegative() {
        return append(conditions.isNegative());
    }

    /**
     * Checks if the subject is not negative (greater than or equal to 0).
     *
     * @return This value (fluent interface).
     */
    @Override
    public V isNotNegative() {
        return append(conditions.isNotNegative());
    }

    /**
     * Alias for {@link #isLessThan}
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #isLessThan
     */
    public V lt(final @Nullable N value) {
        return isLessThan(value);
    }

    /**
     * Alias for {@link #isGreaterThan}
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #isGreaterThan
     */
    public V gt(final @Nullable N value) {
        return isGreaterThan(value);
    }

    /**
     * Alias for {@link #isLessThanOrEqualTo}
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #isLessThanOrEqualTo
     */
    public V lte(final @Nullable N value) {
        return isLessThanOrEqualTo(value);
    }

    /**
     * Alias for {@link #isGreaterThanOrEqualTo}
     *
     * @param value
     *         The value to compare. This predicate will fail if the supplied
     *         value is {@code null}.
     *
     * @return This value (fluent interface).
     *
     * @see #isGreaterThanOrEqualTo
     */
    public V gte(final @Nullable N value) {
        return isGreaterThanOrEqualTo(value);
    }

    /**
     * A set of operations common to all boxed numbers.
     *
     * @param <N>
     *         The boxed number type.
     *
     * @author Justin Albano
     */
    interface NumberOperations<N extends Number> {

        /**
         * Obtains the zero value for the numeric subtype.
         *
         * @return The zero value for the numeric subtype.
         */
        N zero();

        /**
         * Obtains the minimum value for the numeric subtype.
         *
         * @return The minimum value for the numeric subtype.
         */
        N min();

        /**
         * Obtains the maximum value for the numeric subtype.
         *
         * @return The maximum value for the numeric subtype.
         */
        N max();

        /**
         * Checks if the supplied values are equal.
         *
         * @param a
         *         The first value.
         * @param b
         *         The second value.
         *
         * @return True if the supplied values are equal; false otherwise.
         */
        boolean eq(N a, N b);

        /**
         * Checks if the first supplied value is less than the second supplied
         * value.
         *
         * @param a
         *         The first value.
         * @param b
         *         The second value.
         *
         * @return True if the first supplied value is less than the second
         * supplied value; false otherwise.
         */
        boolean lt(N a, N b);

        /**
         * Checks if the first supplied value is greater than the second
         * supplied value.
         *
         * @param a
         *         The first value.
         * @param b
         *         The second value.
         *
         * @return True if the first supplied value is greater than the second
         * supplied value; false otherwise.
         */
        boolean gt(N a, N b);

        /**
         * Checks if the first supplied value is greater than or equal to the
         * second supplied value.
         *
         * @param a
         *         The first value.
         * @param b
         *         The second value.
         *
         * @return True if the first supplied value is greater than or equal to
         * the second supplied value; false otherwise.
         */
        boolean lte(N a, N b);

        /**
         * Checks if the first supplied value is less than or equal to the
         * second supplied value.
         *
         * @param a
         *         The first value.
         * @param b
         *         The second value.
         *
         * @return True if the first supplied value is less than or equal to the
         * second supplied value; false otherwise.
         */
        boolean gte(N a, N b);
    }
}
