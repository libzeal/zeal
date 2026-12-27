package io.github.libzeal.zeal.logic.format.text.layout;

import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A block with an optional heading above it and optional blank lines around it.
 * For example:
 * <pre>{@code
 * Section.of(Paragraph.of("Not all those who wander are lost"))
 *         .heading("The Riddle of Strider:")
 *         .spaceAbove(1)
 *         .render(25);
 * }</pre>
 * This creates a blank line followed by:
 * <pre>{@code
 * The Riddle of Strider:
 * Not all those who wander
 * are lost
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Section implements Block {

    private final Block content;
    private @Nullable Heading heading = null;
    private int spaceAbove = 0;
    private int spaceBelow = 0;

    private Section(final Block content) {
        this.content = requireNonNull(content);
    }

    /**
     * Creates a section with the supplied content, without a heading or blank
     * lines around it.
     *
     * @param content
     *         The content of the section.
     *
     * @return The section.
     *
     * @throws NullPointerException
     *         The supplied content is {@code null}.
     */
    public static Section of(final Block content) {
        return new Section(content);
    }

    // TODO - Updated documentation: The theme adds the punctuation
    /**
     * Sets the heading, which is shown on a single line above the content.
     *
     * @param heading
     *         The heading (e.g., "Evaluation"). A theme can add punctuation to
     *         it, such as a colon.
     *
     * @return This section (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied heading is {@code null}.
     */
    public Section heading(final String heading) {
        return heading(Heading.of(heading));
    }

    /**
     * Sets the heading, which is shown above the content. This allows for a
     * heading with a {@link Rule} above or below its title.
     *
     * @param heading
     *         The heading.
     *
     * @return This section.
     *
     * @throws NullPointerException
     *         The supplied heading is {@code null}.
     */
    public Section heading(final Heading heading) {

        this.heading = requireNonNull(heading);

        return this;
    }

    /**
     * Sets the number of blank lines above the heading, or above the content if
     * there is no heading.
     *
     * @param lines
     *         The number of blank lines. At most
     *         {@link Lines#MAXIMUM_BLANK_LINES} blank lines are shown.
     *
     * @return This section (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied number of lines is negative.
     */
    public Section spaceAbove(final int lines) {

        this.spaceAbove = requireNotNegative(lines);

        return this;
    }

    /**
     * Sets the number of blank lines below the content.
     *
     * @param lines
     *         The number of blank lines. At most
     *         {@link Lines#MAXIMUM_BLANK_LINES} blank lines are shown.
     *
     * @return This section (fluent interface).
     *
     * @throws IllegalArgumentException
     *         The supplied number of lines is negative.
     */
    public Section spaceBelow(final int lines) {

        this.spaceBelow = requireNotNegative(lines);

        return this;
    }

    private static int requireNotNegative(final int lines) {

        if (lines < 0) {
            throw new IllegalArgumentException(
                    "The number of blank lines must not be negative, but was "
                            + lines);
        }

        return lines;
    }

    @Override
    public Section mark(final Symbols symbols) {

        final Section marked = new Section(content.mark(symbols));

        marked.heading = heading == null ? null : heading.mark(symbols);
        marked.spaceAbove = spaceAbove;
        marked.spaceBelow = spaceBelow;

        return marked;
    }

    @Override
    public Lines render(final int width) {

        final Lines top = heading == null ? Lines.empty() : heading.render(width);

        return Lines.stack(List.of(
                Lines.blank(spaceAbove),
                top,
                content.render(width),
                Lines.blank(spaceBelow)
        ));
    }
}
