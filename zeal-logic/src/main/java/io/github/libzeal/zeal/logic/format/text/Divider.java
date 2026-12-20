package io.github.libzeal.zeal.logic.format.text;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The text between two columns of a {@link Table}. The first line of a row can
 * have a different divider than its remaining lines. For example, this row uses
 * {@code Divider.onlyFirstLine(" : ")}:
 * <pre>{@code
 * Expected : the first line of the value
 *            the second line of the value
 * }</pre>
 * The same row using {@code Divider.everyLine(" | ")}:
 * <pre>{@code
 * Expected | the first line of the value
 *          | the second line of the value
 * }</pre>
 *
 * @param firstLine
 *         The divider on the first line of a row, including any spaces around
 *         it.
 * @param remainingLines
 *         The divider on every line after the first, including any spaces
 *         around it. The shorter of the two dividers is padded with spaces, so
 *         that both have the same width.
 *
 * @author Justin Albano
 */
public record Divider(String firstLine, String remainingLines) {

    /**
     * Creates a new divider.
     *
     * @param firstLine
     *         The divider on the first line of a row.
     * @param remainingLines
     *         The divider on every line after the first.
     *
     * @throws NullPointerException
     *         Either of the supplied dividers is {@code null}.
     */
    public Divider {

        final String first = TextLayout.escape(firstLine);
        final String remaining = TextLayout.escape(remainingLines);
        final int width = Math.max(first.length(), remaining.length());

        firstLine = first + " ".repeat(width - first.length());
        remainingLines = remaining + " ".repeat(width - remaining.length());
    }

    /**
     * Creates a divider that is only shown on the first line of a row.
     *
     * @param text
     *         The divider, including any spaces around it (e.g.,
     *         {@code " : "}).
     *
     * @return The divider.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public static Divider onlyFirstLine(final String text) {
        return new Divider(text, "");
    }

    /**
     * Creates a divider that is shown on every line of a row.
     *
     * @param text
     *         The divider, including any spaces around it (e.g.,
     *         {@code " | "}).
     *
     * @return The divider.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public static Divider everyLine(final String text) {
        return new Divider(text, text);
    }

    int width() {
        return firstLine.length();
    }

    Lines lines(final int height) {

        if (height == 0) {
            return Lines.empty();
        }

        final List<String> lines = new ArrayList<>(height);

        lines.add(firstLine);
        lines.addAll(Collections.nCopies(height - 1, remainingLines));

        return Lines.of(lines);
    }
}
