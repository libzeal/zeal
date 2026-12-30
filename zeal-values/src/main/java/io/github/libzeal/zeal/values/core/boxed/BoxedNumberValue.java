package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.ObjectValue;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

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
public abstract sealed class BoxedNumberValue<N extends Number, V extends BoxedNumberValue<N, V>>
        extends ObjectValue<N, V>
        permits BoxedWholeNumberValue, BaseBoxedFloatingPointValue {

    private static final String CANNOT_COMPARE_TO_NULL = "Cannot compare to (null)";

    private final BoxedNumberOperations<N> operations;

    BoxedNumberValue(final @Nullable N subject, final String name, final BoxedNumberOperations<N> operations) {
        super(subject, name);
        this.operations = operations;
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
    public V isLessThan(final @Nullable N value) {
        return append(comparison(ConditionName.of("isLessThan", value), "<", value, operations::lt));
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
    public V isGreaterThan(final @Nullable N value) {
        return append(comparison(ConditionName.of("isGreaterThan", value), ">", value, operations::gt));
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
    public V isLessThanOrEqualTo(final @Nullable N value) {
        return append(comparison(ConditionName.of("isLessThanOrEqualTo", value), "<=", value, operations::lte));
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
    public V isGreaterThanOrEqualTo(final @Nullable N value) {
        return append(comparison(ConditionName.of("isGreaterThanOrEqualTo", value), ">=", value, operations::gte));
    }

    private Condition<N> comparison(
            final Description name,
            final String operator,
            final @Nullable N value,
            final BiPredicate<N, N> test
    ) {

        if (value == null) {
            return Conditions.fail(name, CANNOT_COMPARE_TO_NULL);
        }

        return expression(n -> test.test(n, value))
                .name(name)
                .expected(Statement.of(operator + " ").value(value))
                .build();
    }

    /**
     * Checks if the subject is equal to the maximum {@link N} value.
     *
     * @return This value (fluent interface).
     */
    public V isMaxValue() {
        return append(
                expression(n -> operations.eq(n, operations.max()))
                        .name(ConditionName.of("isMaxValue"))
                        .expectedValue(operations.max())
                        .build()
        );
    }

    /**
     * Checks if the subject is equal to the minimum {@link N} value.
     *
     * @return This value (fluent interface).
     */
    public V isMinValue() {
        return append(
                expression(n -> operations.eq(n, operations.min()))
                        .name(ConditionName.of("isMinValue"))
                        .expectedValue(operations.min())
                        .build()
        );
    }

    /**
     * Checks if the subject is equal to 0.
     *
     * @return This value (fluent interface).
     */
    public V isZero() {
        return append(zeroCondition());
    }

    /**
     * Checks if the subject is not equal to 0.
     *
     * @return This value (fluent interface).
     */
    public V isNotZero() {
        return append(zeroCondition().negated(ConditionName.of("isNotZero")));
    }

    private Condition<N> zeroCondition() {
        return expression(n -> operations.eq(n, operations.zero()))
                .name(ConditionName.of("isZero"))
                .expectedValue(operations.zero())
                .build();
    }

    /**
     * Checks if the subject is positive (greater than 0).
     *
     * @return This value (fluent interface).
     */
    public V isPositive() {
        return append(comparison(ConditionName.of("isPositive"), ">", operations.zero(), operations::gt));
    }

    /**
     * Checks if the subject is not positive (less than or equal to 0).
     *
     * @return This value (fluent interface).
     */
    public V isNotPositive() {
        return append(comparison(ConditionName.of("isNotPositive"), "<=", operations.zero(), operations::lte));
    }

    /**
     * Checks if the subject is negative (less than 0).
     *
     * @return This value (fluent interface).
     */
    public V isNegative() {
        return append(comparison(ConditionName.of("isNegative"), "<", operations.zero(), operations::lt));
    }

    /**
     * Checks if the subject is not negative (greater than or equal to 0).
     *
     * @return This value (fluent interface).
     */
    public V isNotNegative() {
        return append(comparison(ConditionName.of("isNotNegative"), ">=", operations.zero(), operations::gte));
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
    interface BoxedNumberOperations<N extends Number> {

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
