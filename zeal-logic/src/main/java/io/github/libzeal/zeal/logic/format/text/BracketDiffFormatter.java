package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Change;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Layout;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Token;

import java.util.List;

/**
 * Formats a difference by enclosing each change in brackets, on a single line
 * for each string. Text that is missing from one of the strings is marked by
 * empty brackets ({@code []}) in that string. For example:
 * <pre>
 * "Hello, w[o]rld! Welcome to the [z]eal library."
 * "Hello, w[]rld! Welcome to the [Z]eal library."
 * </pre>
 *
 * @author Justin Albano
 */
public final class BracketDiffFormatter implements DiffFormatter {

    private static final String OPEN = "[";
    private static final String CLOSE = "]";

    private final int context;

    /**
     * Creates a new bracket diff formatter that shows
     * {@value DiffContext#DEFAULT_CONTEXT} unchanged characters on each side of
     * a change.
     */
    public BracketDiffFormatter() {
        this(DiffContext.DEFAULT_CONTEXT);
    }

    /**
     * Creates a new bracket diff formatter that shows the supplied number of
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
    public BracketDiffFormatter(final int context) {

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

        final Layout layout = DiffLayout.layout(expected, actual, BracketDiffFormatter::token, maximumWidth, maximumLines, context);

        return layout.parts(
                row -> DiffLayout.escapedLine(row.expected()),
                row -> DiffLayout.escapedLine(row.actual())
        );
    }

    private static Token token(final Change change) {

        final boolean hasChanges = change.hasChanges();

        return Token.of(
                change,
                enclose(change.expectedText(), hasChanges),
                enclose(change.actualText(), hasChanges),
                hasChanges ? OPEN.length() : 0
        );
    }

    private static String enclose(final String text, final boolean hasChanges) {
        return hasChanges ? OPEN + text + CLOSE : text;
    }
}
