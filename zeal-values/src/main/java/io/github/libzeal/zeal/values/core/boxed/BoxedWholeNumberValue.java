package io.github.libzeal.zeal.values.core.boxed;

import io.github.libzeal.zeal.logic.describe.Names;

import org.jspecify.annotations.Nullable;

/**
 * A value representing a boxed whole {@link Number}.
 *
 * @param <N>
 *         The {@link Number} type.
 * @param <V>
 *         The value type (the implementation type of this interface).
 *
 * @author Justin Albano
 */
public abstract sealed class BoxedWholeNumberValue<N extends Number, V extends BoxedWholeNumberValue<N, V>>
        extends BoxedNumberValue<N, V>
        permits BoxedByteValue, BoxedShortValue, BoxedIntegerValue, BoxedLongValue {

    BoxedWholeNumberValue(final @Nullable N subject, final String name, final WholeNumberOperations<N> operations) {
        super(subject, name, operations);
    }

    /**
     * Checks if the subject is even.
     *
     * @return This value (fluent interface).
     */
    public V isEven() {
        return append(
                expression(n -> n.longValue() % 2 == 0)
                        .name(Names.of("isEven"))
                        .expected("% 2 := 0")
                        .build()
        );
    }

    /**
     * Checks if the subject is odd.
     *
     * @return This value (fluent interface).
     */
    public V isOdd() {
        return append(
                expression(n -> n.longValue() % 2 != 0)
                        .name(Names.of("isOdd"))
                        .expected("% 2 != 0")
                        .build()
        );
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
