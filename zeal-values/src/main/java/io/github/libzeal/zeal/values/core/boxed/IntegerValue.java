package io.github.libzeal.zeal.values.core.boxed;

import org.jspecify.annotations.Nullable;

/**
 * A value used to evaluate {@link Integer}s.
 *
 * @author Justin Albano
 */
public final class IntegerValue
        extends BaseBoxedWholeNumberValue<Integer, IntegerValue> {

    // These conditions have no arguments, so every value shares them
    private static final NumberConditions<Integer> CONDITIONS = new NumberConditions<>(new WholeNumberOperations<>(
            0,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE
    ));

    /**
     * Creates a new Integer value.
     *
     * @param subject
     *         The desired subject.
     */
    public IntegerValue(final @Nullable Integer subject) {
        super(subject, "Integer value", CONDITIONS);
    }
}
