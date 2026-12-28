package io.github.libzeal.zeal.logic.format.text.layout;

import static java.util.Objects.requireNonNull;

// TODO Review generated documentation
/**
 * What a {@link Block} is given to render itself: the width available to it, and
 * the symbols to add around its text. A block that contains other blocks passes
 * its space on to them, usually with a smaller width:
 * <pre>{@code
 * final Block quote = Paragraph.of("Not all those who wander are lost");
 * final Block indented = space -> quote.render(space.narrowedBy(2)).indent(2);
 * }</pre>
 *
 * @param width
 *         The width available to the block, which can be any number, such as a
 *         negative width left over after indenting (see
 *         {@link Block#width(int)}).
 * @param symbols
 *         The symbols to add around text.
 *
 * @author Justin Albano
 */
public record Space(int width, Symbols symbols) {

    // TODO Review generated documentation
    /**
     * Creates a space.
     *
     * @param width
     *         The width available to the block.
     * @param symbols
     *         The symbols to add around text.
     *
     * @throws NullPointerException
     *         The supplied symbols are {@code null}.
     */
    public Space {
        requireNonNull(symbols);
    }

    // TODO Review generated documentation
    /**
     * Creates a space without any symbols.
     *
     * @param width
     *         The width available to the block.
     *
     * @return The space.
     */
    public static Space of(final int width) {
        return new Space(width, Symbols.none());
    }

    // TODO Review generated documentation
    /**
     * Creates a copy of this space with the supplied width.
     *
     * @param width
     *         The width.
     *
     * @return The copy.
     */
    public Space withWidth(final int width) {
        return new Space(width, symbols);
    }

    // TODO Review generated documentation
    /**
     * Creates a copy of this space that is narrower, which leaves room for what
     * is placed beside a block, such as an indentation.
     *
     * @param columns
     *         The number of columns to leave.
     *
     * @return The copy.
     */
    public Space narrowedBy(final int columns) {
        return withWidth(width - columns);
    }
}
