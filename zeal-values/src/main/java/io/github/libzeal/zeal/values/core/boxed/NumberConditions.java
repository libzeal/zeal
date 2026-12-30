package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.core.boxed.BoxedNumberValue.BoxedNumberOperations;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

record NumberConditions<N extends Number>(
        BoxedNumberOperations<N> operations,
        Condition<N> isMaxValue,
        Condition<N> isMinValue,
        Condition<N> isZero,
        Condition<N> isNotZero,
        Condition<N> isPositive,
        Condition<N> isNotPositive,
        Condition<N> isNegative,
        Condition<N> isNotNegative
) {

    private static final String CANNOT_COMPARE_TO_NULL = "Cannot compare to (null)";

    static <N extends Number> NumberConditions<N> of(final BoxedNumberOperations<N> operations) {

        final N zero = operations.zero();
        final Condition<N> isZero = equalTo("isZero", zero, operations);

        return new NumberConditions<>(
                operations,
                equalTo("isMaxValue", operations.max(), operations),
                equalTo("isMinValue", operations.min(), operations),
                isZero,
                isZero.negated(ConditionName.of("isNotZero")),
                comparison(ConditionName.of("isPositive"), ">", zero, operations::gt),
                comparison(ConditionName.of("isNotPositive"), "<=", zero, operations::lte),
                comparison(ConditionName.of("isNegative"), "<", zero, operations::lt),
                comparison(ConditionName.of("isNotNegative"), ">=", zero, operations::gte)
        );
    }

    private static <N extends Number> Condition<N> equalTo(
            final String name,
            final N value,
            final BoxedNumberOperations<N> operations
    ) {
        return ConditionBuilder.<N>of(n -> operations.eq(n, value))
                .name(ConditionName.of(name))
                .expectedValue(value)
                .build();
    }

    private static <N extends Number> Condition<N> comparison(
            final Description name,
            final String operator,
            final @Nullable N value,
            final BiPredicate<N, N> test
    ) {

        if (value == null) {
            return Conditions.fail(name, CANNOT_COMPARE_TO_NULL);
        }

        return ConditionBuilder.<N>of(n -> test.test(n, value))
                .name(name)
                .expected(Statement.of(operator + " ").value(value))
                .build();
    }

    Condition<N> isLessThan(final @Nullable N value) {
        return comparison(ConditionName.of("isLessThan", value), "<", value, operations::lt);
    }

    Condition<N> isGreaterThan(final @Nullable N value) {
        return comparison(ConditionName.of("isGreaterThan", value), ">", value, operations::gt);
    }

    Condition<N> isLessThanOrEqualTo(final @Nullable N value) {
        return comparison(ConditionName.of("isLessThanOrEqualTo", value), "<=", value, operations::lte);
    }

    Condition<N> isGreaterThanOrEqualTo(final @Nullable N value) {
        return comparison(ConditionName.of("isGreaterThanOrEqualTo", value), ">=", value, operations::gte);
    }
}
