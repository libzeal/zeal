package io.github.libzeal.zeal.values.primitive;

import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate {@code double[]} values.
 *
 * @author Justin Albano
 */
public final class DoubleArrayValue extends BaseFloatingPointArrayValue<double[], Double, DoubleArrayValue> {

    private static final PrimitiveArrayOperations<Double, double[]> OPERATIONS =
            new PrimitiveArrayOperations<>(array -> array.length, (array, index) -> array[index]);

    // These conditions have no arguments, so every value shares them
    private static final OrderConditions<double[]> ORDER_CONDITIONS = OrderConditions.of(OPERATIONS, order());

    /**
     * Creates a new {@code double[]} value.
     *
     * @param subject
     *         The desired subject.
     */
    public DoubleArrayValue(final double @Nullable [] subject) {
        super(subject, "Double array value", OPERATIONS, ORDER_CONDITIONS);
    }

    /**
     * Checks that the minimum value is the supplied value. {@code NaN} is a
     * valid expected value and {@code -0.0} is distinct from {@code 0.0} and
     * will not match with one another.
     *
     * @param expected
     *         The expected minimum value.
     *
     * @return This value (fluent interface).
     */
    public DoubleArrayValue minimumIs(final double expected) {
        return minimumIs(expected, element -> Double.compare(element, expected) == 0);
    }

    public DoubleArrayValue minimumIsNot(final double undesired) {
        return minimumIsNot(undesired, element -> Double.compare(element, undesired) == 0);
    }

    /**
     * Checks that the maximum value is the supplied value. {@code NaN} is a
     * valid expected value and {@code -0.0} is distinct from {@code 0.0} and
     * will not match with one another.
     *
     * @param expected
     *         The expected maximum value.
     *
     * @return This value (fluent interface).
     */
    public DoubleArrayValue maximumIs(final double expected) {
        return maximumIs(expected, element -> Double.compare(element, expected) == 0);
    }

    public DoubleArrayValue maximumIsNot(final double undesired) {
        return maximumIsNot(undesired, element -> Double.compare(element, undesired) == 0);
    }
}
