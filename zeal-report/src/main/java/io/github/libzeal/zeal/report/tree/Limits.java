package io.github.libzeal.zeal.report.tree;

/**
 * Utility for checking the limits supplied to a configuration.
 *
 * @author Justin Albano
 */
public final class Limits {

    private Limits() {
    }

    /**
     * Requires that the supplied limit is not less than a minimum.
     *
     * @param minimum
     *         The minimum.
     * @param value
     *         The limit.
     * @param name
     *         The name of the limit, which is included in the message of the
     *         exception, such as {@code "maximum depth"}.
     *
     * @return The supplied limit.
     *
     * @throws IllegalArgumentException
     *         The limit is less than the minimum.
     */
    public static int requireAtLeast(final int minimum, final int value, final String name) {

        if (value < minimum) {
            throw new IllegalArgumentException("The " + name + " must be at least " + minimum + ", but was " + value);
        }

        return value;
    }
}
