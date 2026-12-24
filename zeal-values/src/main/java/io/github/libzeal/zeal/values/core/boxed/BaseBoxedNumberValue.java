package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.values.sdk.BaseValue;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

abstract class BaseBoxedNumberValue<N extends Number, V extends BaseBoxedNumberValue<N, V>>
        extends BaseValue<N, V>
        implements BoxedNumberValue<N, V> {

    private static final String CANNOT_COMPARE_TO_NULL = "Cannot compare to (null)";

    private final BoxedNumberOperations<N> operations;

    BaseBoxedNumberValue(final @Nullable N subject, final String name, final BoxedNumberOperations<N> operations) {
        super(subject, name);
        this.operations = operations;
    }

    @Override
    public V isLessThan(final @Nullable N value) {
        return append(comparison(Names.of("isLessThan", value), "<", value, operations::lt));
    }

    @Override
    public V isGreaterThan(final @Nullable N value) {
        return append(comparison(Names.of("isGreaterThan", value), ">", value, operations::gt));
    }

    @Override
    public V isLessThanOrEqualTo(final @Nullable N value) {
        return append(comparison(Names.of("isLessThanOrEqualTo", value), "<=", value, operations::lte));
    }

    @Override
    public V isGreaterThanOrEqualTo(final @Nullable N value) {
        return append(comparison(Names.of("isGreaterThanOrEqualTo", value), ">=", value, operations::gte));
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
                .expected(Phrase.of(operator + " ").value(value))
                .build();
    }

    @Override
    public V isMaxValue() {
        return append(
                expression(n -> operations.eq(n, operations.max()))
                        .name(Names.of("isMaxValue"))
                        .expectedValue(operations.max())
                        .build()
        );
    }

    @Override
    public V isMinValue() {
        return append(
                expression(n -> operations.eq(n, operations.min()))
                        .name(Names.of("isMinValue"))
                        .expectedValue(operations.min())
                        .build()
        );
    }

    @Override
    public V isZero() {
        return append(zeroCondition());
    }

    @Override
    public V isNotZero() {
        return append(zeroCondition().negated(Names.of("isNotZero")));
    }

    private Condition<N> zeroCondition() {
        return expression(n -> operations.eq(n, operations.zero()))
                .name(Names.of("isZero"))
                .expectedValue(operations.zero())
                .build();
    }

    @Override
    public V isPositive() {
        return append(comparison(Names.of("isPositive"), ">", operations.zero(), operations::gt));
    }

    @Override
    public V isNotPositive() {
        return append(comparison(Names.of("isNotPositive"), "<=", operations.zero(), operations::lte));
    }

    @Override
    public V isNegative() {
        return append(comparison(Names.of("isNegative"), "<", operations.zero(), operations::lt));
    }

    @Override
    public V isNotNegative() {
        return append(comparison(Names.of("isNotNegative"), ">=", operations.zero(), operations::gte));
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
