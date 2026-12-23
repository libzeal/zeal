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

    /**
     * Creates a new bracket diff formatter.
     */
    public BracketDiffFormatter() {
    }

    @Override
    public List<DiffPart> format(
            final Diff expected,
            final Diff actual,
            final int maximumWidth,
            final int maximumLines
    ) {

        final Layout layout = DiffLayout.layout(expected, actual, BracketDiffFormatter::token, maximumWidth, maximumLines);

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
