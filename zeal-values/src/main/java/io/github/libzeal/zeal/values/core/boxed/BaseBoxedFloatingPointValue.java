package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

abstract sealed class BaseBoxedFloatingPointValue<N extends Number, V extends BaseBoxedFloatingPointValue<N, V>>
        extends BoxedNumberValue<N, V>
        permits BoxedFloatValue, BoxedDoubleValue {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Number> IS_FINITE = ConditionBuilder.<Number>of(n -> Double.isFinite(n.doubleValue()))
            .name(ConditionName.of("isFinite"))
            .expected("finite")
            .build();
    private static final Condition<Number> IS_INFINITE = ConditionBuilder.<Number>of(n -> Double.isInfinite(n.doubleValue()))
            .name(ConditionName.of("isInfinite"))
            .expected("infinite")
            .build();
    private static final Condition<Number> IS_NAN = ConditionBuilder.<Number>of(n -> Double.isNaN(n.doubleValue()))
            .name(ConditionName.of("isNaN"))
            .expected("NaN")
            .build();

    BaseBoxedFloatingPointValue(final @Nullable N subject, final String name, final FloatingPointOperations<N> operations) {
        super(subject, name, operations);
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
     * Checks if the subject is infinite.
     *
     * @return This value (fluent interface).
     */
    public V isInfinite() {
        return append(IS_INFINITE);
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

        // Each type compares using its own arithmetic, since widening a float
        // to a double could change which values are within the delta
        return append(
                expression(isWithinDelta)
                        .name(ConditionName.of("isEqualTo", value, delta))
                        .expected(Statement.ofValue(value).literal(" +/- ").value(delta))
                        .hint(Statement.of("Subject is not within ").value(delta).literal(" of ").value(value))
                        .explanation(Statement.of("Subject is within ").value(delta).literal(" of ").value(value))
                        .build()
        );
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
            implements BoxedNumberOperations<N> {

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
