package io.github.libzeal.zeal.logic.format.text.layout;

import static java.util.Objects.requireNonNull;

/**
 * Text that is kept on a single line. If the line is too wide, the text is cut
 * and ends with an ellipsis, while its prefix and suffix are always shown in
 * full. For example:
 * <pre>{@code
 * Line.of("The Road goes ever on and on")
 *         .prefix("Bilbo: ")
 *         .suffix(" (song)")
 *         .render(30);
 * }</pre>
 * This creates:
 * <pre>{@code
 * Bilbo: The Road goes... (song)
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Line implements Block {

    private final String text;
    private Escaped prefix = Escaped.empty();
    private Escaped suffix = Escaped.empty();
    private int minimumWidth = Block.MINIMUM_WIDTH;

    private Line(final String text) {
        this.text = requireNonNull(text);
    }

    /**
     * Creates a line with the supplied text.
     *
     * @param text
     *         The text of the line, which should not be escaped already. The
     *         line escapes backslashes and invisible characters, such as line
     *         breaks and tabs, when it is rendered.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public static Line of(final String text) {
        return new Line(text);
    }

    /**
     * Sets what is shown before the text, which is never cut.
     *
     * @param prefix
     *         The prefix, including any space between it and the text.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied prefix is {@code null}.
     */
    public Line prefix(final String prefix) {

        this.prefix = Escaped.of(prefix);

        return this;
    }

    /**
     * Sets what is shown after the text, which is never cut.
     *
     * @param suffix
     *         The suffix, including any space between it and the text.
     *
     * @return This line (fluent interface).
     *
     * @throws NullPointerException
     *         The supplied suffix is {@code null}.
     */
    public Line suffix(final String suffix) {

        this.suffix = Escaped.of(suffix);

        return this;
    }

    /**
     * Sets the width that the text can always use, even if the line becomes
     * wider than the space it was given. This keeps the text readable when
     * little space is left for it, such as when it is deeply indented.
     *
     * @param minimumWidth
     *         The minimum width of the text, excluding the prefix and suffix.
     *         Text is never cut to fewer than 4 characters (a single character
     *         and the ellipsis), and a minimum width greater than
     *         {@link Block#MAXIMUM_WIDTH} is treated as
     *         {@link Block#MAXIMUM_WIDTH}.
     *
     * @return This line (fluent interface).
     */
    public Line minimumWidth(final int minimumWidth) {

        this.minimumWidth = Math.clamp(minimumWidth, Block.MINIMUM_WIDTH, Block.MAXIMUM_WIDTH);

        return this;
    }

    @Override
    public Lines render(final int width) {

        final int available = Block.width(width);
        final int leftForText = available - prefix.length() - suffix.length();
        final int textWidth = Math.max(minimumWidth, leftForText);

        return Lines.of(Escaped.join(prefix, TextLayout.fit(text, textWidth), suffix));
    }
}
