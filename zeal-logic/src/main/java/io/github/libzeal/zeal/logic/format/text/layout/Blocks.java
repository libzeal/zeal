package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * Arranges blocks relative to one another. For example, the following stacks
 * three lines, where the last is only included if it is needed:
 * <pre>{@code
 * final boolean isHobbit = true;
 *
 * Blocks.stacked()
 *         .add(Line.of("Meals:"))
 *         .add(Line.of("- Breakfast"))
 *         .addIf(isHobbit, () -> Line.of("- Second breakfast"))
 *         .render(120)
 *         .toString();
 * }</pre>
 * This creates:
 * <pre>{@code
 * Meals:
 * - Breakfast
 * - Second breakfast
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Blocks {

    private Blocks() {
    }

    /**
     * Creates an empty stack, which places each block that is added to it below
     * the one before it.
     *
     * @return The empty stack.
     */
    public static Stacked stacked() {
        return new Stacked();
    }

    // TODO Review generated documentation
    /**
     * Creates a block that always shows the supplied lines, regardless of its
     * width.
     *
     * @param lines
     *         The lines.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         The supplied lines are {@code null}.
     */
    public static Block fixed(final Lines lines) {
        return new Fixed(lines);
    }

    // TODO Review generated documentation
    /**
     * Creates a block that shows other content after an indentation, which is
     * taken from the width available to the content.
     *
     * @param spaces
     *         The number of spaces before each line.
     * @param content
     *         The content.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         The supplied content is {@code null}.
     */
    public static Block indented(final int spaces, final Block content) {
        return new Indented(spaces, content);
    }

    // TODO Review generated documentation
    /**
     * Creates a block that shows other content to the right of fixed lines,
     * which are taken from the width available to the content.
     *
     * @param left
     *         The lines on the left.
     * @param content
     *         The content on the right.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    public static Block beside(final Lines left, final Block content) {
        return new Beside(left, content);
    }

    // TODO Review generated documentation
    /**
     * Creates a block that keeps the width available to other content between
     * the supplied widths.
     *
     * @param minimumWidth
     *         The minimum width. The content uses at least this width, even if
     *         less is available.
     * @param maximumWidth
     *         The maximum width.
     * @param content
     *         The content.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         The supplied content is {@code null}.
     * @throws IllegalArgumentException
     *         The minimum width is greater than the maximum width.
     */
    public static Block bounded(final int minimumWidth, final int maximumWidth, final Block content) {
        return new Bounded(minimumWidth, maximumWidth, content);
    }

    private record Fixed(Lines lines) implements Block {

        private Fixed {
            requireNonNull(lines);
        }

        @Override
        public Lines render(final int width) {
            return lines;
        }

        @Override
        public Block mark(final Symbols symbols) {
            return this;
        }
    }

    private record Indented(int spaces, Block content) implements Block {

        private Indented {
            requireNonNull(content);
        }

        @Override
        public Lines render(final int width) {
            return content.render(width - spaces).indent(spaces);
        }

        @Override
        public Block mark(final Symbols symbols) {

            final Block marked = content.mark(symbols);

            return marked == content ? this : new Indented(spaces, marked);
        }
    }

    private record Beside(Lines left, Block content) implements Block {

        private Beside {
            requireNonNull(left);
            requireNonNull(content);
        }

        @Override
        public Lines render(final int width) {
            return left.beside(content.render(width - left.width()));
        }

        @Override
        public Block mark(final Symbols symbols) {

            final Block marked = content.mark(symbols);

            return marked == content ? this : new Beside(left, marked);
        }
    }

    private record Bounded(int minimumWidth, int maximumWidth, Block content) implements Block {

        private Bounded {

            requireNonNull(content);

            if (minimumWidth > maximumWidth) {
                throw new IllegalArgumentException("The minimum width must not be greater than the maximum width ("
                        + maximumWidth + "), but was " + minimumWidth);
            }
        }

        @Override
        public Lines render(final int width) {
            return content.render(Math.clamp(width, minimumWidth, maximumWidth));
        }

        @Override
        public Block mark(final Symbols symbols) {

            final Block marked = content.mark(symbols);

            return marked == content ? this : new Bounded(minimumWidth, maximumWidth, marked);
        }
    }

    /**
     * Blocks that are stacked on top of one another, with the first at the top.
     * Each block is rendered with the full width of the stack.
     */
    public static final class Stacked implements Block {

        private final List<Block> blocks = new ArrayList<>();

        private Stacked() {
        }

        /**
         * Adds a block to the bottom of the stack.
         *
         * @param block
         *         The block to add.
         *
         * @return This stack (fluent interface).
         *
         * @throws NullPointerException
         *         The supplied block is {@code null}.
         */
        public Stacked add(final Block block) {

            blocks.add(requireNonNull(block));

            return this;
        }

        /**
         * Adds a block to the bottom of the stack if the supplied condition is
         * true.
         *
         * @param condition
         *         Whether to add the block.
         * @param block
         *         Creates the block. This is only called if the condition is
         *         true.
         *
         * @return This stack (fluent interface).
         *
         * @throws NullPointerException
         *         The condition is true and the created block is {@code null}.
         */
        public Stacked addIf(final boolean condition, final Supplier<? extends Block> block) {
            return condition ? add(block.get()) : this;
        }

        /**
         * Adds each of the supplied blocks to the bottom of the stack, in
         * order.
         *
         * @param blocks
         *         The blocks to add.
         *
         * @return This stack (fluent interface).
         *
         * @throws NullPointerException
         *         The supplied collection is {@code null} or contains a
         *         {@code null} block.
         */
        public Stacked addAll(final Collection<? extends Block> blocks) {

            blocks.forEach(this::add);

            return this;
        }

        @Override
        public Block mark(final Symbols symbols) {

            // Most blocks have no symbols, so the blocks are only copied from
            // the first that does
            for (int i = 0; i < blocks.size(); i++) {

                final Block block = blocks.get(i).mark(symbols);

                if (block != blocks.get(i)) {

                    final Stacked marked = new Stacked();

                    marked.blocks.addAll(blocks.subList(0, i));
                    marked.add(block);

                    for (int next = i + 1; next < blocks.size(); next++) {
                        marked.add(blocks.get(next).mark(symbols));
                    }

                    return marked;
                }
            }

            return this;
        }

        @Override
        public Lines render(final int width) {
            final List<Lines> rendered = new ArrayList<>(blocks.size());

            for (final Block block : blocks) {
                rendered.add(block.render(width));
            }

            return Lines.stack(rendered);
        }
    }
}
