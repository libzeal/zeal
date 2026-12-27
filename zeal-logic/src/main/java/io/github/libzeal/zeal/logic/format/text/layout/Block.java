package io.github.libzeal.zeal.logic.format.text.layout;

// TODO - Updated documentation: A block has two methods, so it can no longer be a lambda
/**
 * A rectangular piece of formatted text, such as a paragraph, a table, or an
 * entire section. Blocks are composed to create larger blocks: a block that
 * contains other blocks decides how wide each one may be and then arranges the
 * lines that they render.
 * <p>
 * A block is displayed in two steps: {@link #mark(Symbols)} adds the symbols of
 * a theme to its text, and {@link #render(int)} fits the result to a width.
 * Most custom blocks do not need to implement either step, since they can be
 * composed from others using {@link Blocks}:
 * <pre>{@code
 * final Block quote = Paragraph.of("Not all those who wander are lost");
 * final Block indented = Blocks.indented(2, quote);
 * }</pre>
 *
 * @author Justin Albano
 */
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

    /**
     * Renders the block within the supplied width.
     *
     * @param width
     *         The width available to the block. A block should keep its lines
     *         within this width, but may exceed it if the width is too narrow
     *         to show anything useful. A block should never fail because of the
     *         width, since it may be nested within other blocks (thus
     *         constraining space); the blocks of this package bring any width
     *         within the supported widths using {@link #width(int)}.
     *
     * @return The rendered lines.
     */
    Lines render(int width);

    // TODO Review generated documentation
    /**
     * Adds the supplied symbols around the text of this block. A block that
     * contains other blocks marks each of them, and a block without any symbols
     * to add can return itself. This block is not changed.
     *
     * @param symbols
     *         The symbols to add.
     *
     * @return The marked block.
     */
    Block mark(Symbols symbols);
}
