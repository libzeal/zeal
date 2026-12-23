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

    private final List<String> lines;

    /**
     * Creates the lines. The supplied list is not copied, so it must not be
     * modified afterward.
     *
     * @param lines
     *         The initial set of lines.
     */
    private Lines(final List<String> lines) {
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

        final List<String> escaped = new ArrayList<>(lines.size());

        for (final String line : lines) {
            escaped.add(Escaper.escape(line));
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
        return new Lines(List.of(line.toString()));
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

    /**
     * Obtains these lines, for the blocks in this package that combine lines
     * directly.
     *
     * @return An unmodifiable view of these lines.
     */
    List<String> asList() {
        return Collections.unmodifiableList(lines);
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

        return new Lines(Collections.nCopies(shown, ""));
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

        final List<String> stacked = new ArrayList<>(height);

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
            return new Lines(List.of(lines.getFirst() + right.lines.getFirst()));
        }

        final int leftWidth = width();
        final int combinedHeight = Math.max(height(), right.height());
        final List<String> combined = new ArrayList<>(combinedHeight);

        for (int i = 0; i < combinedHeight; i++) {

            final String left = i < height() ? lines.get(i) : "";

            // Lines without anything to their right are not padded, so that
            // they do not end with needless spaces
            final String unpadded = i < right.height() ? pad(left, leftWidth) + right.lines.get(i) : left;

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
                        .map(line -> line.isEmpty() ? line : indent + line)
                        .toList()
        );
    }

    /**
     * Adds spaces to the end of each line that is narrower than the supplied
     * width. Wider lines are not changed.
     *
     * @param width
     *         The width of the narrowest line in the result. A width greater
     *         than {@link Block#MAXIMUM_WIDTH} is treated as
     *         {@link Block#MAXIMUM_WIDTH}.
     *
     * @return The padded lines.
     */
    public Lines padTo(final int width) {

        final int padded = Math.min(width, Block.MAXIMUM_WIDTH);

        return new Lines(
                lines.stream()
                        .map(line -> pad(line, padded))
                        .toList()
        );
    }

    private static String pad(final String line, final int width) {
        return line.length() >= width ? line : line + " ".repeat(width - line.length());
    }

    /**
     * Obtains the width of the widest line.
     *
     * @return The width of the widest line, or 0 if there are no lines.
     */
    public int width() {

        int widest = 0;

        for (final String line : lines) {
            widest = Math.max(widest, line.length());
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
        return this == o || (o instanceof final Lines other && lines.equals(other.lines));
    }

    @Override
    public int hashCode() {
        return lines.hashCode();
    }

    /**
     * Joins the lines into a single string, separated by newlines.
     *
     * @return The joined lines, without a newline after the last one.
     */
    @Override
    public String toString() {
        return String.join("\n", lines);
    }

    /**
     * A builder of lines that are already escaped (see
     * {@link Lines#builder(int)}).
     */
    static final class EscapedLinedBuilder {

        private final List<String> lines;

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

            lines.add(line.toString());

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
