package io.github.libzeal.zeal.logic.format.text;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Text that is wrapped onto as many lines as it needs, breaking between words
 * where possible. If the number of lines is limited and the text does not fit,
 * the last line ends with an ellipsis and is followed by a caption counting the
 * characters that were left out:
 * <pre>{@code
 * All we have to decide is what to
 * do with the time that is give...
 * (+6 characters)
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Paragraph implements Block {

    /**
     * The narrowest line that shows something other than the ellipsis.
     */
    private static final int NARROWEST = TextLayout.ELLIPSIS.length() + 1;

    private final String text;
    private int maximumLines = Integer.MAX_VALUE;

    private Paragraph(final String text) {
        this.text = requireNonNull(text);
    }

    /**
     * Creates a paragraph with the supplied text. The number of lines is not
     * limited unless {@link #maximumLines(int)} is set.
     *
     * @param text
     *         The text of the paragraph. Line breaks and tabs are escaped.
     *
     * @return The paragraph.
     *
     * @throws NullPointerException
     *         The supplied text is {@code null}.
     */
    public static Paragraph of(final String text) {
        return new Paragraph(text);
    }

    /**
     * Limits the number of lines that the text can use.
     *
     * @param maximumLines
     *         The maximum number of lines, not counting the caption that is
     *         added if some of the text was left out.
     *
     * @return This paragraph.
     *
     * @throws IllegalArgumentException
     *         The supplied maximum is less than 1.
     */
    public Paragraph maximumLines(final int maximumLines) {

        if (maximumLines < 1) {
            throw new IllegalArgumentException(
                    "A paragraph requires at least one line, but the maximum was "
                            + maximumLines);
        }

        this.maximumLines = maximumLines;

        return this;
    }

    @Override
    public Lines render(final int width) {

        final TextLayout.Wrapped wrapped = TextLayout.wrap(
                text,
                Math.max(NARROWEST, width),
                maximumLines
        );
        
        final List<String> lines = wrapped.linesWithCaption();

        return Lines.of(lines);
    }
}
