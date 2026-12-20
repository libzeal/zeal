package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.DurationFormatter;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.TreeConfiguration;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A section that displays an evaluation as a tree, with one line for each
 * evaluation that is shown. Each line shows whether the evaluation passed,
 * failed, or was skipped, along with its name and duration, and marks the
 * evaluations that are root causes (or that decided a passing result). Which
 * evaluations are shown is decided by {@link TreePlanner}, which collapses the
 * evaluations that are not shown into lines that count them. For example:
 * <pre>{@code
 * Evaluation:
 * [F] AND (2ms)
 *     [T] a (1ms)
 *         (+8 more: 8 passed)
 *     [F] b (1ms)  <-- Root cause
 * }</pre>
 *
 * @author Justin Albano
 */
final class Tree implements TextSection {

    static final String ROOT_CAUSE = "Root cause";
    static final String DECIDED_BY = "Decided by";
    private static final String INDENT = "    ";
    private static final TreePlanner PLANNER = new TreePlanner();

    private static final class Status {

        private Status() {
        }

        // Every status is a single symbol in brackets followed by a space
        // (e.g., "[T] "), so every status has the same width and the names that
        // follow the statuses line up
        private static final String FORMAT = "[%c] ";
        private static final String PASSED = FORMAT.formatted('T');
        private static final String FAILED = FORMAT.formatted('F');
        private static final String SKIPPED = FORMAT.formatted('-');
        private static final int WIDTH = FORMAT.formatted(' ').length();
    }

    private final List<Entry> entries;
    private final TextConfiguration configuration;

    private Tree(final List<Entry> entries, final TextConfiguration configuration) {
        this.entries = List.copyOf(entries);
        this.configuration = configuration;
    }

    /**
     * Creates a tree of the supplied evaluation. The evaluations along the
     * supplied traces are marked (and always shown), with the root cause of
     * each trace labeled as a root cause, or as the evaluation that decided the
     * result if the supplied evaluation passed.
     *
     * @param root
     *         The evaluation at the root of the tree.
     * @param traces
     *         The cause traces of the supplied evaluation.
     * @param configuration
     *         The configuration of the output.
     *
     * @return A tree of the supplied evaluation.
     */
    static Tree of(
            final Evaluation root,
            final List<Cause.Trace> traces,
            final TextConfiguration configuration
    ) {
        return new Tree(PLANNER.plan(root, traces, configuration.tree()), configuration);
    }

    /**
     * Obtains the entries of the tree, in the order in which they are
     * displayed.
     *
     * @return The entries of the tree.
     */
    List<Entry> entries() {
        return entries;
    }

    /**
     * An entry in the tree (usually represented as a single line in the tree).
     * The implementation types represent the possible entries, including a
     * complete evaluation, a skipped evaluation, and a collapsed evaluation
     * (derived from one or more entries collapsed into a single line).
     *
     * @author Justin Albano
     */
    sealed interface Entry permits Completed, Skipped, Collapsed, Elided {

        /**
         * Obtains the depth of the entry.
         *
         * @return The depth of the entry.
         */
        int depth();

        /**
         * Generates the content of the line for this entry, <em>without its
         * indentation</em>. The content must fit within the supplied maximum
         * width, which is the width of the line that remains after the
         * indentation.
         *
         * @param maxWidth
         *         The maximum width of the content.
         * @param minNameWidth
         *         The minimum width of a name, even when the content has less
         *         room.
         *
         * @return The content of the line for this entry.
         */
        String content(int maxWidth, int minNameWidth);

        /**
         * Generates a stringified line corresponding to the entry.
         *
         * @param configuration
         *         The configuration of the output.
         *
         * @return A stringified line corresponding to the entry.
         */
        default String line(final TextConfiguration configuration) {

            final TreeConfiguration tree = configuration.tree();
            final String indent = indentOf(depth(), tree.maximumIndentDepth());

            final int contentWidth = configuration.maximumLineWidth() - indent.length();

            final String content = content(contentWidth, tree.minimumNameWidth());

            return indent + content;
        }

        /**
         * Shortens the supplied name to fit in the supplied maximum width. The
         * supplied name is not shortened if the name is already shorter than
         * the supplied maximum width. The name is the only part of a line that
         * is shortened, so that the result, timing, and marker are always
         * shown
         *
         * @param name
         *         The name to shorten.
         * @param maxWidth
         *         The maximum width.
         * @param minWidth
         *         The minimum width, which applies even when the maximum width
         *         is smaller.
         *
         * @return The supplied name shorted to fit within the supplied maximum
         * width.
         */
        static String fitName(final String name, final int maxWidth, final int minWidth) {

            final int width = Math.max(
                    minWidth,
                    maxWidth
            );

            return TextLayout.fit(name, width);
        }
    }

    /**
     * An entry that completed (succeeded or failed).
     *
     * @param depth
     *         The depth of the entry.
     * @param isTrue
     *         Flag denoting if the entry passed or failed.
     * @param name
     *         The name of the entry.
     * @param duration
     *         The duration of the execution.
     * @param marker
     *         An optional marker (denoting if the evaluation was decided by or
     *         caused by this entry).
     */
    record Completed(
            int depth,
            boolean isTrue,
            String name,
            Duration duration,
            @Nullable String marker
    ) implements Entry {

        private static final String MARKER_ARROW = "  <-- ";

        /**
         * Creates an entry that completed (succeeded or failed).
         *
         * @param depth
         *         The depth of the entry.
         * @param isTrue
         *         Flag denoting if the entry passed or failed.
         * @param name
         *         The name of the entry.
         * @param duration
         *         The duration of the execution.
         * @param marker
         *         An optional marker (denoting if the evaluation was decided by
         *         or caused by this entry).
         *
         * @throws NullPointerException
         *         The supplied name or duration was {@code null}.
         */
        Completed {
            requireNonNull(name);
            requireNonNull(duration);
        }

        /**
         * {@inheritDoc}
         * <p>
         * The content is the status, name, and duration of the evaluation,
         * followed by its marker (if any), such as
         * {@code [F] isEqualTo[2] (1ms)  <-- Root cause}. Only the name is
         * shortened to fit, so that the status, duration, and marker are always
         * shown.
         */
        @Override
        public String content(final int maxWidth, final int minNameWidth) {

            final String status = isTrue ? Status.PASSED : Status.FAILED;
            final String markerSuffix = marker == null ? "" : MARKER_ARROW + marker;

            final String suffix = " (" + DurationFormatter.format(duration) + ")" +
                    markerSuffix;

            final int nameWidth = maxWidth - (status.length() + suffix.length());

            return status + Entry.fitName(name, nameWidth, minNameWidth) + suffix;
        }
    }

    /**
     * An entry denoting an evaluation that was skipped.
     *
     * @param depth
     *         The depth of the entry.
     * @param name
     *         The name of the entry.
     */
    record Skipped(int depth, String name) implements Entry {

        private static final String SUFFIX = " (skipped)";

        /**
         * Creates a skipped entry.
         *
         * @param depth
         *         The depth of the entry.
         * @param name
         *         The name of the entry.
         *
         * @throws NullPointerException
         *         The supplied name is {@code null}.
         */
        Skipped {
            requireNonNull(name);
        }

        /**
         * {@inheritDoc}
         * <p>
         * The content is the skipped status and name of the evaluation, such as
         * {@code [-] isNull (skipped)}. Only the name is shortened to fit.
         */
        @Override
        public String content(final int maxWidth, final int minNameWidth) {

            final int nameWidth = maxWidth - (Status.SKIPPED.length() + SUFFIX.length());

            return Status.SKIPPED + Entry.fitName(name, nameWidth, minNameWidth) + SUFFIX;
        }
    }

    /**
     * An entry denoting one or more evaluations that are collapsed or hidden.
     * For example, a group of multiple evaluations with the same result (such
     * as 10 evaluations that are all passing) collapsed into a single entry.
     * This entry simply displays the number of passed, failed, and skipped that
     * were collapsed into a single entry.
     *
     * @param depth
     *         The depth of the entry.
     * @param passed
     *         The number of passed evaluations.
     * @param failed
     *         The number of failed evaluations.
     * @param skipped
     *         The number of skipped evaluations.
     */
    record Collapsed(
            int depth, int passed, int failed, int skipped
    ) implements Entry {

        /**
         * Creates a new entry without any evaluations (passed, failed, and
         * skipped all equal 0).
         *
         * @param depth
         *         The depth of the entry.
         *
         * @return The entry without any evaluations.
         */
        static Collapsed none(final int depth) {
            return new Collapsed(depth, 0, 0, 0);
        }

        /**
         * The number of evaluations that are collapsed in this entry. This
         * value equals the sum of the passed, failed, and skipped evaluations.
         *
         * @return The number of evaluations collapsed into this entry.
         */
        int count() {
            return passed + failed + skipped;
        }

        /**
         * A wither that creates a new collapsed entry with the passed count
         * incremented (one more passed evaluation).
         *
         * @return A new collapsed entry with the passed count incremented.
         */
        Collapsed withPassed() {
            return new Collapsed(depth, passed + 1, failed, skipped);
        }

        /**
         * A wither that creates a new collapsed entry with the failed count
         * incremented (one more failed evaluation).
         *
         * @return A new collapsed entry with the failed count incremented.
         */
        Collapsed withFailed() {
            return new Collapsed(depth, passed, failed + 1, skipped);
        }

        /**
         * A wither that creates a new collapsed entry with the skipped count
         * incremented (one more skipped evaluation).
         *
         * @return A new collapsed entry with the skipped count incremented.
         */
        Collapsed withSkipped() {
            return new Collapsed(depth, passed, failed, skipped + 1);
        }

        /**
         * {@inheritDoc}
         * <p>
         * The content is a caption counting the collapsed evaluations by
         * result, such as {@code (+6 more: 1 passed, 3 failed, 2 skipped)},
         * aligned with the names of its siblings. Results with a count of zero
         * are left out. The caption is not shortened, so it ignores the maximum
         * width.
         */
        @Override
        public String content(final int maxWidth, final int minNameWidth) {

            final List<String> results = new ArrayList<>();

            if (passed > 0) {
                results.add(passed + " passed");
            }

            if (failed > 0) {
                results.add(failed + " failed");
            }

            if (skipped > 0) {
                results.add(skipped + " skipped");
            }

            // The caption is aligned (padded) with the names of its siblings,
            // rather than with their statuses
            final String padding = " ".repeat(Status.WIDTH);
            final String label = "more: " + String.join(", ", results);
            final String caption = TextLayout.caption(count(), label);

            return padding + caption;
        }
    }

    /**
     * An entry denoting the levels of a path to a root cause that are left out
     * because the path goes deeper than the maximum depth of the tree. The root
     * cause itself follows this entry, so it is still shown.
     *
     * @param depth
     *         The depth of the entry.
     * @param levels
     *         The number of levels left out.
     */
    record Elided(int depth, int levels) implements Entry {

        /**
         * {@inheritDoc}
         * <p>
         * The content is a caption counting the levels left out, such as
         * {@code (+4950 levels)}, aligned with the names of its siblings. The
         * caption is not shortened, so it ignores the maximum width.
         */
        @Override
        public String content(final int maxWidth, final int minNameWidth) {

            final String padding = " ".repeat(Status.WIDTH);

            return padding + TextLayout.caption(levels, "level", "levels");
        }
    }

    /**
     * {@inheritDoc}
     * <p>
     * The lines start with an "Evaluation:" heading, followed by one line for
     * each entry, indented by its depth.
     */
    @Override
    public List<String> lines() {

        final List<String> lines = new ArrayList<>(entries.size() + 1);

        lines.add("Evaluation:");

        entries.stream()
                .map(entry -> entry.line(configuration))
                .forEach(lines::add);

        return lines;
    }

    /**
     * Generates the indentation string that prefixes a line at the supplied
     * depth.
     * <p>
     * Indentation stops growing at a fixed depth, so that deep trees stay
     * within the line width. Deeper entries are tagged with how many levels
     * they are below that depth (e.g., +2).
     *
     * @param depth
     *         The depth of the line.
     * @param maxIndentDepth
     *         The depth at which indentation stops growing.
     *
     * @return The indentation prefix for a line at the supplied depth.
     */
    private static String indentOf(final int depth, final int maxIndentDepth) {

        if (depth <= maxIndentDepth) {
            return INDENT.repeat(depth);
        }

        final int remainingDepth = depth - maxIndentDepth;
        final String depthLeader = "+" + remainingDepth;

        return INDENT.repeat(maxIndentDepth) + depthLeader + " ";
    }
}
