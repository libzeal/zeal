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
        public Lines render(final int width) {
            final List<Lines> rendered = new ArrayList<>(blocks.size());

            for (final Block block : blocks) {
                rendered.add(block.render(width));
            }

            return Lines.stack(rendered);
        }
    }
}
