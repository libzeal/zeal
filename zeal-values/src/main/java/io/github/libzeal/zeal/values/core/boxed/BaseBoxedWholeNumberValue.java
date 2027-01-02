package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import org.jspecify.annotations.Nullable;

/**
 * A value representing a boxed whole {@link Number}.
 *
 * @param <N>
 *         The {@link Number} type.
 * @param <V>
 *         The value type (the implementation type of this class).
 *
 * @author Justin Albano
 */
public abstract sealed class BaseBoxedWholeNumberValue<N extends Number, V extends BaseBoxedWholeNumberValue<N, V>>
        extends BaseBoxedNumberValue<N, V>
        permits BoxedByteValue, BoxedShortValue, BoxedIntegerValue, BoxedLongValue {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Number> IS_EVEN = ConditionBuilder.<Number>of(n -> n.longValue() % 2 == 0)
            .name(ConditionName.of("isEven"))
            .expected("even")
            .build();
    private static final Condition<Number> IS_ODD = ConditionBuilder.<Number>of(n -> n.longValue() % 2 != 0)
            .name(ConditionName.of("isOdd"))
            .expected("odd")
            .build();

    BaseBoxedWholeNumberValue(final @Nullable N subject, final String name, final NumberConditions<N> conditions) {
        super(subject, name, conditions);
    }

    /**
     * Checks if the subject is even.
     *
     * @return This value (fluent interface).
     */
    public V isEven() {
        return append(IS_EVEN);
    }

    /**
     * Checks if the subject is odd.
     *
     * @return This value (fluent interface).
     */
    public V isOdd() {
        return append(IS_ODD);
    }

    /**
     * The operations for boxed whole numbers. Widening to a long is exact for
     * all whole number types (byte, short, int, and long).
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
    record WholeNumberOperations<N extends Number>(N zero, N min, N max)
            implements BoxedNumberOperations<N> {

        @Override
        public boolean eq(final N a, final N b) {
            return a.equals(b);
        }

        @Override
        public boolean lt(final N a, final N b) {
            return a.longValue() < b.longValue();
        }

        @Override
        public boolean gt(final N a, final N b) {
            return a.longValue() > b.longValue();
        }

        @Override
        public boolean lte(final N a, final N b) {
            return a.longValue() <= b.longValue();
        }

        @Override
        public boolean gte(final N a, final N b) {
            return a.longValue() >= b.longValue();
        }
    }
}
