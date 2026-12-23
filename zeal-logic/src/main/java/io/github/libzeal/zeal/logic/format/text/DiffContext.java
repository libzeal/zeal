package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff.Omitted;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Same;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Segment;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.format.text.layout.Run;
import io.github.libzeal.zeal.logic.util.Cuts;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Chooses how much of the unchanged text of a {@link Diff} is shown around its
 * changes. Unchanged text is cut to the context next to each change, and the
 * rest is left out and shown as an ellipsis, unless fewer than
 * {@value #MIN_OMITTED} characters would be left out, since an ellipsis would
 * then save almost nothing.
 * <p>
 * For example, with a context of {@value #DEFAULT_CONTEXT} characters, an
 * unchanged start of 26 characters would leave out only 6, so it is kept:
 * <pre>
 * "The quick brown fox jumps far"
 * "The quick brown fox jumps low"
 * </pre>
 * An unchanged start of 44 characters leaves out 24, so only its last
 * {@value #DEFAULT_CONTEXT} characters are kept:
 * <pre>
 * "...s over the lazy dog far"
 * "...s over the lazy dog low"
 * </pre>
 *
 * @author Justin Albano
 */
final class DiffContext {

    /**
     * The number of unchanged characters shown on each side of a change, unless
     * a formatter chooses another context.
     */
    static final int DEFAULT_CONTEXT = 20;
    private static final int MIN_OMITTED = 10;

    private DiffContext() {
    }

    /**
     * Obtains the text of the supplied description as it is shown by itself,
     * rather than next to the other description of its pair, with the unchanged
     * text of a diff cut to the {@value #DEFAULT_CONTEXT} characters next to
     * each change. A diff inside a negated description (such as
     * {@code not[...]}) is cut in the same way.
     *
     * @param description
     *         The description.
     *
     * @return The text of the description.
     */
    static String text(final Description description) {
        return diffOf(description) instanceof final Diff diff ?
                text(description, changedStretches(diff)) :
                description.text();
    }

    /**
     * Obtains the texts of the supplied expected and actual descriptions, as
     * {@link #text(Description)} does for each, but cutting a pair of diffs by
     * the changes of both diffs. A diff by itself cannot tell that its start or
     * end is next to a change that only the other diff holds, such as text
     * added to the end of the actual string. A diff inside a negated
     * description (such as {@code not[...]}) still counts as part of the pair.
     *
     * @param expected
     *         The expected description.
     * @param actual
     *         The actual description.
     *
     * @return The texts of the expected and actual descriptions.
     */
    static Texts texts(final Description expected, final Description actual) {

        if (diffOf(expected) instanceof final Diff expectedDiff
                && diffOf(actual) instanceof final Diff actualDiff
                && Diff.isPair(expectedDiff, actualDiff)) {

            final boolean[] changed = changedStretches(expectedDiff, actualDiff);

            return new Texts(text(expected, changed), text(actual, changed));
        }

        return new Texts(text(expected), text(actual));
    }

    /**
     * Obtains the runs of the supplied pair of diffs, cut as
     * {@link #texts(Description, Description)} cuts them, but with the supplied
     * context, with each stretch that holds a change enclosed in the supplied
     * markers, and with each string enclosed in the supplied quote.
     * <p>
     * Unchanged text is exact (see {@link Run#exact(String)}), changes are kept
     * whole (see {@link Run#whole(String)}), and unchanged text that is left
     * out is an ellipsis (see {@link Run#elided(int)}). Runs are made only up
     * to the supplied reach, since text past it is never shown, so the text
     * past it is counted by a single ellipsis that is never shown.
     *
     * @param expected
     *         The expected diff.
     * @param actual
     *         The actual diff, which must be paired with the expected diff.
     * @param context
     *         The number of unchanged characters shown on each side of a
     *         change.
     * @param removed
     *         The markers of a change in the expected diff.
     * @param added
     *         The markers of a change in the actual diff.
     * @param quote
     *         The quote before and after each string.
     * @param reach
     *         The number of characters of each string, including its markers,
     *         past which no text is shown.
     *
     * @return The runs of the expected and actual diffs.
     */
    static MarkedRuns marked(
            final Diff expected,
            final Diff actual,
            final int context,
            final Markers removed,
            final Markers added,
            final String quote,
            final int reach
    ) {

        final boolean[] changed = changedStretches(expected, actual);
        final RunsOutput expectedRuns = new RunsOutput(removed, quote, reach);
        final RunsOutput actualRuns = new RunsOutput(added, quote, reach);

        write(expected, changed, context, expectedRuns);
        write(actual, changed, context, actualRuns);

        return new MarkedRuns(expectedRuns.runs(), actualRuns.runs());
    }

    private static @Nullable Diff diffOf(final Description description) {
        return switch (description) {
            case final Diff diff -> diff;
            case final Description.Negated negated -> diffOf(negated.negated());
            default -> null;
        };
    }

    private static String text(final Description description, final boolean[] changed) {
        return switch (description) {
            case final Diff diff -> {

                final PlainText text = new PlainText();

                write(diff, changed, DEFAULT_CONTEXT, text);

                yield text.toString();
            }
            case final Description.Negated negated ->
                    DescribedValue.NOT_OPEN + text(negated.negated(), changed) + DescribedValue.NOT_CLOSE;
            default -> description.text();
        };
    }

    /**
     * The texts of a pair of descriptions, as they are shown by themselves.
     *
     * @param expected
     *         The text of the expected description.
     * @param actual
     *         The text of the actual description.
     */
    record Texts(String expected, String actual) {
    }

    /**
     * The runs of a pair of diffs, with their changes marked.
     *
     * @param expected
     *         The runs of the expected diff.
     * @param actual
     *         The runs of the actual diff.
     */
    record MarkedRuns(List<Run> expected, List<Run> actual) {
    }

    /**
     * The markers that enclose a change, such as {@code [-} and {@code -]}.
     *
     * @param open
     *         The marker before a change.
     * @param close
     *         The marker after a change.
     */
    record Markers(String open, String close) {
    }

    /**
     * Finds which stretches of the supplied diff hold a change. A stretch is
     * the text before, between, or after the unchanged segments, so a diff with
     * {@code n} unchanged segments has {@code n + 1} stretches. Without the
     * other diff of its pair, a stretch holds a change if it holds a removed,
     * added, or updated segment, or if it is empty and between two unchanged
     * segments, since the other diff then has a change there.
     */
    private static boolean[] changedStretches(final Diff diff) {

        final List<Segment> segments = diff.segments();
        final boolean[] changed = new boolean[sameCount(segments) + 1];
        int stretch = 0;
        boolean isEmpty = true;

        for (final Segment segment : segments) {
            if (segment instanceof Same) {
                changed[stretch] |= isEmpty && stretch > 0;
                stretch++;
                isEmpty = true;
            }
            else {
                changed[stretch] |= !(segment instanceof Omitted);
                isEmpty = false;
            }
        }

        return changed;
    }

    /**
     * Finds which stretches of the supplied pair hold a change (see
     * {@link #changedStretches(Diff)}), which is a stretch in which either diff
     * has a removed, added, or updated segment. Both diffs of a pair hold the
     * same number of unchanged segments, so their stretches line up.
     */
    private static boolean[] changedStretches(final Diff expected, final Diff actual) {

        final List<Segment> expectedSegments = expected.segments();
        final List<Segment> actualSegments = actual.segments();
        final boolean[] changed = new boolean[sameCount(expectedSegments) + 1];
        int i = 0;
        int j = 0;

        for (int stretch = 0; stretch < changed.length; stretch++) {

            while (i < expectedSegments.size() && !(expectedSegments.get(i) instanceof Same)) {
                changed[stretch] |= !(expectedSegments.get(i++) instanceof Omitted);
            }

            while (j < actualSegments.size() && !(actualSegments.get(j) instanceof Same)) {
                changed[stretch] |= !(actualSegments.get(j++) instanceof Omitted);
            }

            i++;
            j++;
        }

        return changed;
    }

    private static int sameCount(final List<Segment> segments) {

        int count = 0;

        for (final Segment segment : segments) {
            if (segment instanceof Same) {
                count++;
            }
        }

        return count;
    }

    /**
     * Writes the supplied diff to the supplied output, cutting its unchanged
     * text to the supplied context next to each changed stretch, and enclosing
     * each changed stretch in markers if the output marks changes. A changed
     * stretch that holds nothing in this diff is marked by empty markers.
     * Consecutive text left out, such as unchanged text cut next to text left
     * out when it was captured, is shown as a single ellipsis.
     */
    private static void write(final Diff diff, final boolean[] changed, final int context, final Output output) {

        boolean endsWithOmitted = false;
        boolean isOpen = false;
        int stretch = 0;

        for (final Segment segment : diff.segments()) {

            if (segment instanceof Same(final String unchanged)) {

                if (closeChanged(output, changed[stretch], isOpen)) {
                    endsWithOmitted = false;
                }

                isOpen = false;
                endsWithOmitted = writeUnchanged(
                        output,
                        unchanged,
                        changed[stretch],
                        changed[stretch + 1],
                        context,
                        endsWithOmitted
                );
                stretch++;
                continue;
            }

            if (changed[stretch] && !isOpen && output.open()) {
                isOpen = true;
                endsWithOmitted = false;
            }

            if (segment instanceof Omitted(final int count)) {
                output.omitted(count, !endsWithOmitted);
                endsWithOmitted = true;
            }
            else {

                final String text = segment.text();

                output.text(text, 0, text.length());
                endsWithOmitted = false;
            }
        }

        closeChanged(output, changed[stretch], isOpen);
    }

    /**
     * Closes the markers of a changed stretch, opening them first if the
     * stretch holds nothing in this diff.
     *
     * @return True if markers were written; false otherwise.
     */
    private static boolean closeChanged(final Output output, final boolean isChanged, final boolean isOpen) {

        if (!isChanged || !isOpen && !output.open()) {
            return false;
        }

        output.close();

        return true;
    }

    /**
     * Writes the supplied unchanged text, keeping the supplied context at its
     * start (if it follows a change) and at its end (if it precedes a change),
     * and leaving out the rest, unless too few characters would be left out.
     * Text that is not next to a change has no context to keep, and is written
     * whole.
     *
     * @return True if the written text ends with an ellipsis; false otherwise.
     */
    private static boolean writeUnchanged(
            final Output output,
            final String unchanged,
            final boolean followsChange,
            final boolean precedesChange,
            final int context,
            final boolean endsWithOmitted
    ) {

        final int length = unchanged.length();

        if (!followsChange && !precedesChange) {
            output.text(unchanged, 0, length);
            return false;
        }

        final Cuts.Cursor cuts = Cuts.cursor(unchanged, 0);
        final int headEnd = followsChange ? Cuts.keptLength(length, context, cuts::isAllowed) : 0;
        final int tailStart = precedesChange ?
                length - Cuts.keptLength(length - headEnd, context, kept -> cuts.isAllowed(length - kept)) :
                length;

        if (tailStart - headEnd < MIN_OMITTED) {
            output.text(unchanged, 0, length);
            return false;
        }

        output.text(unchanged, 0, headEnd);
        output.omitted(tailStart - headEnd, headEnd > 0 || !endsWithOmitted);
        output.text(unchanged, tailStart, length);

        return tailStart == length;
    }

    /**
     * Where the text of a diff is written to.
     */
    private interface Output {

        /**
         * Writes part of the supplied text.
         *
         * @param text
         *         The text.
         * @param start
         *         The start of the part, inclusive.
         * @param end
         *         The end of the part, exclusive.
         */
        void text(String text, int start, int end);

        /**
         * Writes text that was left out, shown as an ellipsis.
         *
         * @param count
         *         The number of characters left out.
         * @param isShown
         *         True if an ellipsis is written; false if the characters are
         *         left out next to an ellipsis that was already written.
         */
        void omitted(int count, boolean isShown);

        /**
         * Writes the marker before a change, if changes are marked.
         *
         * @return True if the marker was written; false if changes are not
         * marked.
         */
        boolean open();

        /**
         * Writes the marker after a change, which is only called after
         * {@link #open()} wrote the marker before it.
         */
        void close();
    }

    private static final class PlainText implements Output {

        private final StringBuilder text = new StringBuilder();

        @Override
        public void text(final String text, final int start, final int end) {
            this.text.append(text, start, end);
        }

        @Override
        public void omitted(final int count, final boolean isShown) {
            if (isShown) {
                text.append(Truncation.ELLIPSIS);
            }
        }

        @Override
        public boolean open() {
            return false;
        }

        @Override
        public void close() {
            // Never called, since no marker is opened
        }

        @Override
        public String toString() {
            return text.toString();
        }
    }

    private static final class RunsOutput implements Output {

        private final Markers markers;
        private final Run open;
        private final Run close;
        private final Run closingQuote;
        private final int reach;
        private final List<Run> runs = new ArrayList<>(32);
        private int length = 0;
        private boolean isOpen = false;
        private boolean isCut = false;
        private long charactersCut = 0;

        private RunsOutput(final Markers markers, final String quote, final int reach) {
            this.markers = markers;
            this.open = Run.opening(markers.open());
            this.close = Run.closing(markers.close());
            this.closingQuote = Run.closing(quote);
            this.reach = reach;
            add(Run.opening(quote), quote.length());
        }

        @Override
        public void text(final String text, final int start, final int end) {

            if (isCut) {
                charactersCut += end - start;
                return;
            }

            // Each character is shown as at least one character, so no more
            // characters than the room left are needed to reach the reach
            final int room = Math.max(0, reach - length);
            final int shownEnd = end - start <= room ? end : Cuts.atOrBefore(text, start, start + room);

            if (shownEnd > start) {
                final String part = start == 0 && shownEnd == text.length() ? text : text.substring(start, shownEnd);
                add(isOpen ? Run.whole(part) : Run.exact(part), part.length());
            }

            if (shownEnd < end) {
                isCut = true;
                charactersCut += end - shownEnd;
            }
        }

        @Override
        public void omitted(final int count, final boolean isShown) {

            if (isCut) {
                charactersCut += count;
            }
            else if (isShown) {
                add(Run.elided(count), Truncation.ELLIPSIS.length());
            }
            else {
                // The characters are left out next to the last ellipsis, which
                // stands for them as well
                runs.set(runs.size() - 1, Run.elided(runs.getLast().count() + count));
            }
        }

        @Override
        public boolean open() {

            if (!isCut) {
                add(open, markers.open().length());
                isOpen = true;
            }

            return true;
        }

        @Override
        public void close() {

            if (!isCut) {
                add(close, markers.close().length());
                isOpen = false;
            }
        }

        private void add(final Run run, final int textLength) {
            runs.add(run);
            length += textLength;
        }

        private List<Run> runs() {
            runs.add(isCut ? Run.elided(charactersCut) : closingQuote);
            return runs;
        }
    }
}
