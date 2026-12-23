package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.util.Truncation;

import java.util.ArrayList;
import java.util.List;

/**
 * A utility class that fits text onto a single line (such as a name in the
 * evaluation tree) by escaping and cutting it, joins the names along a cause
 * trace, and creates the captions that count what was left out. Text that is
 * wrapped onto multiple lines is laid out by {@link Flow}.
 *
 * @author Justin Albano
 */
final class TextLayout {

    static final String ELLIPSIS = Truncation.ELLIPSIS;

    private TextLayout() {
    }

    // ---- Single lines -------------------------------------------------------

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

    // ---- Cause traces -------------------------------------------------------

    /**
     * Joins the names along a cause trace with the supplied separator, so that
     * the trace can be wrapped. Each name is fitted within the supplied name
     * width, so that only abnormally long names are cut. A trace with more than
     * the supplied maximum number of names keeps the supplied number of names
     * at each end and counts the names left out between them, such as:
     * <pre>{@code
     * a -> b -> ... (+26) -> y -> z
     * }</pre>
     * The end of the trace (the root cause) is always kept.
     *
     * @param names
     *         The names along the trace, in order.
     * @param separator
     *         The separator placed between the names.
     * @param nameWidth
     *         The maximum width of each name.
     * @param maximumNames
     *         The maximum number of names shown before the middle of the trace
     *         is left out.
     * @param namesPerEnd
     *         The number of names to keep at each end of a long trace.
     *
     * @return The joined trace.
     */
    static String joinTrace(
            final List<String> names,
            final String separator,
            final int nameWidth,
            final int maximumNames,
            final int namesPerEnd
    ) {
        final List<String> fitted = names.stream()
                .map(name -> fitUnescaped(name, nameWidth))
                .toList();
        final List<String> kept = fitted.size() > maximumNames ? withoutMiddle(fitted, namesPerEnd) : fitted;

        return String.join(separator, kept);
    }

    /**
     * Fits the supplied text within the supplied width once it is escaped, as
     * {@link #fit(String, int)} does, but without escaping it, for text that is
     * escaped later, such as a name along a cause trace, which is escaped when
     * the trace is wrapped.
     *
     * @param text
     *         The text to fit.
     * @param width
     *         The maximum width of the text once it is escaped.
     *
     * @return The text, cut to fit within the supplied width once it is
     * escaped, ending with an ellipsis if it was cut.
     */
    private static String fitUnescaped(final String text, final int width) {

        final int available = Block.width(width);

        if (Escaper.escapedLength(text, available) <= available) {
            return text;
        }

        // The text is cut where its escaped form is cut, so that it is shown
        // the same way once it is escaped
        final String kept = beforeEnding(Escaper.escapeStart(text, available), available, ELLIPSIS);

        return text.substring(0, Escaper.unescapedLength(kept, 0, kept.length())) + ELLIPSIS;
    }

    /**
     * Removes the middle of the supplied names, keeping the start of the trace
     * (where the evaluation began) and the end (the root cause), and counting
     * the names left out between them.
     *
     * @param names
     *         The names along the trace, in order.
     * @param namesPerEnd
     *         The number of names to keep at each end.
     *
     * @return The names at each end, with a single entry in between counting
     * the names left out.
     */
    private static List<String> withoutMiddle(final List<String> names, final int namesPerEnd) {

        final List<String> kept = new ArrayList<>(names.subList(0, namesPerEnd));

        kept.add(ELLIPSIS + " " + caption(names.size() - 2 * namesPerEnd));
        kept.addAll(names.subList(names.size() - namesPerEnd, names.size()));

        return kept;
    }

    // ---- Captions -----------------------------------------------------------

    /**
     * Creates a caption counting what was left out, without a label, such as
     * {@code (+6)}.
     *
     * @param count
     *         The number of items left out.
     *
     * @return The caption.
     */
    static String caption(final int count) {
        return "(+" + count + ")";
    }

    /**
     * Creates a caption counting what was left out, with a singular or plural
     * label depending on the count, such as {@code (+1 character)} or
     * {@code (+240 characters)}.
     *
     * @param count
     *         The number of items left out.
     * @param singular
     *         The label used when the count is one.
     * @param plural
     *         The label used for any other count.
     *
     * @return The caption.
     */
    static String caption(final int count, final String singular, final String plural) {

        final String label = count == 1 ? singular : plural;

        return Truncation.caption(count, label);
    }
}
