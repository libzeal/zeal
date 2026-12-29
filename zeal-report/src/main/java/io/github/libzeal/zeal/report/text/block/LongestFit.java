package io.github.libzeal.zeal.report.text.block;

import org.jspecify.annotations.Nullable;

import java.util.function.IntFunction;

import static java.util.Objects.requireNonNull;

// TODO Review generated documentation
/**
 * A block that shows the longest version of a paragraph that fits in a number
 * of lines (see {@link Blocks#longestFit(int, IntFunction, Block)}).
 *
 * @author Justin Albano
 */
final class LongestFit implements Block {

    private final int maximumLines;
    private final IntFunction<Paragraph> ofLength;
    private final Block otherwise;

    // TODO Review generated documentation
    /**
     * Creates a block that shows the longest version that fits.
     *
     * @param maximumLines
     *         The maximum number of lines.
     * @param ofLength
     *         Creates the paragraph for a length.
     * @param otherwise
     *         The block shown if not even the shortest version fits.
     *
     * @throws NullPointerException
     *         The supplied function or block is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied maximum number of lines is less than 1.
     */
    LongestFit(final int maximumLines, final IntFunction<Paragraph> ofLength, final Block otherwise) {

        if (maximumLines < 1) {
            throw new IllegalArgumentException(
                    "At least one line is required, but the maximum was " + maximumLines);
        }

        this.maximumLines = maximumLines;
        this.ofLength = requireNonNull(ofLength);
        this.otherwise = requireNonNull(otherwise);
    }

    @Override
    public Lines render(final Space space) {

        final Lines whole = fitted(Integer.MAX_VALUE, space);

        if (whole != null) {
            return whole;
        }

        final Lines shortest = fitted(0, space);

        return shortest == null ? otherwise.render(space) : longest(shortest, space);
    }

    // TODO Review generated documentation
    /**
     * Finds the longest version that fits using a binary search.
     *
     * @param shortest
     *         The lines of the shortest version, which are used if no longer
     *         version fits.
     * @param space
     *         The space of the block.
     *
     * @return The lines of the longest version that fits.
     */
    private Lines longest(final Lines shortest, final Space space) {

        final long longestPossible = (long) Block.width(space.width()) * maximumLines;
        Lines longest = shortest;
        int fits = 0;
        int exceeds = Math.clamp(longestPossible + 1, 1, Integer.MAX_VALUE);

        while (exceeds - fits > 1) {

            final int length = fits + (exceeds - fits) / 2;
            final Lines lines = fitted(length, space);

            if (lines == null) {
                exceeds = length;
            }
            else {
                fits = length;
                longest = lines;
            }
        }

        return longest;
    }

    // TODO Review generated documentation
    /**
     * Renders the version with the supplied length, if it fits.
     *
     * @param length
     *         The length.
     * @param space
     *         The space of the block.
     *
     * @return The lines, or {@code null} if they do not fit.
     */
    private @Nullable Lines fitted(final int length, final Space space) {

        // One more line than the maximum is enough to know that the paragraph
        // does not fit
        final int enoughLines = maximumLines == Integer.MAX_VALUE
                ? maximumLines
                : maximumLines + 1;

        final Lines lines = ofLength.apply(length)
                .maximumLines(enoughLines)
                .render(space);

        return lines.height() > maximumLines ? null : lines;
    }
}
