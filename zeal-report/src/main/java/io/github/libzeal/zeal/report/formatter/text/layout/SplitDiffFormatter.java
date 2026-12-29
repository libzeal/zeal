package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Blocks;
import io.github.libzeal.zeal.report.formatter.text.block.Paragraph;
import io.github.libzeal.zeal.report.formatter.text.block.Run;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Theme;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Formats a difference by showing the expected and actual strings separately,
 * with each change marked where it occurs. Changed text has the role
 * {@link Role#REMOVED} in the expected string and {@link Role#ADDED} in the
 * actual string, and the {@link Theme} decides how each one looks.
 * <p>
 * Without color, changes are enclosed in the markers of git's word diff:
 * {@code [-} and {@code -]} in the expected string, and <code>&#123;+</code>
 * and <code>+&#125;</code> in the actual string. Where one string has text that
 * the other does not, the other string holds empty markers. Since the markers
 * are part of the text, the diff reads the same in any font, in logs, and in
 * text that holds brackets of its own, such as JSON.
 * <p>
 * With color, the color replaces the markers. In either case, the diff is
 * followed by a summary that counts the changed ({@code ~}), added ({@code +}),
 * and removed ({@code -}) characters (see {@link Diff#changes(Diff, Diff)}).
 * For example:
 * <pre>
 * Expected : "Not all who w[-o-]nder are [-l-]ost."
 * Actual   : "Not all who w{++}nder are {+L+}ost."
 * Changes  : ~1, -1
 * </pre>
 *
 * @author Justin Albano
 */
public final class SplitDiffFormatter implements DiffFormatter {

    private static final String QUOTE = "\"";

    private final int context;

    /**
     * Creates a new split diff formatter that shows
     * {@value DiffExcerpt#DEFAULT_CONTEXT} unchanged characters on each side of
     * a change.
     */
    public SplitDiffFormatter() {
        this(DiffExcerpt.DEFAULT_CONTEXT);
    }

    /**
     * Creates a new split diff formatter that shows the supplied number of
     * unchanged characters on each side of a change. Longer unchanged text is
     * left out and replaced by an ellipsis, unless only a few characters would
     * be left out.
     *
     * @param context
     *         The number of unchanged characters shown on each side of a
     *         change. A context of 0 shows only the changes.
     *
     * @throws IllegalArgumentException
     *         The supplied context is negative.
     */
    public SplitDiffFormatter(final int context) {

        if (context < 0) {
            throw new IllegalArgumentException("Context must not be negative. Was: " + context);
        }

        this.context = context;
    }

    @Override
    public List<DiffPart> format(
            final Diff expected,
            final Diff actual,
            final int maximumWidth,
            final int maximumLines
    ) {

        requireNonNull(expected);
        requireNonNull(actual);

        if (!Diff.isPair(expected, actual)) {
            throw new IllegalArgumentException("The supplied descriptions are not a pair");
        }

        final DiffExcerpt.Pair excerpts = DiffExcerpt.between(expected, actual, context);
        final List<Run> expectedRuns = runs(excerpts.expected(), Role.REMOVED);
        final List<Run> actualRuns = runs(excerpts.actual(), Role.ADDED);
        final List<DiffPart> parts = new ArrayList<>(3);

        parts.add(new DiffPart.Expected(wrapped(expectedRuns, maximumWidth, maximumLines)));
        parts.add(new DiffPart.Actual(wrapped(actualRuns, maximumWidth, maximumLines)));

        final String summary = summary(Diff.changes(expected, actual));

        if (!summary.isEmpty()) {
            parts.add(new DiffPart.Changes(Paragraph.of(summary)));
        }

        return parts;
    }

    /**
     * Creates the runs of a string, enclosed in quotes.
     *
     * @param excerpt
     *         The excerpt of the string.
     * @param change
     *         The role of its changes.
     *
     * @return The runs.
     */
    private static List<Run> runs(final DiffExcerpt excerpt, final Role change) {

        final List<Run> runs = new ArrayList<>(excerpt.pieces().size() + 2);

        runs.add(Run.opening(QUOTE));

        for (final DiffExcerpt.Piece piece : excerpt.pieces()) {
            runs.add(switch (piece) {
                case DiffExcerpt.Text(final String text) -> Run.exact(text);
                case DiffExcerpt.LeftOut(final long count) -> Run.elided(count);
                case DiffExcerpt.Change(
                        final List<DiffExcerpt.Unmarked> changed
                ) -> changed(changed, change);
            });
        }

        runs.add(Run.closing(QUOTE));

        return runs;
    }

    private static Run changed(final List<DiffExcerpt.Unmarked> pieces, final Role change) {

        final List<Run> runs = new ArrayList<>(pieces.size());

        for (final DiffExcerpt.Unmarked piece : pieces) {
            runs.add(switch (piece) {
                case DiffExcerpt.Text(final String text) -> Run.whole(text);
                case DiffExcerpt.LeftOut(final long count) -> Run.elided(count);
            });
        }

        return Run.group(runs, change);
    }

    /**
     * Wraps the supplied runs of a string, without breaking a line inside a
     * change unless it is wider than a line. The caption counts the characters
     * of the string that are not shown, rather than those of the markers.
     */
    private static Block wrapped(
            final List<Run> runs,
            final int maximumWidth,
            final int maximumLines
    ) {
        final Paragraph paragraph = Paragraph.of(runs).maximumLines(Math.max(1, maximumLines));

        return Blocks.bounded(Block.MINIMUM_WIDTH, Block.width(maximumWidth), paragraph);
    }

    private static String summary(final Diff.Changes changes) {

        final List<String> counts = new ArrayList<>(3);

        if (changes.changed() > 0) {
            counts.add("~" + changes.changed());
        }

        if (changes.added() > 0) {
            counts.add("+" + changes.added());
        }

        if (changes.removed() > 0) {
            counts.add("-" + changes.removed());
        }

        return String.join(", ", counts);
    }
}
