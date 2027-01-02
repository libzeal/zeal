package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

public final class RankedConditions {

    private static final String CANNOT_COMPARE_TO_NULL = "Cannot compare to (null)";

    private RankedConditions() {
    }

    public static <T> Condition<T> isLessThan(final @Nullable T value, final RankOperations<T> ops) {
        return comparison(ConditionName.of("isLessThan", value), "<", value, ops::lt);
    }

    private static <T> Condition<T> comparison(
            final Description name,
            final String operator,
            final @Nullable T value,
            final BiPredicate<T, T> test
    ) {

        if (value == null) {
            return Conditions.fail(name, CANNOT_COMPARE_TO_NULL);
        }

        return ConditionBuilder.<T>of(subject -> test.test(subject, value))
                .name(name)
                .expected(Statement.of(operator + " ").value(value))
                .build();
    }

    public static <T> Condition<T> isLessThanOrEqualTo(final @Nullable T value, final RankOperations<T> ops) {
        return comparison(ConditionName.of("isLessThanOrEqualTo", value), "<=", value, ops::lte);
    }

    public static <T> Condition<T> isGreaterThan(final @Nullable T value, final RankOperations<T> ops) {
        return comparison(ConditionName.of("isGreaterThan", value), ">", value, ops::gt);
    }

    public static <T> Condition<T> isGreaterThanOrEqualTo(final @Nullable T value, final RankOperations<T> ops) {
        return comparison(ConditionName.of("isGreaterThanOrEqualTo", value), ">=", value, ops::gte);
    }

    public static <T> Condition<T> isBetween(
            final @Nullable T lower,
            final @Nullable T upper,
            final RankOperations<T> ops
    ) {

        final ConditionName name = ConditionName.of("isBetween", lower, upper);

        if (lower == null || upper == null) {
            return Conditions.fail(name, CANNOT_COMPARE_TO_NULL);
        }

        requireOrdered(lower, upper, ops);

        return ConditionBuilder.<T>of(subject -> ops.gte(subject, lower) && ops.lte(subject, upper))
                .name(name)
                .expected(Statement.ofValue(lower).literal(" to ").value(upper))
                .hint(context -> outside(context.observed(), lower, upper, ops))
                .explanation(context -> Statement.ofValue(context.observed())
                        .literal(" is between the lower bound of ")
                        .value(lower)
                        .literal(" and the upper bound of ")
                        .value(upper))
                .build();
    }

    private static <T> void requireOrdered(final T lower, final T upper, final RankOperations<T> ops) {
        // The bounds are left out of the message, since they may be used to
        // check a secret
        if (!ops.lte(lower, upper)) {
            throw new IllegalArgumentException("The lower bound must be less than or equal to the upper bound");
        }
    }

    private static <T> Statement outside(
            final T subject,
            final T lower,
            final T upper,
            final RankOperations<T> ops
    ) {

        final Statement value = Statement.ofValue(subject);

        if (ops.lt(subject, lower)) {
            return value.literal(" is less than the lower bound of ").value(lower);
        }
        else if (ops.gt(subject, upper)) {
            return value.literal(" is greater than the upper bound of ").value(upper);
        }
        else {
            // Some values have no order, such as NaN
            return value.literal(" is not between any bounds");
        }
    }

    public static <T> Condition<T> isNotBetween(
            final @Nullable T lower,
            final @Nullable T upper,
            final RankOperations<T> ops
    ) {

        final ConditionName name = ConditionName.of("isNotBetween", lower, upper);

        if (lower == null || upper == null) {
            return Conditions.fail(name, CANNOT_COMPARE_TO_NULL);
        }

        return isBetween(lower, upper, ops).negated(name);
    }
}
