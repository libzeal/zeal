package io.github.libzeal.zeal.values.core.boxed;

import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate {@link Double}s.
 *
 * @author Justin Albano
 */
public final class BoxedDoubleValue extends BaseBoxedFloatingPointValue<Double, BoxedDoubleValue> {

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
    public BoxedDoubleValue(final @Nullable Double subject) {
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
    public BoxedDoubleValue isEqualTo(final Double value, final Double delta) {
        return appendIsEqualTo(value, delta, subject -> Math.abs(subject - value) <= delta);
    }
}
