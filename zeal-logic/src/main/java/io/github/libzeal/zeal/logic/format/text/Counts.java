package io.github.libzeal.zeal.logic.format.text;

/**
 * Adds counts, such as the number of characters or elements left out of a
 * value, without overflowing: a sum that would be greater than
 * {@link Integer#MAX_VALUE} is {@link Integer#MAX_VALUE}, so that a count is
 * never shown as negative.
 *
 * @author Justin Albano
 */
final class Counts {

    private Counts() {
    }

    /**
     * Adds the supplied counts, stopping at {@link Integer#MAX_VALUE}.
     *
     * @param first
     *         The first count, which must not be negative.
     * @param second
     *         The second count, which must not be negative.
     *
     * @return The sum of the counts, or {@link Integer#MAX_VALUE} if the sum is
     * greater.
     */
    static int sum(final int first, final int second) {
        return (int) Math.min(Integer.MAX_VALUE, (long) first + second);
    }

    static void requireNotNegative(final int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Count must not be negative. Was: " + count);
        }
    }
}
