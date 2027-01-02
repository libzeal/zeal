package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.core.BaseNumberValue.NumberOperations;
import io.github.libzeal.zeal.values.sdk.RankedConditions;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

/**
 * The conditions of a boxed number.
 * <p>
 * The conditions without arguments, such as {@code isPositive}, are created
 * once for each type of number and shared by every value of that type. The
 * conditions with an argument, such as {@code isLessThan}, are created each
 * time they are used.
 *
 * @param <N>
 *         The type of the number.
 *
 * @author Justin Albano
 */
final class NumberConditions<N extends Number> {

    private final NumberOperations<N> operations;
    private final Condition<N> isMaxValue;
    private final Condition<N> isNotMaxValue;
    private final Condition<N> isMinValue;
    private final Condition<N> isNotMinValue;
    private final Condition<N> isZero;
    private final Condition<N> isNotZero;
    private final Condition<N> isPositive;
    private final Condition<N> isNotPositive;
    private final Condition<N> isNegative;
    private final Condition<N> isNotNegative;

    /**
     * Creates the conditions of a type of number.
     *
     * @param operations
     *         The operations used to compare numbers of that type.
     */
    NumberConditions(final NumberOperations<N> operations) {

        final N zero = operations.zero();

        this.operations = operations;
        this.isMaxValue = equalTo("isMaxValue", operations.max(), operations);
        this.isNotMaxValue = isMaxValue.negated(ConditionName.of("isNotMaxValue"));
        this.isMinValue = equalTo("isMinValue", operations.min(), operations);
        this.isNotMinValue = isMinValue.negated(ConditionName.of("isNotMinValue"));
        this.isZero = equalTo("isZero", zero, operations);
        this.isNotZero = isZero.negated(ConditionName.of("isNotZero"));
        this.isPositive = comparison(ConditionName.of("isPositive"), ">", zero, operations::gt);
        this.isNotPositive = comparison(ConditionName.of("isNotPositive"), "<=", zero, operations::lte);
        this.isNegative = comparison(ConditionName.of("isNegative"), "<", zero, operations::lt);
        this.isNotNegative = comparison(ConditionName.of("isNotNegative"), ">=", zero, operations::gte);
    }

    private static <N extends Number> Condition<N> equalTo(
            final String name,
            final N value,
            final NumberOperations<N> operations
    ) {
        return ConditionBuilder.<N>of(n -> operations.eq(n, value))
                .name(ConditionName.of(name))
                .expectedValue(value)
                .build();
    }

    private static <N extends Number> Condition<N> comparison(
            final Description name,
            final String operator,
            final N value,
            final BiPredicate<N, N> test
    ) {
        return ConditionBuilder.<N>of(n -> test.test(n, value))
                .name(name)
                .expected(Statement.of(operator + " ").value(value))
                .build();
    }

    Condition<N> isMaxValue() {
        return isMaxValue;
    }

    Condition<N> isNotMaxValue() {
        return isNotMaxValue;
    }

    Condition<N> isMinValue() {
        return isMinValue;
    }

    Condition<N> isNotMinValue() {
        return isNotMinValue;
    }

    Condition<N> isZero() {
        return isZero;
    }

    Condition<N> isNotZero() {
        return isNotZero;
    }

    Condition<N> isPositive() {
        return isPositive;
    }

    Condition<N> isNotPositive() {
        return isNotPositive;
    }

    Condition<N> isNegative() {
        return isNegative;
    }

    Condition<N> isNotNegative() {
        return isNotNegative;
    }

    Condition<N> isLessThan(final @Nullable N value) {
        return RankedConditions.isLessThan(value, operations);
    }

    Condition<N> isGreaterThan(final @Nullable N value) {
        return RankedConditions.isGreaterThan(value, operations);
    }

    Condition<N> isLessThanOrEqualTo(final @Nullable N value) {
        return RankedConditions.isLessThanOrEqualTo(value, operations);
    }

    Condition<N> isGreaterThanOrEqualTo(final @Nullable N value) {
        return RankedConditions.isGreaterThanOrEqualTo(value, operations);
    }

    Condition<N> isBetween(final @Nullable N lower, final @Nullable N upper) {
        return RankedConditions.isBetween(lower, upper, operations);
    }

    Condition<N> isNotBetween(final @Nullable N lower, final @Nullable N upper) {
        return RankedConditions.isNotBetween(lower, upper, operations);
    }
}
