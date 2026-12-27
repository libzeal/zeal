package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Escaper;

import java.util.List;
import java.util.Set;
// TODO - Updated documentation: Added the roles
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
 *         around it. Both dividers are escaped (e.g., a tab becomes
 *         {@code \t}), and the shorter of the two is padded with spaces, so
 *         that both have the same width.
 * @param roles
 *         The roles of the divider. Any symbols of these roles are not added to
 *         it, since the divider must keep its width.
 *
 * @author Justin Albano
 */
public record Divider(String firstLine, String remainingLines, Set<Role> roles) {

    // TODO - Updated documentation: Added the roles
    /**
     * Creates a new divider.
     *
     * @param firstLine
     *         The divider on the first line of a row.
     * @param remainingLines
     *         The divider on every line after the first.
     * @param roles
     *         The roles of the divider.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments is {@code null}.
     */
    public Divider {

        roles = Roles.copyOf(roles);

        final String first = Escaper.escape(firstLine);
        final String remaining = Escaper.escape(remainingLines);
        final int width = Math.max(first.length(), remaining.length());

        firstLine = first + " ".repeat(width - first.length());
        remainingLines = remaining + " ".repeat(width - remaining.length());
    }

    // TODO Review generated documentation
    /**
     * Creates a divider without any roles.
     *
     * @param firstLine
     *         The divider on the first line of a row.
     * @param remainingLines
     *         The divider on every line after the first.
     *
     * @throws NullPointerException
     *         Either of the supplied dividers is {@code null}.
     */
    public Divider(final String firstLine, final String remainingLines) {
        this(firstLine, remainingLines, Roles.of());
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

    // TODO Review generated documentation
    /**
     * Creates a copy of this divider with the supplied roles, which replace any
     * that it already has.
     *
     * @param roles
     *         The roles.
     *
     * @return The copy.
     *
     * @throws NullPointerException
     *         Any of the supplied roles are {@code null}.
     */
    public Divider as(final Role... roles) {
        return new Divider(firstLine, remainingLines, Roles.of(roles));
    }

    ArrangedLine line(final int line) {

        final String text = line == 0 ? firstLine : remainingLines;

        return roles.isEmpty() || text.isBlank() ?
                new ArrangedLine(text) :
                new ArrangedLine(text, List.of(new Span(0, text.length(), roles)));
    }

    int width() {
        return firstLine.length();
    }
}
