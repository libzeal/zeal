package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Change;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Layout;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Row;
import io.github.libzeal.zeal.logic.format.text.DiffLayout.Token;

import java.util.ArrayList;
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
final class BracketDiffFormatter implements DiffFormatter {

    private static final String OPEN = "[";
    private static final String CLOSE = "]";

    @Override
    public List<DiffLine> format(
            final Diff expected,
            final Diff actual,
            final int maximumWidth,
            final int maximumLines
    ) {

        final Layout layout = DiffLayout.layout(expected, actual, BracketDiffFormatter::token, maximumWidth, maximumLines);
        final List<DiffLine> lines = new ArrayList<>();

        for (int i = 0; i < layout.rows().size(); i++) {

            final Row row = layout.rows().get(i);
            final String suffix = layout.isTruncated() && i == layout.rows().size() - 1 ? TextLayout.ELLIPSIS : "";

            lines.add(new DiffLine.Expected(row.expected() + suffix));
            lines.add(new DiffLine.Actual(row.actual() + suffix));
        }

        layout.caption().map(DiffLine.Caption::new).ifPresent(lines::add);

        return lines;
    }

    private static Token token(final Change change) {

        final boolean hasChanges = change.hasChanges();

        return Token.of(
                change,
                enclose(change.expectedText(), hasChanges),
                enclose(change.actualText(), hasChanges)
        );
    }

    private static String enclose(final String text, final boolean hasChanges) {
        return hasChanges ? OPEN + text + CLOSE : text;
    }
}
