package io.github.libzeal.zeal.logic.format.text;

import java.util.Arrays;
import java.util.function.IntUnaryOperator;

/**
 * Places content onto lines of a maximum width, filling each line before
 * starting the next. The content is described by a {@link Source}, by positions
 * within it, so that the flow creates no objects for the pieces of the
 * content.
 * <p>
 * A line breaks at the last place where it can break that still fits within the
 * width. At a break, the gap there (such as a run of spaces) is dropped, since
 * the end of the line stands in for it. Content that cannot break and is too
 * wide for a line by itself is split by the source.
 * <p>
 * Every position of the content is either on a line, in a gap dropped between
 * two lines, or hidden after the last line:
 * <ul>
 *     <li>The gap after the last allowed line is hidden, like the content that
 *     follows it.</li>
 *     <li>A gap that ends the content is kept, since no line follows it: the
 *     part that fits stays on the line, and the rest starts the next
 *     line.</li>
 * </ul>
 *
 * @author Justin Albano
 */
final class Flow {

    private Flow() {
    }

    /**
     * Places the content of the supplied source onto lines.
     *
     * @param source
     *         The source of the content.
     * @param width
     *         The maximum width of each line. A width less than 1 is treated as
     *         1.
     * @param maximumLines
     *         The maximum number of lines.
     *
     * @return The lines.
     */
    static Result lines(final Source source, final int width, final int maximumLines) {
        return lines(source, line -> width, maximumLines);
    }

    /**
     * Places the content of the supplied source onto lines, each with its own
     * maximum width, such as a last line that leaves room for an ellipsis.
     *
     * @param source
     *         The source of the content.
     * @param widthOfLine
     *         The maximum width of each line, given the index of the line. A
     *         width less than 1 is treated as 1.
     * @param maximumLines
     *         The maximum number of lines.
     *
     * @return The lines.
     */
    static Result lines(final Source source, final IntUnaryOperator widthOfLine, final int maximumLines) {

        final Result result = new Result(Math.clamp(maximumLines, 0, 8));
        int start = 0;

        while (!source.isEnd(start) && result.count < maximumLines) {

            // Every line holds at least one unit of the content, even if that
            // unit is wider than the line
            final int width = Math.max(1, widthOfLine.applyAsInt(result.count));
            final int fitEnd = source.fitEnd(start, width);
            final int limit = Math.max(start + 1, fitEnd);

            // The rest of the content fits on the line
            if (source.isEnd(limit)) {
                result.add(start, limit);
                start = limit;
                break;
            }

            final int lastBreak = source.lastBreak(start, limit);
            int end;

            if (lastBreak > start) {
                end = lastBreak;
            }
            else {

                // Content that cannot break is split, still holding at least
                // one unit
                final int splitEnd = source.split(start, limit);

                end = Math.max(start + 1, splitEnd);
            }

            final int gapEnd = source.gapEnd(end);

            if (source.isEnd(gapEnd)) {

                // A unit that is wider than the line ends past the limit, in
                // which case none of the gap after it fits
                final int furthestEnd = Math.max(end, limit);

                end = Math.clamp(gapEnd, end, furthestEnd);
                result.add(start, end);
                start = end;
            }
            else {
                result.add(start, end);
                start = result.count < maximumLines ? gapEnd : end;
            }
        }

        result.remaining = start;

        return result;
    }

    /**
     * Content to place onto lines, described by positions within it, from 0 to
     * the end of the content. Each source decides what a position is, such as a
     * character of text or a piece of a diff, and what fits within a width.
     */
    interface Source {

        /**
         * Checks if the supplied position is the end of the content.
         *
         * @param position
         *         The position, which is never past the end.
         *
         * @return True if the position is the end of the content; false
         * otherwise.
         */
        boolean isEnd(int position);

        /**
         * Finds the furthest position at which a line that starts at the
         * supplied position can end within the supplied width.
         *
         * @param start
         *         The start of the line.
         * @param width
         *         The maximum width of the line.
         *
         * @return The furthest end of the line, which is the end of the content
         * if the rest of the content fits.
         */
        int fitEnd(int start, int width);

        /**
         * Finds the last position, after the supplied start and no later than
         * the supplied limit, at which a line can break. A line breaks before
         * the gap at the position, if there is one.
         *
         * @param start
         *         The start of the line.
         * @param limit
         *         The furthest end of the line (see
         *         {@link #fitEnd(int, int)}).
         *
         * @return The position of the break, or -1 if the line cannot break
         * between the supplied positions.
         */
        int lastBreak(int start, int limit);

        /**
         * Finds the end of the gap at the supplied position, which is dropped
         * if a line breaks there, such as a run of spaces.
         *
         * @param position
         *         The position of a break or a split.
         *
         * @return The end of the gap, which is the supplied position if there
         * is no gap.
         */
        int gapEnd(int position);

        /**
         * Splits content that cannot break and is too wide for a line by
         * itself.
         *
         * @param start
         *         The start of the line.
         * @param limit
         *         The furthest end of the line (see
         *         {@link #fitEnd(int, int)}).
         *
         * @return The end of the line, which should be after the supplied start
         * and no later than the supplied limit, unless nothing fits.
         */
        int split(int start, int limit);
    }

    /**
     * The lines that content was placed onto, by their start and end positions,
     * along with the position at which the hidden content starts.
     */
    static final class Result {

        private int[] starts;
        private int[] ends;
        private int count = 0;
        private int remaining = 0;

        private Result(final int capacity) {
            this.starts = new int[Math.max(1, capacity)];
            this.ends = new int[Math.max(1, capacity)];
        }

        private void add(final int start, final int end) {

            if (count == starts.length) {
                starts = Arrays.copyOf(starts, 2 * count);
                ends = Arrays.copyOf(ends, 2 * count);
            }

            starts[count] = start;
            ends[count] = end;
            count++;
        }

        int count() {
            return count;
        }

        int start(final int line) {
            return starts[line];
        }

        int end(final int line) {
            return ends[line];
        }

        // The position at which the content that is not on any line starts,
        // which is the end of the content if all of it is shown
        int remaining() {
            return remaining;
        }
    }
}
