package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.describe.Description.ConditionName;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.OptionalLong;

/**
 * Value containing common whole number ({@code byte}, {@code short},
 * {@code int}, and {@code long}) array conditions. All values are widened to
 * {@code long}s and all sums are computed as {@code long}s to avoid overflows
 * when possible.
 *
 * @param <A>
 *         The type of the array (such as {@code int[]}).
 * @param <T>
 *         The type of the elements of the array (such as {@code Integer}).
 * @param <V>
 *         The implementation type (the value type) used for fluent interface
 *         return values.
 *
 * @author Justin Albano
 */
abstract class BaseWholeNumberArrayValue<A, T extends Number, V extends BaseWholeNumberArrayValue<A, T, V>>
        extends BaseNumericArrayValue<A, T, V> {

    private static final Comparator<Number> ORDER = Comparator.comparingLong(Number::longValue);

    BaseWholeNumberArrayValue(final @Nullable A subject, final String name, final PrimitiveArrayOperations<T, A> operations, final OrderConditions<A> orderConditions) {
        super(subject, name, operations, ORDER, orderConditions);
    }

    static Comparator<Number> order() {
        return ORDER;
    }

    /**
     * Checks that the sum is equal to the supplied value.
     *
     * @param expected
     *         The expected sum.
     *
     * @return This value (fluent interface).
     */
    public V sumIs(final long expected) {
        return append(sumIsCondition(expected));
    }

    /**
     * Checks that the sum is not equal to the supplied value. This condition
     * passes if the sum is outside the range of a {@code long}.
     *
     * @param undesired
     *         The undesired sum.
     *
     * @return This value (fluent interface).
     */
    public V sumIsNot(final long undesired) {
        return append(
                sumIsCondition(undesired)
                        .negated(
                                ConditionName.of("sumIsNot", undesired)
                        )
        );
    }

    /**
     * Checks that the minimum value in the array is equal to the supplied
     * value.
     *
     * @param expected
     *         The expected minimum.
     *
     * @return This value (fluent interface).
     */
    public V minimumIs(final long expected) {
        return minimumIs(expected, element -> element.longValue() == expected);
    }

    /**
     * Checks that the minimum value in the array is not equal to the supplied
     * value. This condition passes if the array is empty, since it has no
     * minimum element.
     *
     * @param undesired
     *         The undesired minimum.
     *
     * @return This value (fluent interface).
     */
    public V minimumIsNot(final long undesired) {
        return minimumIsNot(undesired, element -> element.longValue() == undesired);
    }

    /**
     * Checks that the maximum value in the array is equal to the supplied
     * value.
     *
     * @param expected
     *         The expected maximum.
     *
     * @return This value (fluent interface).
     */
    public V maximumIs(final long expected) {
        return maximumIs(expected, element -> element.longValue() == expected);
    }

    /**
     * Checks that the maximum value in the array is not equal to the supplied
     * value. This condition passes if the array is empty, since it has no
     * maximum element.
     *
     * @param undesired
     *         The undesired maximum.
     *
     * @return This value (fluent interface).
     */
    public V maximumIsNot(final long undesired) {
        return maximumIsNot(undesired, element -> element.longValue() == undesired);
    }

    private Condition<A> sumIsCondition(final long expected) {
        return observing(this::sum)
                .passesIf(sum -> sum.isPresent() && sum.getAsLong() == expected)
                .name(ConditionName.of("sumIs", expected))
                .expected(Statement.of("sum = ").value(expected))
                .actual(context -> context.observed().isPresent() ?
                        Statement.of("sum = ").value(context.observed().getAsLong()) :
                        Statement.of("sum overflows a long")
                )
                .hint(context -> context.observed().isPresent() ?
                        Statement.of("The sum of the elements is not ").value(expected) :
                        Statement.of("The sum of the elements is outside the range of a long")
                )
                .explanation(Statement.of("The sum of the elements is ").value(expected))
                .build();
    }

    /**
     * Computes the sum. An empty return denotes an overflowed sum. A sum can
     * only overflow for {@code long[]} arrays, since {@code int[]} will never
     * overflow a {@code long}.
     *
     * @param array
     *         The array to sum.
     *
     * @return An {@link OptionalLong} populated with the sum; an empty
     * {@link OptionalLong} if the sum overflowed.
     */
    private OptionalLong sum(final A array) {

        long sum = 0;

        try {
            for (int i = 0; i < operations().size(array); i++) {
                sum = Math.addExact(sum, operations().elementAt(array, i).longValue());
            }
        }
        catch (final ArithmeticException e) {
            return OptionalLong.empty();
        }

        return OptionalLong.of(sum);
    }
}
