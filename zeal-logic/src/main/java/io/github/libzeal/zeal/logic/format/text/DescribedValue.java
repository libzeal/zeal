package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.format.text.layout.Paragraph;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Run;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;

import static java.util.Objects.requireNonNull;

/**
 * A block that shows a described value, such as the expected or actual value of
 * a root cause. Text is wrapped between words, while sequences and maps are
 * wrapped between their items, and a negated value is shown as
 * {@code not[value]}. Anything that does not fit, or that was left out when the
 * value was described, is counted in a caption. If a phrase does not fit, each
 * of its values is shortened and counted separately, so that the text around
 * the values is kept. For example:
 * <pre>{@code
 * DescribedValue.of(
 *         Description.of(
 *                 List.of("Frodo", "Sam", "Merry", "Pippin")
 *         )
 * )
 * .maximumLines(1)
 * .render(20);
 * }</pre>
 * This creates:
 * <pre>{@code
 * [Frodo, Sam, ...]
 * (+2 more)
 * }</pre>
 *
 * @author Justin Albano
 */
public final class DescribedValue implements Block {

    static final String NOT_OPEN = "not[";
    static final String NOT_CLOSE = "]";

    private final Description description;
    private int maximumLines = Integer.MAX_VALUE;
    private Role[] roles = {};

    private DescribedValue(final Description description) {
        this.description = requireNonNull(description);
    }

    /**
     * Creates a block that shows the supplied description. The number of lines
     * is not limited unless {@link #maximumLines(int)} is set.
     *
     * @param description
     *         The description of the value.
     *
     * @return The block.
     *
     * @throws NullPointerException
     *         The supplied description is {@code null}.
     */
    public static DescribedValue of(final Description description) {
        return new DescribedValue(description);
    }

    /**
     * Limits the number of lines that the value can use.
     *
     * @param maximumLines
     *         The maximum number of lines, not counting the caption that is
     *         added if some of the value was left out.
     *
     * @return This block.
     *
     * @throws IllegalArgumentException
     *         The supplied maximum is less than 1.
     */
    public DescribedValue maximumLines(final int maximumLines) {

        if (maximumLines < 1) {
            throw new IllegalArgumentException(
                    "A value requires at least one line, but the maximum was "
                            + maximumLines);
        }

        this.maximumLines = maximumLines;

        return this;
    }

    @Override
    public Lines render(final int width) {
        return block(description, "", "").render(width);
    }

    // TODO Review generated documentation
    /**
     * Sets the roles of the value.
     *
     * @param roles
     *         The roles.
     *
     * @return This block (fluent interface).
     */
    public DescribedValue as(final Role... roles) {

        this.roles = roles.clone();

        return this;
    }

    @Override
    public Block mark(final Symbols symbols) {
        return block(description, "", "").mark(symbols);
    }

    /**
     * Makes the block of the supplied description between the supplied markers,
     * which enclose a negated description (such as {@code not[} and {@code ]}).
     * The block uses at most the maximum number of lines.
     *
     * @param description
     *         The description.
     * @param open
     *         What is shown before the description.
     * @param close
     *         What is shown after the description.
     *
     * @return The block.
     */
    private Block block(
            final Description description,
            final String open,
            final String close
    ) {
        return switch (description) {
            case final Description.Negated negated ->
                    block(negated.negated(), open + NOT_OPEN, NOT_CLOSE + close);
            case final Description.Phrase phrase ->
                    new DescribedPhrase(phrase, open, close, maximumLines, roles, Symbols.none());
            default ->
                    paragraph(ValueOutline.of(description).enclosedBy(open, close))
                            .maximumLines(maximumLines)
                            .as(roles);
        };
    }

    /**
     * Makes the paragraph of the supplied outline. What opens and closes the
     * value is shown even if the paragraph is cut short, as in
     * {@code [Frodo, ...]}, and is not counted as part of what was left out.
     *
     * @param outline
     *         The outline of the value.
     *
     * @return The paragraph.
     */
    private static Paragraph paragraph(final ValueOutline outline) {

        final Paragraph.Builder paragraph = Paragraph.builder();

        if (!outline.open().isEmpty()) {
            paragraph.add(Run.opening(outline.open()));
        }

        outline.content().accept(paragraph);

        if (outline.omitted() > 0) {
            paragraph.add(Run.omitted(outline.omitted()));
        }
        if (!outline.close().isEmpty()) {
            paragraph.closing(Run.closing(outline.close()));
        }
        if (outline.unit() != null) {
            paragraph.counting(outline.unit());
        }

        return paragraph.build();
    }
}
