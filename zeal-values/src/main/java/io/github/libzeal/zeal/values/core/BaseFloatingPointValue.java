package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

abstract sealed class BaseFloatingPointValue<N extends Number, V extends BaseFloatingPointValue<N, V>>
        extends BaseNumberValue<N, V>
        permits FloatValue, DoubleValue {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Number> IS_FINITE = ConditionBuilder.<Number>of(n -> Double.isFinite(n.doubleValue()))
            .name(ConditionName.of("isFinite"))
            .expected("finite")
            .build();
    private static final Condition<Number> IS_NOT_FINITE = IS_FINITE.negated(ConditionName.of("isNotFinite"));
    private static final Condition<Number> IS_INFINITE = ConditionBuilder.<Number>of(n -> Double.isInfinite(n.doubleValue()))
            .name(ConditionName.of("isInfinite"))
            .expected("infinite")
            .build();
    private static final Condition<Number> IS_NOT_INFINITE = IS_INFINITE.negated(ConditionName.of("isNotInfinite"));
    private static final Condition<Number> IS_NAN = ConditionBuilder.<Number>of(n -> Double.isNaN(n.doubleValue()))
            .name(ConditionName.of("isNaN"))
            .expected("NaN")
            .build();
    private static final Condition<Number> IS_NOT_NAN = IS_NAN.negated(ConditionName.of("isNotNaN"));
    private static final Condition<Number> IS_WHOLE_NUMBER = ConditionBuilder.<Number>of(n -> isWholeNumber(n.doubleValue()))
            .name(ConditionName.of("isWholeNumber"))
            .expected("a whole number")
            .negatedExpected("not a whole number")
            .build();
    private static final Condition<Number> IS_NOT_WHOLE_NUMBER = IS_WHOLE_NUMBER.negated(ConditionName.of("isNotWholeNumber"));

    BaseFloatingPointValue(final @Nullable N subject, final String name, final NumberConditions<N> conditions) {
        super(subject, name, conditions);
    }

    /**
     * Checks if the subject is finite.
     *
     * @return This value (fluent interface).
     */
    public V isFinite() {
        return append(IS_FINITE);
    }

    /**
     * Checks if the subject is not finite: it is either infinite or not a
     * number (NaN).
     *
     * @return This value (fluent interface).
     */
    public V isNotFinite() {
        return append(IS_NOT_FINITE);
    }

    /**
     * Checks if the subject is infinite.
     *
     * @return This value (fluent interface).
     */
    public V isInfinite() {
        return append(IS_INFINITE);
    }

    /**
     * Checks if the subject is not infinite. This condition passes if the
     * subject is not a number (NaN).
     *
     * @return This value (fluent interface).
     */
    public V isNotInfinite() {
        return append(IS_NOT_INFINITE);
    }

    /**
     * Checks if the subject is not a number (NaN).
     *
     * @return This value (fluent interface).
     */
    public V isNaN() {
        return append(IS_NAN);
    }

    /**
     * Checks if the subject is a number, rather than not a number (NaN). This
     * condition passes if the subject is infinite.
     *
     * @return This value (fluent interface).
     */
    public V isNotNaN() {
        return append(IS_NOT_NAN);
    }

    /**
     * Checks if the subject has no fractional part, such as {@code 3.0} or
     * {@code -0.0}. {@code NaN} and infinite numbers are not whole numbers.
     *
     * @return This value (fluent interface).
     */
    public V isWholeNumber() {
        return append(IS_WHOLE_NUMBER);
    }

    /**
     * Checks if the subject has a fractional part, such as {@code 3.5}. This
     * condition also passes if the subject is {@code NaN} or infinite.
     *
     * @return This value (fluent interface).
     */
    public V isNotWholeNumber() {
        return append(IS_NOT_WHOLE_NUMBER);
    }

    private static boolean isWholeNumber(final double number) {
        return Double.isFinite(number) && Math.rint(number) == number;
    }

    /**
     * Appends a check that the subject is equal to the supplied value within a
     * delta.
     *
     * @param value
     *         The value to compare to the subject.
     * @param delta
     *         The delta.
     * @param isWithinDelta
     *         The predicate that checks if a subject is within the delta of the
     *         value.
     *
     * @return This value (fluent interface).
     */
    final V appendIsEqualTo(final N value, final N delta, final Predicate<N> isWithinDelta) {
        return append(isEqualToCondition(value, delta, isWithinDelta));
    }

    /**
     * Appends a check that the subject is not equal to the supplied value
     * within a delta.
     *
     * @param value
     *         The value to compare to the subject.
     * @param delta
     *         The delta.
     * @param isWithinDelta
     *         The predicate that checks if a subject is within the delta of the
     *         value.
     *
     * @return This value (fluent interface).
     */
    final V appendIsNotEqualTo(final N value, final N delta, final Predicate<N> isWithinDelta) {
        return append(
                isEqualToCondition(value, delta, isWithinDelta)
                        .negated(ConditionName.of("isNotEqualTo", value, delta))
        );
    }

    private Condition<N> isEqualToCondition(final N value, final N delta, final Predicate<N> isWithinDelta) {

        // Each type compares using its own arithmetic, since widening a float
        // to a double could change which values are within the delta
        return expression(isWithinDelta)
                .name(ConditionName.of("isEqualTo", value, delta))
                .expected(Statement.ofValue(value).literal(" +/- ").value(delta))
                .hint(Statement.of("Subject is not within ").value(delta).literal(" of ").value(value))
                .explanation(Statement.of("Subject is within ").value(delta).literal(" of ").value(value))
                .build();
    }

    /**
     * The operations for boxed floating point numbers. Widening to a double is
     * exact for both floating point types (float and double). Primitive
     * comparisons are used (rather than {@code compareTo}) to keep IEEE 754
     * behavior: NaN is neither less than nor greater than any value and -0.0 is
     * not less than 0.0.
     *
     * @param zero
     *         The zero value of the number type.
     * @param min
     *         The minimum value of the number type.
     * @param max
     *         The maximum value of the number type.
     * @param <N>
     *         The type of the number.
     */
    record FloatingPointOperations<N extends Number>(
            N zero, N min, N max
    )
            implements NumberOperations<N> {

        @Override
        public boolean eq(final N a, final N b) {
            return a.equals(b);
        }

        @Override
        public boolean lt(final N a, final N b) {
            return a.doubleValue() < b.doubleValue();
        }

        @Override
        public boolean gt(final N a, final N b) {
            return a.doubleValue() > b.doubleValue();
        }

        @Override
        public boolean lte(final N a, final N b) {
            return a.doubleValue() <= b.doubleValue();
        }

        @Override
        public boolean gte(final N a, final N b) {
            return a.doubleValue() >= b.doubleValue();
        }
    }
}
