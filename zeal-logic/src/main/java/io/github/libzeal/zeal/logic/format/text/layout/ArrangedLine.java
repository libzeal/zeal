package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Escaper;

import java.util.List;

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
}
