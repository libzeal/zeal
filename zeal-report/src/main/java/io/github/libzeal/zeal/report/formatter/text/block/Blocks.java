package io.github.libzeal.zeal.report.formatter.text.block;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.IntFunction;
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
 *         .render(Space.of(120))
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

        requireNonNull(lines);

        return space -> lines;
    }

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

        requireNonNull(content);

        return space -> content.render(space.narrowedBy(spaces)).indent(spaces);
    }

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

        requireNonNull(left);
        requireNonNull(content);

        return space -> left.beside(content.render(space.narrowedBy(left.width())));
    }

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

        requireNonNull(content);

        if (minimumWidth > maximumWidth) {
            throw new IllegalArgumentException("The minimum width must not be greater than the maximum width ("
                    + maximumWidth + "), but was " + minimumWidth);
        }

        return space -> content.render(space.withWidth(Math.clamp(space.width(), minimumWidth, maximumWidth)));
    }

    /**
     * Creates a block that shows the longest version of a paragraph that fits
     * in a number of lines. For example:
     * <pre>{@code
     * String walkers = "Frodo Sam Merry Pippin";
     *
     * Blocks.longestFit(
     *         1,
     *         length -> Paragraph.of(
     *                 walkers.substring(0, Math.min(length, walkers.length())) + "!"
     *         ),
     *         Line.of("Nobody")
     * ).render(Space.of(10));
     * }</pre>
     * This creates:
     * <pre>{@code
     * Frodo Sam!
     * }</pre>
     * A longer length must never create a shorter paragraph, since the longest
     * length that fits is found by trying only some of them.
     *
     * @param maximumLines
     *         The maximum number of lines.
     * @param ofLength
     *         Creates the paragraph for a length, which is 0 for the shortest
     *         version and {@link Integer#MAX_VALUE} for the whole paragraph.
     *         What the length measures is up to the function.
     * @param otherwise
     *         The block shown if the shortest version does not fit.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         The supplied function or block is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied maximum number of lines is less than 1.
     */
    public static Block longestFit(
            final int maximumLines,
            final IntFunction<Paragraph> ofLength,
            final Block otherwise
    ) {
        return new LongestFit(maximumLines, ofLength, otherwise);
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
        public Lines render(final Space space) {

            final List<Lines> rendered = new ArrayList<>(blocks.size());

            for (final Block block : blocks) {
                rendered.add(block.render(space));
            }

            return Lines.stack(rendered);
        }
    }
}
