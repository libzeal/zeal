package io.github.libzeal.zeal.values.core;

import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

/**
 * A value used to evaluate {@link Double}s.
 *
 * @author Justin Albano
 */
public final class DoubleValue extends BaseFloatingPointValue<Double, DoubleValue> {

    // These conditions have no arguments, so every value shares them
    private static final NumberConditions<Double> CONDITIONS = new NumberConditions<>(new FloatingPointOperations<>(
            0.0,
            -Double.MAX_VALUE,
            Double.MAX_VALUE
    ));

    /**
     * Creates a new Double value.
     *
     * @param subject
     *         The desired subject.
     */
    public DoubleValue(final @Nullable Double subject) {
        super(subject, "Double value", CONDITIONS);
    }

    /**
     * Checks if the subject is equal within the supplied delta.
     * <p>
     * Note: The formula used to evaluate the predicate is:
     * <pre>{@code abs(subject - value) <= delta}</pre>
     *
     * @param value
     *         The value to compare to the subject.
     * @param delta
     *         The delta used to compare the expected value to the subject.
     *
     * @return This value (fluent interface).
     */
    public DoubleValue isEqualTo(final Double value, final Double delta) {
        return appendIsEqualTo(value, delta, isWithin(value, delta));
    }

    /**
     * Checks if the subject is not equal within the supplied delta. This
     * condition passes if the subject is {@code NaN}.
     * <p>
     * Note: The formula used to evaluate the predicate is:
     * <pre>{@code !(abs(subject - value) <= delta)}</pre>
     *
     * @param value
     *         The value to compare to the subject.
     * @param delta
     *         The delta used to compare the undesired value to the subject.
     *
     * @return This value (fluent interface).
     */
    public DoubleValue isNotEqualTo(final Double value, final Double delta) {
        return appendIsNotEqualTo(value, delta, isWithin(value, delta));
    }

    private static Predicate<Double> isWithin(final Double value, final Double delta) {
        return subject -> Math.abs(subject - value) <= delta;
    }
}
