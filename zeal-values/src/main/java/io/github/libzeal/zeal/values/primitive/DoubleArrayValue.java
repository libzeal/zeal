package io.github.libzeal.zeal.values.primitive;

import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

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
     * Checks that the minimum value in the array is the supplied value.
     * {@code NaN} is a valid expected value and {@code -0.0} is distinct from
     * {@code 0.0} and will not match with one another.
     *
     * @param expected
     *         The expected minimum value.
     *
     * @return This value (fluent interface).
     */
    public DoubleArrayValue minimumIs(final double expected) {
        return minimumIs(expected, element -> Double.compare(element, expected) == 0);
    }

    /**
     * Checks that the minimum value in the array is not the supplied value.
     * This condition passes if the array is empty, since it has no minimum
     * element.
     * <p>
     * {@code NaN} is a valid undesired value and {@code -0.0} is distinct from
     * {@code 0.0} and will not match with one another.
     *
     * @param undesired
     *         The undesired minimum value.
     *
     * @return This value (fluent interface).
     */
    public DoubleArrayValue minimumIsNot(final double undesired) {
        return minimumIsNot(undesired, element -> Double.compare(element, undesired) == 0);
    }

    /**
     * Checks that the maximum value in the array is the supplied value.
     * {@code NaN} is a valid expected value and {@code -0.0} is distinct from
     * {@code 0.0} and will not match with one another.
     *
     * @param expected
     *         The expected maximum value.
     *
     * @return This value (fluent interface).
     */
    public DoubleArrayValue maximumIs(final double expected) {
        return maximumIs(expected, element -> Double.compare(element, expected) == 0);
    }
    
    /**
     * Checks that the maximum value in the array is not the supplied value.
     * This condition passes if the array is empty, since it has no maximum
     * element.
     * <p>
     * {@code NaN} is a valid undesired value and {@code -0.0} is distinct from
     * {@code 0.0} and will not match with one another.
     *
     * @param undesired
     *         The undesired maximum value.
     *
     * @return This value (fluent interface).
     */
    public DoubleArrayValue maximumIsNot(final double undesired) {
        return maximumIsNot(undesired, element -> Double.compare(element, undesired) == 0);
    }

    public DoubleArrayValue isEqualTo(final double @Nullable [] other, final double tolerance) {
        return isEqualTo(other, tolerance, isWithin(tolerance));
    }

    public DoubleArrayValue isNotEqualTo(final double @Nullable [] other, final double tolerance) {
        return isNotEqualTo(other, tolerance, isWithin(tolerance));
    }

    private static BiPredicate<Double, Double> isWithin(final double tolerance) {
        return (element, expected) -> Math.abs(element - expected) <= tolerance;
    }
}
