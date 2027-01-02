package io.github.libzeal.zeal.values.core;

import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

/**
 * A value used to evaluate {@link Float}s.
 *
 * @author Justin Albano
 */
public final class FloatValue extends BaseFloatingPointValue<Float, FloatValue> {

    // These conditions have no arguments, so every value shares them
    private static final NumberConditions<Float> CONDITIONS = new NumberConditions<>(new FloatingPointOperations<>(
            0.0f,
            -Float.MAX_VALUE,
            Float.MAX_VALUE
    ));

    /**
     * Creates a new Float value.
     *
     * @param subject
     *         The desired subject.
     */
    public FloatValue(final @Nullable Float subject) {
        super(subject, "Float value", CONDITIONS);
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
    public FloatValue isEqualTo(final Float value, final Float delta) {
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
    public FloatValue isNotEqualTo(final Float value, final Float delta) {
        return appendIsNotEqualTo(value, delta, isWithin(value, delta));
    }

    private static Predicate<Float> isWithin(final Float value, final Float delta) {
        return subject -> Math.abs(subject - value) <= delta;
    }
}
