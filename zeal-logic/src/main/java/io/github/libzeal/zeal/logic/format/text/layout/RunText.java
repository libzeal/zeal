package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.format.text.layout.SingleRun.FixedRun;
import io.github.libzeal.zeal.logic.util.Escaper;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * The text of the runs of a paragraph, escaped and joined, as far as a render
 * can reach. The runs past that are neither escaped nor made, but only counted.
 * A position is an index into the escaped text, which is also the column at
 * which the character there is shown.
 * <p>
 * <strong>Note</strong>: This class is designed to be highly-optimized and
 * should not be exposed in the external API. The internals of this class should
 * be hidden as much as possible so that the optimization details are not leaked
 * into the layout API.
 *
 * @author Justin Albano
 */
final class RunText {

    private static final int MOST_ESCAPED = Integer.MAX_VALUE / 2;
    private static final int JOINED_AT_FIRST = 256;

    private final String text;
    private final SingleRun[] runs;
    private final int[] starts;
    private final int count;
    private final long hiddenAfter;
    private final boolean isComplete;
    private final boolean hasRoles;

    private RunText(final Builder builder) {
        this.text = builder.joined != null ? builder.joined.toString() : builder.text;
        this.runs = builder.runs;
        this.starts = builder.starts;
        this.count = builder.count;
        this.hiddenAfter = builder.hiddenAfter;
        this.isComplete = builder.isComplete;
        this.hasRoles = builder.hasRoles;
    }

    /**
     * Creates a builder of the text of runs.
     *
     * @param reach
     *         The position past which no more runs are needed.
     * @param capacity
     *         The number of runs expected.
     *
     * @return The builder.
     */
    static Builder builder(final long reach, final int capacity) {
        return new Builder(reach, capacity);
    }

    String text() {
        return text;
    }

    int length() {
        return text.length();
    }

    /**
     * Checks if the text holds all of the runs, each of them whole.
     *
     * @return True if the text holds all of the runs; false if some of them are
     * past its end.
     */
    boolean isComplete() {
        return isComplete;
    }

    int runCount() {
        return count;
    }

    SingleRun run(final int run) {
        return runs[run];
    }

    int start(final int run) {
        return starts[run];
    }

    int end(final int run) {
        return run + 1 < count ? starts[run + 1] : text.length();
    }

    /**
     * Finds the run that holds the character at the supplied position.
     *
     * @param position
     *         The position.
     *
     * @return The last run that starts at or before the supplied position,
     * which is the last run if the position is at the end of the text.
     */
    int runAt(final int position) {

        int low = 0;
        int high = count - 1;

        while (low < high) {

            final int middle = (low + high + 1) >>> 1;

            if (starts[middle] <= position) {
                low = middle;
            }
            else {
                high = middle - 1;
            }
        }

        return low;
    }

    /**
     * Counts what is not shown if only the text before the supplied position is
     * shown (see {@link Run}).
     *
     * @param position
     *         The end of the text that is shown.
     *
     * @return The sum of the counts of what is not shown.
     */
    long hiddenFrom(final int position) {

        long hidden = hiddenAfter;

        for (int run = 0; run < count; run++) {

            final SingleRun current = runs[run];

            if (end(run) <= position) {
                if (current instanceof final FixedRun fixed && fixed.isAlwaysCounted()) {
                    hidden += fixed.count();
                }
            }
            else if (starts[run] >= position) {
                hidden += current.count();
            }
            else {
                // Only text is ever shown in part
                final int shownCharacters = Escaper.unescapedLength(text, starts[run], position);
                hidden += Math.max(0, current.count() - shownCharacters);
            }
        }

        return hidden;
    }

    /**
     * Obtains which parts of a line have roles.
     *
     * @param lineStart
     *         Where the line starts in this text.
     * @param lineEnd
     *         Where the line ends in this text (exclusive).
     *
     * @return The parts that have roles, relative to the start of the line.
     */
    List<Span> spans(final int lineStart, final int lineEnd) {

        if (!hasRoles || lineStart >= lineEnd) {
            return List.of();
        }

        final List<Span> spans = new ArrayList<>();

        for (int run = runAt(lineStart); run < count && starts[run] < lineEnd; run++) {

            final int start = Math.max(starts[run], lineStart);
            final int end = Math.min(end(run), lineEnd);

            if (start < end && !runs[run].roles().isEmpty()) {
                spans.add(new Span(start - lineStart, end - lineStart, runs[run].roles()));
            }
        }

        return spans;
    }

    /**
     * A builder of the text of runs, which escapes each run as it is added,
     * until the text reaches past the position that a render can reach.
     */
    static final class Builder {

        private final long reach;
        private String text = "";
        private @Nullable StringBuilder joined = null;
        private SingleRun[] runs;
        private int[] starts;
        private int count = 0;
        private long hiddenAfter = 0;
        private boolean isComplete = true;
        private boolean hasRoles = false;

        private Builder(final long reach, final int capacity) {
            this.reach = Math.min(MOST_ESCAPED, reach);
            this.runs = new SingleRun[Math.max(1, capacity)];
            this.starts = new int[Math.max(1, capacity)];
        }

        /**
         * Checks if the text reaches past the position that a render can reach,
         * in which case no more runs are needed.
         *
         * @return True if no more runs are needed; false otherwise.
         */
        boolean isFull() {
            return length() > reach;
        }

        /**
         * Adds a run after the runs added so far. Only as much of its text is
         * escaped as is needed to reach past the position that a render can
         * reach.
         *
         * @param run
         *         The run.
         */
        void add(final SingleRun run) {

            if (count == runs.length) {
                runs = Arrays.copyOf(runs, 2 * count);
                starts = Arrays.copyOf(starts, 2 * count);
            }

            final int start = length();

            runs[count] = run;
            starts[count] = start;
            count++;
            hasRoles |= !run.roles().isEmpty();

            if (run instanceof final FixedRun fixed) {
                append(fixed.text());
                return;
            }

            // Each character escapes to at most six, so short text is escaped
            // whole without first finding how much of it is needed
            final String original = run.text();
            final int room = (int) (reach - start + 1);
            final int end = original.length() <= room / 6 ? original.length() : Escaper.escapedEnd(original, room);

            if (end < original.length()) {
                append(Escaper.escape(original.substring(0, end)));
                isComplete = false;
            }
            else {
                appendEscaped(original);
            }
        }

        /**
         * Counts runs that are past the position that a render can reach,
         * without adding them.
         *
         * @param count
         *         The sum of the counts of the runs.
         */
        void skip(final long count) {
            hiddenAfter += count;
            isComplete = false;
        }

        /**
         * Builds the text of the runs added so far.
         *
         * @return The text.
         */
        RunText build() {
            return new RunText(this);
        }

        private int length() {
            return joined != null ? joined.length() : text.length();
        }

        private void append(final String piece) {

            // The text of a single run is kept as it is, rather than copied
            if (joined == null && text.isEmpty()) {
                text = piece;
            }
            else {
                joined().append(piece);
            }
        }

        private void appendEscaped(final String original) {

            // The text of a single run is kept as it is, rather than copied,
            // while the text of later runs is escaped straight into the rest
            if (joined == null && text.isEmpty()) {
                text = Escaper.escape(original);
            }
            else {
                Escaper.escape(joined(), original);
            }
        }

        private StringBuilder joined() {

            // The joined text never needs to hold much more than the reach
            if (joined == null) {
                final int capacity = (int) Math.min(reach + 1, JOINED_AT_FIRST);
                joined = new StringBuilder(Math.max(text.length() + 16, capacity)).append(text);
            }

            return joined;
        }
    }
}
