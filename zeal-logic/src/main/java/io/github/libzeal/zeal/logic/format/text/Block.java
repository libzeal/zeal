package io.github.libzeal.zeal.logic.format.text;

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
 * final Block indented = width -> quote.render(width - 2).indent(2);
 * }</pre>
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface Block {

    /**
     * Renders the block within the supplied width.
     *
     * @param width
     *         The width available to the block. A block should keep its lines
     *         within this width, but may exceed it if the width is too narrow
     *         to show anything useful. A block should never fail because the
     *         width is too narrow, since it may be nested within other blocks
     *         (thus constraining space).
     *
     * @return The rendered lines.
     */
    Lines render(int width);
}
