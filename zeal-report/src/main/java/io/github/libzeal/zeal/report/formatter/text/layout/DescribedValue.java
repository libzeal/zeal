package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.report.formatter.text.block.*;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;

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
 * .render(Space.of(20));
 * }</pre>
 * This creates:
 * <pre>{@code
 * [Frodo, Sam, ...]
 * (+2 more)
 * }</pre>
 * This is a block of its own, rather than one made from other blocks, since
 * what it shows depends on the width that is available.
 *
 * @author Justin Albano
 */
public final class DescribedValue implements Block {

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
    public Lines render(final Space space) {
        return ValueView.of(description).block(maximumLines, roles).render(space);
    }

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
}
