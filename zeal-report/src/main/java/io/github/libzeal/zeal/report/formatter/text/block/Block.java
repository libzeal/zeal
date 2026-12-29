package io.github.libzeal.zeal.report.formatter.text.block;

/**
 * A rectangular piece of formatted text, such as a paragraph, a table, or an
 * entire section. Blocks are composed to create larger blocks: a block that
 * contains other blocks decides how wide each one may be and then arranges the
 * lines that they render.
 * <p>
 * Since a block has a single method, a custom block can be written as a
 * lambda:
 * <pre>{@code
 * final Block quote = Paragraph.of("Not all those who wander are lost");
 * final Block indented = space -> quote.render(space.narrowedBy(2)).indent(2);
 * }</pre>
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface Block {

    /**
     * The narrowest width that blocks are rendered to: enough for one character
     * and an ellipsis. A width narrower than {@code MINIMUM_WIDTH} is treated
     * as {@code MINIMUM_WIDTH} (see {@link #width(int)}).
     */
    int MINIMUM_WIDTH = 4;

    /**
     * The widest width that blocks are rendered to. A width wider than
     * {@code MAXIMUM_WIDTH} is treated as {@code MAXIMUM_WIDTH} (see
     * {@link #width(int)}), so that a very large width cannot cause a block to
     * create very long lines, such as rules or padding.
     */
    int MAXIMUM_WIDTH = 10_000;

    /**
     * Clamps the supplied width within the widths that blocks are rendered to,
     * from {@link #MINIMUM_WIDTH} to {@link #MAXIMUM_WIDTH}. Blocks call this
     * with the width that they are rendered to, so that any width can be
     * supplied, such as a negative width left over after indenting, or
     * {@link Integer#MAX_VALUE} for as wide as possible.
     *
     * @param width
     *         The requested width.
     *
     * @return The width to render to.
     */
    static int width(final int width) {
        return Math.clamp(width, MINIMUM_WIDTH, MAXIMUM_WIDTH);
    }

    /**
     * Renders the block within the supplied space.
     * <p>
     * The width can be any number. For example, it is negative if a block is
     * indented by more than the width that was left. A block should therefore
     * never fail because of the width, and should use {@link #width(int)} to
     * bring it within the supported range. If the width is too narrow to show
     * anything useful, the lines may be wider than it.
     * <p>
     * If a block contains another block, it should pass on the space that it
     * was given, rather than create a new one. To give the inner block a
     * different width, change the width of that space:
     * <pre>{@code
     * inner.render(space.narrowedBy(2));           // Keeps the symbols
     * inner.render(Space.of(space.width() - 2));   // Loses the symbols
     * }</pre>
     *
     * @param space
     *         The width available to the block, and the symbols to add around
     *         its text. The symbols take up part of the width.
     *
     * @return The rendered lines.
     */
    Lines render(Space space);
}
