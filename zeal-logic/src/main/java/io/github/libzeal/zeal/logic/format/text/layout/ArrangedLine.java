package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Escaper;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// TODO Review generated documentation
/**
 * A line that has been fitted to its width, along with which parts of it have
 * roles. The spans are relative to the line, so lines can be stacked without
 * changing them.
 *
 * @param text
 *         The text of the line, which is already escaped.
 * @param spans
 *         The parts of the line that have roles, in order and without overlaps.
 *
 * @author Justin Albano
 */
record ArrangedLine(String text, List<Span> spans) {

    ArrangedLine {
        assert Escaper.isEscaped(text) : "Text is not escaped: " + text;
    }

    // TODO Review generated documentation
    /**
     * Creates a line without any roles.
     *
     * @param text
     *         The text of the line, which is already escaped.
     */
    ArrangedLine(final String text) {
        this(text, List.of());
    }

    int width() {
        return text.length();
    }

    // TODO Review generated documentation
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

    // TODO Review generated documentation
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

    // TODO Review generated documentation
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

    // TODO Review generated documentation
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

        String textFrom(final int start) {
            return text.substring(start);
        }

        // TODO Review generated documentation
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

        // TODO Review generated documentation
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

        // TODO Review generated documentation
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

        // TODO Review generated documentation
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

        // TODO Review generated documentation
        /**
         * Creates the line. The builder must not be used afterward.
         *
         * @return The line.
         */
        ArrangedLine build() {
            return new ArrangedLine(text.toString(), spans);
        }
    }
}
