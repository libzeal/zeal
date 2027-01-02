package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Conditions;
import io.github.libzeal.zeal.logic.unary.Statement;
import io.github.libzeal.zeal.values.core.ComparableLike;
import io.github.libzeal.zeal.values.core.Ranked;
import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

/**
 * Creates the conditions of a {@link Ranked} value.
 * <p>
 * A value whose subject is {@link Comparable} does not need this class, since
 * {@link ComparableLike} already provides these conditions. This class is for
 * values that compare their subjects in another way, which is supplied using
 * {@link RankOperations}.
 *
 * @author Justin Albano
 */
public final class RankedConditions {

    private static final String CANNOT_COMPARE_TO_NULL = "Cannot compare to (null)";

    private RankedConditions() {
    }

    /**
     * Creates a condition that checks if the subject is less than the supplied
     * value.
     *
     * @param value
     *         The value to compare. The condition fails if this value is
     *         {@code null}.
     * @param ops
     *         The operations used to compare the values.
     * @param <T>
     *         The type of the subject.
     *
     * @return The condition.
     */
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

    /**
     * Creates a condition that checks if the subject is less than or equal to
     * the supplied value.
     *
     * @param value
     *         The value to compare. The condition fails if this value is
     *         {@code null}.
     * @param ops
     *         The operations used to compare the values.
     * @param <T>
     *         The type of the subject.
     *
     * @return The condition.
     */
    public static <T> Condition<T> isLessThanOrEqualTo(final @Nullable T value, final RankOperations<T> ops) {
        return comparison(ConditionName.of("isLessThanOrEqualTo", value), "<=", value, ops::lte);
    }

    /**
     * Creates a condition that checks if the subject is greater than the
     * supplied value.
     *
     * @param value
     *         The value to compare. The condition fails if this value is
     *         {@code null}.
     * @param ops
     *         The operations used to compare the values.
     * @param <T>
     *         The type of the subject.
     *
     * @return The condition.
     */
    public static <T> Condition<T> isGreaterThan(final @Nullable T value, final RankOperations<T> ops) {
        return comparison(ConditionName.of("isGreaterThan", value), ">", value, ops::gt);
    }

    /**
     * Creates a condition that checks if the subject is greater than or equal
     * to the supplied value.
     *
     * @param value
     *         The value to compare. The condition fails if this value is
     *         {@code null}.
     * @param ops
     *         The operations used to compare the values.
     * @param <T>
     *         The type of the subject.
     *
     * @return The condition.
     */
    public static <T> Condition<T> isGreaterThanOrEqualTo(final @Nullable T value, final RankOperations<T> ops) {
        return comparison(ConditionName.of("isGreaterThanOrEqualTo", value), ">=", value, ops::gte);
    }

    /**
     * Creates a condition that checks if the subject is between the supplied
     * bounds, which are included.
     * <p>
     * If the condition fails, the hint states which bound was exceeded.
     *
     * @param lower
     *         The lower bound (inclusive). The condition fails if this bound is
     *         {@code null}.
     * @param upper
     *         The upper bound (inclusive). The condition fails if this bound is
     *         {@code null}.
     * @param ops
     *         The operations used to compare the values.
     * @param <T>
     *         The type of the subject.
     *
     * @return The condition.
     *
     * @throws IllegalArgumentException
     *         The lower bound is greater than the upper bound, or either bound
     *         has no order, such as {@code NaN}. The message does not include
     *         the bounds, since they may be used to check a secret.
     */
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

    /**
     * Creates a condition that checks if the subject is not between the
     * supplied bounds, which are included. Therefore, a subject that is equal
     * to either bound fails.
     * <p>
     * A subject that has no order, such as {@code NaN}, is not between any
     * bounds, so the condition passes.
     *
     * @param lower
     *         The lower bound (inclusive). The condition fails if this bound is
     *         {@code null}.
     * @param upper
     *         The upper bound (inclusive). The condition fails if this bound is
     *         {@code null}.
     * @param ops
     *         The operations used to compare the values.
     * @param <T>
     *         The type of the subject.
     *
     * @return The condition.
     *
     * @throws IllegalArgumentException
     *         The lower bound is greater than the upper bound, or either bound
     *         has no order, such as {@code NaN}. The message does not include
     *         the bounds, since they may be used to check a secret.
     */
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
