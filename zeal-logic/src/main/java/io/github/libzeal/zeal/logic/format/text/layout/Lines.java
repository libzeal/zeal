package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lines of text, which can be arranged with other lines. Lines cannot be
 * modified: each method that arranges them creates new lines.
 *
 * @author Justin Albano
 */
public final class Lines {

    /**
     * The most blank lines created at once (see {@link #blank(int)}), such as
     * the space above or below a {@link Section}, so that a very large count
     * cannot create very large output.
     */
    public static final int MAXIMUM_BLANK_LINES = 1_000;

    private static final Lines EMPTY = new Lines(List.of());

    private final List<ArrangedLine> lines;

    /**
     * Creates the lines. The supplied list is not copied, so it must not be
     * modified afterward.
     *
     * @param lines
     *         The initial set of lines.
     */
    private Lines(final List<ArrangedLine> lines) {
        this.lines = lines;
    }

    /**
     * Obtains lines that contain no text and have no height.
     *
     * @return The empty lines.
     */
    public static Lines empty() {
        return EMPTY;
    }

    /**
     * Creates lines from the supplied text, with one line for each argument.
     *
     * @param lines
     *         The text of each line, which should not be escaped already.
     *         Backslashes and invisible characters, such as line breaks and
     *         tabs, are escaped when the lines are created (e.g., a newline
     *         becomes {@code \n}), so that each argument stays on a single
     *         line.
     *
     * @return The lines.
     *
     * @throws NullPointerException
     *         Any of the supplied lines are {@code null}.
     */
    public static Lines of(final String... lines) {
        return of(List.of(lines));
    }

    /**
     * Creates lines from the supplied text, with one line for each element.
     *
     * @param lines
     *         The text of each line, which should not be escaped already.
     *         Backslashes and invisible characters, such as line breaks and
     *         tabs, are escaped when the lines are created (e.g., a newline
     *         becomes {@code \n}), so that each element stays on a single
     *         line.
     *
     * @return The lines.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or contains a {@code null}
     *         line.
     */
    public static Lines of(final List<String> lines) {

        final List<ArrangedLine> escaped = new ArrayList<>(lines.size());

        for (final String line : lines) {
            escaped.add(new ArrangedLine(Escaper.escape(line)));
        }

        return new Lines(Collections.unmodifiableList(escaped));
    }

    /**
     * Creates a single line from text that is already escaped, without escaping
     * it again. This is intended as a performance enhancement so multiple
     * escaping passes aren't taken over the same string (especially lengthy
     * strings).
     *
     * @param line
     *         The escaped line.
     *
     * @return The lines.
     *
     * @throws NullPointerException
     *         The supplied line is {@code null}.
     */
    static Lines of(final Escaped line) {
        return of(new ArrangedLine(line.toString()));
    }

    // TODO Review generated documentation
    /**
     * Creates a single line that is already arranged.
     *
     * @param line
     *         The line.
     *
     * @return The line.
     */
    static Lines of(final ArrangedLine line) {
        return new Lines(List.of(line));
    }

    /**
     * Creates a builder of lines that are already escaped, so that lines can be
     * added one at a time without escaping them again.
     *
     * @param expectedHeight
     *         The number of lines expected, which is only used to size the
     *         builder.
     *
     * @return The builder.
     */
    static EscapedLinedBuilder builder(final int expectedHeight) {
        return new EscapedLinedBuilder(expectedHeight);
    }

    // TODO - Updated documentation: This is no longer a view
    /**
     * Obtains these lines, for the blocks in this package that combine lines
     * directly.
     *
     * @return An unmodifiable list of the text of these lines.
     */
    List<String> asList() {
        return lines.stream().map(ArrangedLine::text).toList();
    }

    // TODO Review generated documentation
    /**
     * Obtains these lines along with which parts of them have roles.
     *
     * @return The lines, which must not be modified.
     */
    List<ArrangedLine> arranged() {
        return lines;
    }

    /**
     * Creates the supplied number of blank lines.
     *
     * @param count
     *         The number of blank lines. A count greater than
     *         {@link #MAXIMUM_BLANK_LINES} is treated as
     *         {@link #MAXIMUM_BLANK_LINES}.
     *
     * @return The blank lines.
     *
     * @throws IllegalArgumentException
     *         The supplied count is negative.
     */
    public static Lines blank(final int count) {
        final int shown = Math.min(count, MAXIMUM_BLANK_LINES);

        return new Lines(Collections.nCopies(shown, new ArrangedLine("")));
    }

    /**
     * Stacks the supplied lines on top of one another, with the first at the
     * top.
     *
     * @param stack
     *         The lines to stack.
     *
     * @return The stacked lines.
     *
     * @throws NullPointerException
     *         The supplied list is {@code null} or contains a {@code null}
     *         element.
     */
    public static Lines stack(final List<Lines> stack) {

        int height = 0;

        for (final Lines lines : stack) {
            height += lines.lines.size();
        }

        final List<ArrangedLine> stacked = new ArrayList<>(height);

        for (final Lines lines : stack) {
            stacked.addAll(lines.lines);
        }

        return new Lines(stacked);
    }

    /**
     * Places these lines above the supplied lines.
     *
     * @param below
     *         The lines to place below these lines.
     *
     * @return The combined lines.
     */
    public Lines above(final Lines below) {
        return stack(List.of(this, below));
    }

    /**
     * Places these lines to the left of the supplied lines; or stated
     * differently, the supplied lines to the right of the current lines. Every
     * line on the right starts in the same column, just after the widest line
     * on the left. For example,
     * {@code Lines.of("Name: ").beside(Lines.of("one", "two"))}:
     * <pre>{@code
     * Name: one
     *       two
     * }</pre>
     *
     * @param right
     *         The lines to place to the right of these lines.
     *
     * @return The combined lines, which are as high as the higher of the two.
     */
    public Lines beside(final Lines right) {

        // Most lines placed beside others are single lines, such as a name
        // beside its indentation, which need no padding
        if (height() == 1 && right.height() == 1) {
            return of(lines.getFirst().beside(0, right.lines.getFirst()));
        }

        final int leftWidth = width();
        final int combinedHeight = Math.max(height(), right.height());
        final List<ArrangedLine> combined = new ArrayList<>(combinedHeight);

        for (int i = 0; i < combinedHeight; i++) {

            final ArrangedLine left = i < height() ? lines.get(i) : new ArrangedLine("");

            // Lines without anything to their right are not padded, so that
            // they do not end with needless spaces
            final ArrangedLine unpadded = i < right.height() ? left.beside(leftWidth, right.lines.get(i)) : left;

            combined.add(unpadded);
        }

        return new Lines(combined);
    }

    /**
     * Indents each line by the supplied number of spaces. Blank lines are not
     * indented.
     *
     * @param spaces
     *         The number of spaces. A number greater than
     *         {@link Block#MAXIMUM_WIDTH} is treated as
     *         {@link Block#MAXIMUM_WIDTH}.
     *
     * @return The indented lines.
     *
     * @throws IllegalArgumentException
     *         The supplied number of spaces is negative.
     */
    public Lines indent(final int spaces) {

        final int width = Math.min(spaces, Block.MAXIMUM_WIDTH);
        final String indent = " ".repeat(width);

        return new Lines(
                lines.stream()
                        .map(line -> line.text().isEmpty() ? line : line.indentedBy(indent))
                        .toList()
        );
    }

    /**
     * Obtains the width of the widest line.
     *
     * @return The width of the widest line, or 0 if there are no lines.
     */
    public int width() {

        int widest = 0;

        for (int i = 0; i < lines.size(); i++) {
            widest = Math.max(widest, lines.get(i).width());
        }

        return widest;
    }

    /**
     * Obtains the number of lines.
     *
     * @return The number of lines.
     */
    public int height() {
        return lines.size();
    }

    @Override
    public boolean equals(final Object o) {
        return this == o || (o instanceof final Lines other && asList().equals(other.asList()));
    }

    @Override
    public int hashCode() {
        return asList().hashCode();
    }

    /**
     * Joins the lines into a single string, separated by newlines.
     *
     * @return The joined lines, without a newline after the last one.
     */
    @Override
    public String toString() {
        return toText(Colors.none());
    }

    // TODO Review generated documentation
    /**
     * Joins the lines into a single string, separated by newlines, with each
     * part that has roles colored.
     *
     * @param colors
     *         The colors.
     *
     * @return The joined lines, without a newline after the last one.
     */
    public String toText(final Colors colors) {

        int length = 0;

        for (int i = 0; i < lines.size(); i++) {
            length += lines.get(i).width() + 1;
        }

        final StringBuilder text = new StringBuilder(length);

        for (int i = 0; i < lines.size(); i++) {

            if (i > 0) {
                text.append('\n');
            }

            if (colors == Colors.none()) {
                text.append(lines.get(i).text());
            }
            else {
                lines.get(i).colorTo(text, colors);
            }
        }

        return text.toString();
    }

    /**
     * A builder of lines that are already escaped (see
     * {@link Lines#builder(int)}).
     */
    static final class EscapedLinedBuilder {

        private final List<ArrangedLine> lines;

        private EscapedLinedBuilder(final int expectedHeight) {
            this.lines = new ArrayList<>(Math.max(0, expectedHeight));
        }

        /**
         * Adds a line below the lines added so far.
         *
         * @param line
         *         The escaped line.
         *
         * @return This builder.
         *
         * @throws NullPointerException
         *         The supplied line is {@code null}.
         */
        EscapedLinedBuilder add(final Escaped line) {

            return add(new ArrangedLine(line.toString()));
        }

        // TODO Review generated documentation
        /**
         * Adds a line that is already arranged.
         *
         * @param line
         *         The line.
         *
         * @return This builder (fluent interface).
         */
        EscapedLinedBuilder add(final ArrangedLine line) {

            lines.add(line);

            return this;
        }

        /**
         * Creates the lines that were added. The builder must not be used
         * afterward.
         *
         * @return The lines.
         */
        Lines build() {
            return new Lines(Collections.unmodifiableList(lines));
        }
    }
}
