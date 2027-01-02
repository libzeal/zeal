package io.github.libzeal.zeal.values.primitive;

import org.jspecify.annotations.Nullable;

import java.util.function.BiPredicate;

/**
 * A value used to evaluate {@code float[]} values.
 *
 * @author Justin Albano
 */
public final class FloatArrayValue extends BaseFloatingPointArrayValue<float[], Float, FloatArrayValue> {

    private static final PrimitiveArrayOperations<Float, float[]> OPERATIONS =
            new PrimitiveArrayOperations<>(array -> array.length, (array, index) -> array[index]);

    // These conditions have no arguments, so every value shares them
    private static final OrderConditions<float[]> ORDER_CONDITIONS = OrderConditions.of(OPERATIONS, order());

    /**
     * Creates a new {@code float[]} value.
     *
     * @param subject
     *         The desired subject.
     */
    public FloatArrayValue(final float @Nullable [] subject) {
        super(subject, "Float array value", OPERATIONS, ORDER_CONDITIONS);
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
    public FloatArrayValue minimumIs(final float expected) {
        return minimumIs(expected, element -> Float.compare(element, expected) == 0);
    }

    /**
     * Checks that the minimum value in the array is not the supplied value.
     * This condition passes if the array is empty, since it has no minimum
     * value.
     * <p>
     * {@code NaN} is a valid undesired value and {@code -0.0} is distinct from
     * {@code 0.0} and will not match with one another.
     *
     * @param undesired
     *         The undesired minimum value.
     *
     * @return This value (fluent interface).
     */
    public FloatArrayValue minimumIsNot(final float undesired) {
        return minimumIsNot(undesired, element -> Float.compare(element, undesired) == 0);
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
    public FloatArrayValue maximumIs(final float expected) {
        return maximumIs(expected, element -> Float.compare(element, expected) == 0);
    }

    /**
     * Checks that the maximum value in the array is not the supplied value.
     * This condition passes if the array is empty, since it has no maximum
     * value.
     * <p>
     * {@code NaN} is a valid undesired value and {@code -0.0} is distinct from
     * {@code 0.0} and will not match with one another.
     *
     * @param undesired
     *         The undesired maximum value.
     *
     * @return This value (fluent interface).
     */
    public FloatArrayValue maximumIsNot(final float undesired) {
        return maximumIsNot(undesired, element -> Float.compare(element, undesired) == 0);
    }

    public FloatArrayValue isEqualTo(final float @Nullable [] other, final float tolerance) {
        return isEqualTo(other, tolerance, isWithin(tolerance));
    }

    public FloatArrayValue isNotEqualTo(final float @Nullable [] other, final float tolerance) {
        return isNotEqualTo(other, tolerance, isWithin(tolerance));
    }

    private static BiPredicate<Float, Float> isWithin(final float tolerance) {
        return (element, expected) -> Math.abs(element - expected) <= tolerance;
    }
}
