package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Truncation;

/**
 * A utility class that fits text onto a single line (such as a name in the
 * evaluation tree) by escaping and cutting it. Text that is wrapped onto
 * multiple lines is laid out by {@link Flow}.
 *
 * @author Justin Albano
 */
final class TextLayout {

    static final String ELLIPSIS = Truncation.ELLIPSIS;

    private TextLayout() {
    }

    /**
     * Fits a name or line within the supplied width, escaping it and cutting it
     * at the end if it is too long. The ellipsis always marks where text was
     * left out, and any spaces before it are removed, so that the ellipsis is
     * never separated from the text it follows. Brackets are not closed, since
     * closing them could make a cut name look whole.
     * <p>
     * For example, fitting within a width of {@code 20}:
     * <pre>{@code
     * isEqualTo[Order[id=2, status=OPEN]]  ->  isEqualTo[Order[i...
     * }</pre>
     * Or:
     * <pre>{@code
     * line one
     * line two                             ->  line one\nline two
     * }</pre>
     *
     * @param text
     *         The text to fit.
     * @param width
     *         The maximum width of the result.
     *
     * @return The escaped text, cut to fit within the supplied width.
     */
    static Escaped fit(final String text, final int width) {

        final int available = Block.width(width);

        // Only as much of the text is escaped as can be shown, so that long
        // text is not escaped in full only to be cut
        final String escaped = Escaper.escapeStart(text, available);

        if (escaped.length() <= available) {
            return Escaped.trusted(escaped);
        }

        return Escaped.trusted(beforeEnding(escaped, available, ELLIPSIS) + ELLIPSIS);
    }

    /**
     * Cuts the supplied escaped line short enough to be followed by the
     * supplied ending within the supplied width, without splitting a character
     * or an escape sequence, and drops the spaces that the cut line ends with.
     * For example, cutting {@code "Sam\nGamgee"} to be followed by
     * {@code "..."} within a width of {@code 7} gives {@code "Sam"} rather than
     * {@code "Sam\"}.
     *
     * @param line
     *         The escaped line.
     * @param width
     *         The width that the cut line and the ending must fit within.
     * @param ending
     *         The ending that follows the cut line, such as an ellipsis.
     *
     * @return The cut line, without the ending, which is empty if the first
     * character of the line does not fit.
     */
    private static String beforeEnding(final String line, final int width, final String ending) {
        return TextBreaks.cut(line, width - ending.length()).stripTrailing();
    }

    /**
     * Fits the supplied text within the supplied width once it is escaped, as
     * {@link #fit(String, int)} does, but without escaping it, for text that is
     * escaped later, such as the text of a {@link Run}.
     *
     * @param text
     *         The text to fit.
     * @param width
     *         The maximum width of the text once it is escaped.
     *
     * @return The text, cut to fit within the supplied width once it is
     * escaped, ending with an ellipsis if it was cut.
     */
    static String fitUnescaped(final String text, final int width) {

        final int available = Block.width(width);

        if (Escaper.escapedLength(text, available) <= available) {
            return text;
        }

        // The text is cut where its escaped form is cut, so that it is shown
        // the same way once it is escaped
        final String kept = beforeEnding(Escaper.escapeStart(text, available), available, ELLIPSIS);

        return text.substring(0, Escaper.unescapedLength(kept, 0, kept.length())) + ELLIPSIS;
    }
}
