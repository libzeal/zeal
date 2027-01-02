package io.github.libzeal.zeal.values.core;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.Statement;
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
public abstract sealed class BaseWholeNumberValue<N extends Number, V extends BaseWholeNumberValue<N, V>>
        extends BaseNumberValue<N, V>
        permits ByteValue, ShortValue, IntegerValue, LongValue {

    // These conditions have no arguments, so every value shares them
    private static final Condition<Number> IS_EVEN = ConditionBuilder.<Number>of(n -> n.longValue() % 2 == 0)
            .name(ConditionName.of("isEven"))
            .expected("even")
            .build();
    private static final Condition<Number> IS_ODD = ConditionBuilder.<Number>of(n -> n.longValue() % 2 != 0)
            .name(ConditionName.of("isOdd"))
            .expected("odd")
            .build();
    private static final Condition<Number> IS_POWER_OF_TWO = ConditionBuilder.<Number>of(n -> isPowerOfTwo(n.longValue()))
            .name(ConditionName.of("isPowerOfTwo"))
            .expected("a power of two")
            .negatedExpected("not a power of two")
            .build();
    private static final Condition<Number> IS_NOT_POWER_OF_TWO = IS_POWER_OF_TWO.negated(ConditionName.of("isNotPowerOfTwo"));

    BaseWholeNumberValue(final @Nullable N subject, final String name, final NumberConditions<N> conditions) {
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
     * Checks if the subject is a power of two, such as 1, 2, 4, or 1,024. Zero
     * and negative numbers are not powers of two.
     *
     * @return This value (fluent interface).
     */
    public V isPowerOfTwo() {
        return append(IS_POWER_OF_TWO);
    }

    /**
     * Checks if the subject is not a power of two. This condition passes if the
     * subject is zero or negative.
     *
     * @return This value (fluent interface).
     */
    public V isNotPowerOfTwo() {
        return append(IS_NOT_POWER_OF_TWO);
    }

    private static boolean isPowerOfTwo(final long number) {
        return number > 0 && Long.bitCount(number) == 1;
    }

    /**
     * Checks if the subject is a multiple of the supplied number, which means
     * that the subject can be divided by that number without a remainder. For
     * example, 9 is a multiple of 3.
     * <p>
     * If the subject is zero, the condition passes, since zero divided by any
     * other number has no remainder. For example, 0 is a multiple of 3, because
     * 0 divided by 3 is 0 with a remainder of 0.
     * <p>
     * The supplied number cannot be zero, since dividing by zero has no result.
     * If zero is supplied, this method throws an exception, regardless of the
     * subject.
     *
     * @param divisor
     *         The number to divide the subject by. This number can be
     *         negative.
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied divisor is zero.
     */
    public V isMultipleOf(final long divisor) {
        return append(multipleOfCondition(divisor));
    }

    /**
     * Checks if the subject is not a multiple of the supplied number, which
     * means that the subject cannot be divided by that number without a
     * remainder. For example, 10 is not a multiple of 3.
     * <p>
     * If the subject is zero, the condition fails, since zero divided by any
     * other number has no remainder, which makes zero a multiple of that
     * number.
     * <p>
     * The supplied number cannot be zero, since dividing by zero has no result.
     * If zero is supplied, this method throws an exception, regardless of the
     * subject.
     *
     * @param divisor
     *         The number to divide the subject by. This number can be
     *         negative.
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied divisor is zero.
     */
    public V isNotMultipleOf(final long divisor) {
        return append(multipleOfCondition(divisor).negated(ConditionName.of("isNotMultipleOf", divisor)));
    }

    private Condition<N> multipleOfCondition(final long divisor) {

        if (divisor == 0) {
            throw new IllegalArgumentException("The divisor must not be zero");
        }

        final Statement multiple = Statement.of("a multiple of ").value(divisor);

        return expression(n -> n.longValue() % divisor == 0)
                .name(ConditionName.of("isMultipleOf", divisor))
                .expected(multiple)
                .negatedExpected(Statement.of("not ").append(multiple))
                .hint(context -> Statement.ofValue(context.observed())
                        .literal(" divided by ")
                        .value(divisor)
                        .literal(" has a remainder of ")
                        .value(context.observed().longValue() % divisor))
                .explanation(context -> Statement.ofValue(context.observed()).literal(" is ").append(multiple))
                .build();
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
            implements NumberOperations<N> {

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
