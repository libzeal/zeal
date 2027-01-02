package io.github.libzeal.zeal.values.primitive;

import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;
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

    /**
     * Checks if the array has the same size as the supplied array and each
     * element is within the supplied tolerance of the element at the same
     * index.
     * <p>
     * For example, {@code [1.0, 2.0]} is equal to {@code [1.25, 1.5]} with a
     * tolerance of {@code 0.5}, but not with a tolerance of {@code 0.25}, since
     * {@code 2.0} and {@code 1.5} differ by {@code 0.5}.
     * <p>
     * {@code NaN} elements are not within any tolerance, and infinite elements
     * are not within any finite tolerance, even if both arrays have the same
     * element.
     *
     * @param other
     *         The expected array. The condition fails if this array is
     *         {@code null}.
     * @param tolerance
     *         The largest difference allowed between two elements (inclusive).
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied tolerance is negative or {@code NaN}.
     * @throws SecretEvaluationException
     *         The supplied tolerance is negative or {@code NaN} and this value
     *         is secret. The message does not include the tolerance.
     */
    public FloatArrayValue isEqualTo(final float @Nullable [] other, final float tolerance) {
        return isEqualTo(other, tolerance, isWithin(tolerance));
    }

    /**
     * Checks if the array has a different size than the supplied array or at
     * least one element is not within the supplied tolerance of the element at
     * the same index.
     * <p>
     * For example, {@code [1.0, 2.0]} is not equal to {@code [1.25, 1.5]} with
     * a tolerance of {@code 0.25}, since {@code 2.0} and {@code 1.5} differ by
     * {@code 0.5}, but the arrays are equal with a tolerance of {@code 0.5}.
     * <p>
     * {@code NaN} elements are not within any tolerance, and infinite elements
     * are not within any finite tolerance, even if both arrays have the same
     * element. Therefore, with a finite tolerance, this condition passes if
     * either array has one of these elements.
     *
     * @param other
     *         The undesired array. The condition fails if this array is
     *         {@code null}.
     * @param tolerance
     *         The largest difference allowed between two elements (inclusive).
     *
     * @return This value (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied tolerance is negative or {@code NaN}.
     * @throws SecretEvaluationException
     *         The supplied tolerance is negative or {@code NaN} and this value
     *         is secret. The message does not include the tolerance.
     */
    public FloatArrayValue isNotEqualTo(final float @Nullable [] other, final float tolerance) {
        return isNotEqualTo(other, tolerance, isWithin(tolerance));
    }

    private static BiPredicate<Float, Float> isWithin(final float tolerance) {
        return (element, expected) -> Math.abs(element - expected) <= tolerance;
    }
}
