package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.format.text.DiffContext.Markers;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Formats a difference by marking each change inline with the markers of git's
 * word diff: changed text is enclosed in {@code [-} and {@code -]} in the
 * expected string, and in <code>&#123;+</code> and <code>+&#125;</code> in the
 * actual string. Where one string has text that the other does not, the other
 * string holds empty markers.
 * <p>
 * Since the markers are part of the text, the diff reads the same in any font,
 * in logs, and in text that holds brackets of its own, such as JSON. The diff
 * is followed by a summary that counts the changed ({@code ~}), added
 * ({@code +}), and removed ({@code -}) characters (see
 * {@link Diff#changes(Diff, Diff)}). For example:
 * <pre>
 * Expected : "Not all who w[-o-]nder are [-l-]ost."
 * Actual   : "Not all who w{++}nder are {+L+}ost."
 * Changes  : ~1, -1
 * </pre>
 *
 * @author Justin Albano
 */
public final class GitBracketDiffFormatter implements DiffFormatter {

    private static final String QUOTE = "\"";
    private static final Markers REMOVED = new Markers("[-", "-]");
    private static final Markers ADDED = new Markers("{+", "+}");

    private final int context;

    /**
     * Creates a new Git bracket diff formatter that shows
     * {@value DiffContext#DEFAULT_CONTEXT} unchanged characters on each side of
     * a change.
     */
    public GitBracketDiffFormatter() {
        this(DiffContext.DEFAULT_CONTEXT);
    }

    /**
     * Creates a new Git bracket diff formatter that shows the supplied number
     * of unchanged characters on each side of a change. Longer unchanged text
     * is left out and replaced by an ellipsis, unless only a few characters
     * would be left out.
     *
     * @param context
     *         The number of unchanged characters shown on each side of a
     *         change. A context of 0 shows only the changes.
     *
     * @throws IllegalArgumentException
     *         The supplied context is negative.
     */
    public GitBracketDiffFormatter(final int context) {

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

        // Each string is wrapped by itself
        final int reach = TextLayout.reach(maximumWidth, Math.max(1, maximumLines));
        final DiffContext.MarkedTexts texts = DiffContext.marked(
                expected,
                actual,
                context,
                new MarkedText.Builder(REMOVED, QUOTE, reach),
                new MarkedText.Builder(ADDED, QUOTE, reach)
        );
        final List<DiffPart> parts = new ArrayList<>(3);

        parts.add(new DiffPart.Expected(wrapped(texts.expected(), maximumWidth, maximumLines)));
        parts.add(new DiffPart.Actual(wrapped(texts.actual(), maximumWidth, maximumLines)));

        final String summary = summary(Diff.changes(expected, actual));

        if (!summary.isEmpty()) {
            parts.add(new DiffPart.Changes(Paragraph.of(summary)));
        }

        return parts;
    }

    /**
     * Wraps the supplied marked text, without breaking a line inside a change,
     * so that the spaces of a change are never dropped at the end of a line.
     * The caption counts the characters of the string that are not shown,
     * rather than those of the marked text.
     */
    private static Block wrapped(final MarkedText text, final int maximumWidth, final int maximumLines) {
        return width -> TextLayout.wrapEscaped(
                text.escaped(),
                text.isCut(),
                Math.min(width, maximumWidth),
                Math.max(1, maximumLines),
                text::breakAtOrBefore,
                text::charactersAfter
        ).linesWithCaption();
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
