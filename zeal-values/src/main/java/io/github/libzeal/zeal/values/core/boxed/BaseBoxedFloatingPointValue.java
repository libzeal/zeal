package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Names;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;

import org.jspecify.annotations.Nullable;

abstract sealed class BaseBoxedFloatingPointValue<N extends Number, V extends BaseBoxedFloatingPointValue<N, V>>
        extends BoxedNumberValue<N, V>
        permits BoxedFloatValue, BoxedDoubleValue {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Number> IS_FINITE = ConditionBuilder.<Number>of(n -> Double.isFinite(n.doubleValue()))
            .name(Names.of("isFinite"))
            .expected("finite")
            .build();
    private static final Condition<Number> IS_INFINITE = ConditionBuilder.<Number>of(n -> Double.isInfinite(n.doubleValue()))
            .name(Names.of("isInfinite"))
            .expected("infinite")
            .build();
    private static final Condition<Number> IS_NAN = ConditionBuilder.<Number>of(n -> Double.isNaN(n.doubleValue()))
            .name(Names.of("isNaN"))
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
