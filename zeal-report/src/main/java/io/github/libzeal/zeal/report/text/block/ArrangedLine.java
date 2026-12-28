package io.github.libzeal.zeal.report.text.block;

import io.github.libzeal.zeal.report.text.theme.Colors;
import io.github.libzeal.zeal.report.text.theme.Role;
import io.github.libzeal.zeal.report.util.Escaper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A line that has been fitted to its width, along with which parts of it have
 * roles.
 * <p>
 * Each part that has roles is a <em>span</em>: where the part starts, where it
 * ends (exclusive), and its {@link Role roles}. For example, this line of an
 * evaluation tree has two spans:
 * <pre>{@code
 * [F] isEqualTo[Frodo]
 * }</pre>
 * <ul>
 *     <li>{@code [F]} is from 0 to 3, and is {@link Role#FAILED} and
 *     {@link Role#DECISIVE}</li>
 *     <li>{@code isEqualTo[Frodo]} is from 4 to 20, and is
 *     {@link Role#DECISIVE}</li>
 * </ul>
 * The space between them has no roles, so it is not in a span, and is never
 * colored.
 * <p>
 * Spans are kept apart from the text because color codes take up no room on the
 * screen. The text holds only what is shown, so its length is its width, and
 * the codes are added once the line is complete (see
 * {@link #colorTo(StringBuilder, Colors)}).
 * <p>
 * Positions are counted from the start of the line. Lines can therefore be
 * stacked without changing their spans, but the spans move if anything is
 * placed to the left of the line, such as an indentation.
 *
 * @param text
 *         The text of the line, which is already escaped unless it is shown
 *         exactly as written.
 * @param spans
 *         The parts of the line that have roles, in order and without
 *         overlaps.
 *
 * @author Justin Albano
 */
record ArrangedLine(String text, List<Span> spans) {

    /**
     * Creates a line without any roles.
     *
     * @param text
     *         The text of the line, which is already escaped.
     */
    ArrangedLine(final String text) {

        this(text, List.of());

        assert Escaper.isEscaped(text) : "Text is not escaped: " + text;
    }

    /**
     * Creates a line of text that is already escaped.
     *
     * @param text
     *         The text of the line, which is already escaped.
     * @param spans
     *         The parts of the line that have roles, in order and without
     *         overlaps.
     *
     * @return The line.
     */
    static ArrangedLine escaped(final String text, final List<Span> spans) {

        assert Escaper.isEscaped(text) : "Text is not escaped: " + text;

        return new ArrangedLine(text, spans);
    }

    /**
     * Creates a line that shows the supplied text exactly as written.
     *
     * @param text
     *         The text of the line, which is not escaped.
     *
     * @return The line, which does not have any roles.
     */
    static ArrangedLine verbatim(final String text) {
        return new ArrangedLine(text, List.of());
    }

    /**
     * Places another line to the right of this one.
     *
     * @param column
     *         The column that the other line starts in. If this line is longer,
     *         the other line starts right after it.
     * @param right
     *         The other line.
     *
     * @return The joined line.
     */
    ArrangedLine beside(final int column, final ArrangedLine right) {

        final String padding = " ".repeat(Math.max(0, column - text.length()));

        final String left = text + padding;

        return new ArrangedLine(left + right.text, Span.join(spans, right.spans, left.length()));
    }

    /**
     * Places spaces before this line.
     *
     * @param indent
     *         The spaces.
     *
     * @return The indented line.
     */
    ArrangedLine indentedBy(final String indent) {
        return new ArrangedLine(indent + text, Span.moved(spans, indent.length()));
    }

    /**
     * Obtains the width of the line.
     *
     * @return The width of the line.
     */
    int width() {
        return text.length();
    }

    /**
     * Adds this line to the supplied text, with each part that has roles
     * colored.
     *
     * @param colored
     *         The text to add this line to.
     * @param colors
     *         The colors.
     */
    void colorTo(final StringBuilder colored, final Colors colors) {

        int position = 0;

        for (int i = 0; i < spans.size(); i++) {

            final Span first = spans.get(i);
            int end = first.end();

            // Neighbors with the same roles are colored as one
            while (i + 1 < spans.size() && spans.get(i + 1).continues(first.roles(), end)) {
                i++;
                end = spans.get(i).end();
            }

            colored.append(text, position, first.start())
                    .append(colors.color(first.roles(), text.substring(first.start(), end)));
            position = end;
        }

        colored.append(text, position, text.length());
    }

    /**
     * Builds a line one part at a time, keeping track of which parts have
     * roles.
     */
    static final class Builder {

        private final StringBuilder text;
        private final List<Span> spans = new ArrayList<>();

        Builder(final int expectedWidth) {
            this.text = new StringBuilder(expectedWidth);
        }

        int width() {
            return text.length();
        }

        /**
         * Obtains a substring of the text starting at the supplied index.
         *
         * @param start
         *         The starting index of the substring.
         *
         * @return A substring of the text starting at the supplied index.
         */
        String textFrom(final int start) {
            return text.substring(start);
        }

        /**
         * Adds text to the end of the line.
         *
         * @param escaped
         *         The text, which is already escaped.
         * @param roles
         *         The roles of the text.
         *
         * @return This builder (fluent interface).
         */
        Builder add(final String escaped, final Set<Role> roles) {

            final int start = text.length();

            text.append(escaped);

            if (!roles.isEmpty() && !escaped.isEmpty()) {
                spans.add(new Span(start, text.length(), roles));
            }

            return this;
        }

        /**
         * Adds another line to the end of the line.
         *
         * @param line
         *         The other line.
         *
         * @return This builder (fluent interface).
         */
        Builder add(final ArrangedLine line) {

            spans.addAll(Span.moved(line.spans, text.length()));
            text.append(line.text);

            return this;
        }

        /**
         * Adds spaces until the line has the supplied width. A line that is
         * already as wide is not changed.
         *
         * @param width
         *         The width.
         *
         * @return This builder (fluent interface).
         */
        Builder padTo(final int width) {

            text.repeat(' ', Math.max(0, width - text.length()));

            return this;
        }

        /**
         * Removes the end of the line.
         *
         * @param width
         *         The width to keep, which is at most the width of the line.
         *
         * @return This builder (fluent interface).
         */
        Builder cutTo(final int width) {

            text.setLength(width);
            spans.removeIf(span -> span.start() >= width);
            spans.replaceAll(span -> new Span(span.start(), Math.min(span.end(), width), span.roles()));

            return this;
        }

        /**
         * Creates the line. The builder must not be used afterward.
         *
         * @return The line.
         */
        ArrangedLine build() {
            return ArrangedLine.escaped(text.toString(), spans);
        }
    }
}
