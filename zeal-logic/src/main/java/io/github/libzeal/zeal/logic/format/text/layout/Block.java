package io.github.libzeal.zeal.logic.format.text.layout;

// TODO - Updated documentation: A block is rendered within a Space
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
     * and an ellipsis. A width narrower than {@code MINIMUM_WIDTH} is treated as
     * {@code MINIMUM_WIDTH} (see {@link #width(int)}).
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

    // TODO - Updated documentation: The width is part of the space, along with the symbols
    /**
     * Renders the block within the supplied space.
     *
     * @param space
     *         The width available to the block and the symbols to add around its
     *         text. A block should keep its lines within the width, but may
     *         exceed it if the width is too narrow to show anything useful. A
     *         block should never fail because of the width, since it may be
     *         nested within other blocks (thus constraining space); the blocks
     *         of this package bring any width within the supported widths using
     *         {@link #width(int)}. A block that contains other blocks passes
     *         the symbols on to them, which count toward the width.
     *
     * @return The rendered lines.
     */
    Lines render(Space space);
}
