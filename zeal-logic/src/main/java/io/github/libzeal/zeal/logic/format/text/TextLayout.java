package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.util.Truncation;

import java.util.ArrayList;
import java.util.List;

// TODO Review generated documentation
/**
 * A utility class that fits text within a width, by escaping, cutting, and
 * wrapping it. Text is fitted either onto a single line (such as a name in the
 * evaluation tree) or onto multiple lines (such as an expected or actual
 * value), with captions counting what was left out (if any).
 *
 * @author Justin Albano
 */
final class TextLayout {

    static final String ELLIPSIS = Truncation.ELLIPSIS;

    private TextLayout() {
    }

    /**
     * The result of wrapping text onto multiple lines.
     *
     * @param lines
     *         The wrapped lines. If the text was truncated, the last line ends
     *         with an ellipsis.
     * @param hiddenCharacters
     *         The number of characters that were left out because the text did
     *         not fit within the maximum number of lines.
     */
    record Wrapped(List<String> lines, int hiddenCharacters) {

        /**
         * Creates the result of wrapping text.
         *
         * @param lines
         *         The wrapped lines. If the text was truncated, the last line
         *         ends with an ellipsis.
         * @param hiddenCharacters
         *         The number of characters that were left out because the text
         *         did not fit within the maximum number of lines.
         *
         * @throws NullPointerException
         *         The supplied lines are {@code null} or contain a {@code null}
         *         line.
         */
        Wrapped {
            lines = List.copyOf(lines);
        }

        /**
         * Checks if the text was truncated (whether any characters were left
         * out because the text did not fit within the maximum number of
         * lines).
         *
         * @return True if the text was truncated; false otherwise.
         */
        boolean isTruncated() {
            return hiddenCharacters > 0;
        }

        /**
         * Obtains the lines with the supplied lead. The first line follows the
         * lead, and each later line is indented by the lead's width, so that
         * every line starts in the same column. If the text was truncated, a
         * caption counting the hidden characters is added in the same column.
         * For example, with the lead {@code "Expected : "}:
         * <pre>{@code
         * Expected : the first line of the value
         *            the second line of the value...
         *            (+240 characters)
         * }</pre>
         *
         * @param lead
         *         The text that precedes the first line, such as a key.
         *
         * @return The lines with the supplied lead.
         */
        List<String> linesWithLead(final String lead) {

            final String indent = " ".repeat(lead.length());
            final List<String> led = new ArrayList<>(lines.size() + 1);

            led.add(lead + lines.getFirst());

            for (final String line : lines.subList(1, lines.size())) {
                led.add(indent + line);
            }

            if (isTruncated()) {
                led.add(indent + caption(hiddenCharacters, "character", "characters"));
            }

            return led;
        }
    }

    /**
     * Escapes the carriage returns, newlines, and tabs in the supplied text
     * (e.g., a newline becomes {@code \n}), so that the text stays on a single
     * line.
     *
     * @param text
     *         The text to escape.
     *
     * @return The escaped text.
     */
    static String escape(final String text) {
        return text.replace("\r", "\\r")
                .replace("\n", "\\n")
                .replace("\t", "\\t");
    }

    // ---- Single lines -------------------------------------------------------

    // TODO Review generated documentation
    /**
     * Fits a name or line within the supplied width, escaping it and cutting it
     * at the end if it is too long. The ellipsis always marks where text was
     * left out, and any spaces before it are removed, so that the ellipsis is
     * never separated from the text it follows. Brackets are not closed, since
     * closing them could make a cut name look whole. For example, fitting
     * within a width of {@code 20}:
     * <pre>{@code
     * isEqualTo[Order[id=2, status=OPEN]]  ->  isEqualTo[Order[i...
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
    static String fit(final String text, final int width) {

        final String escaped = escape(text);

        if (escaped.length() <= width) {
            return escaped;
        }

        return cut(escaped, width - ELLIPSIS.length()).stripTrailing() + ELLIPSIS;
    }

    /**
     * Cuts the supplied text to its first {@code end} characters, without
     * splitting a character in two. If the last character kept would be the
     * first half of a pair that belongs together, the text is cut one character
     * earlier, so that the whole pair is left out:
     * <ul>
     *     <li>A surrogate pair: the two {@code char}s that represent a single
     *     character such as an emoji. For example, cutting
     *     {@code "ab[emoji]cd"} at {@code 3} gives {@code "ab"} rather than
     *     {@code "ab"} followed by half of the emoji.</li>
     *     <li>An escape sequence: the two {@code char}s represent an escape
     *     sequence, such {@code \n} in escaped text. For example, cutting
     *     {@code "a\nb"} at {@code 2} gives {@code "a"} rather than
     *     {@code "a\"}.</li>
     * </ul>
     * At least one character is always kept, so that wrapping always makes
     * progress.
     *
     * @param text
     *         The text to cut.
     * @param end
     *         The number of {@code char}s to keep, if no pair would be split.
     *
     * @return The start of the supplied text, with {@code end} or
     * {@code end - 1} {@code char}s.
     */
    static String cut(final String text, final int end) {

        int safeEnd = end;

        if (safeEnd > 1 && (Character.isHighSurrogate(text.charAt(safeEnd - 1)) || text.charAt(safeEnd - 1) == '\\')) {
            safeEnd--;
        }

        return text.substring(0, safeEnd);
    }

    // ---- Multiple lines -----------------------------------------------------

    /**
     * Escapes the supplied text and wraps it onto lines of up to the supplied
     * width, breaking at spaces and semicolons where possible, so that words
     * are not split. If the text needs more than the maximum number of lines,
     * the last line ends with an ellipsis and the characters that were left out
     * are counted.
     *
     * @param text
     *         The text to wrap.
     * @param width
     *         The maximum width of each line.
     * @param maxLines
     *         The maximum number of lines.
     *
     * @return The wrapped text. Empty text is wrapped onto a single, empty
     * line.
     *
     * @see Wrapped#hiddenCharacters()
     */
    static Wrapped wrap(final String text, final int width, final int maxLines) {

        final String escaped = escape(text);
        final List<String> lines = new ArrayList<>();
        int start = 0;

        while (start < escaped.length() && lines.size() < maxLines) {

            final int end = lineEnd(escaped, start, width);

            lines.add(escaped.substring(start, end));
            start = skipBreakingSpace(escaped, end);
        }

        if (lines.isEmpty()) {
            lines.add("");
        }

        int hidden = escaped.length() - start;

        if (hidden > 0) {

            // The last shown line ends with an ellipsis, which must also fit
            // within the width
            final String last = lines.getLast();
            final String shortened = cut(last, Math.min(last.length(), width - ELLIPSIS.length())).stripTrailing();

            hidden += last.length() - shortened.length();
            lines.set(lines.size() - 1, shortened + ELLIPSIS);
        }

        return new Wrapped(lines, hidden);
    }

    // TODO Review generated documentation
    /**
     * Finds the end of the line that starts at the supplied index. The line
     * breaks at the last space or semicolon that fits, so that words are not
     * split, falling back to breaking at the width. A line never breaks at a
     * space that is followed by an ellipsis, so that the ellipsis stays with
     * the text it follows.
     *
     * @param text
     *         The text being wrapped.
     * @param start
     *         The index at which the line starts.
     * @param width
     *         The maximum width of the line.
     *
     * @return The index at which the line ends (exclusive).
     */
    private static int lineEnd(final String text, final int start, final int width) {

        final int limit = start + width;

        if (text.length() <= limit) {
            return text.length();
        }

        int space = text.lastIndexOf(' ', limit);

        // Breaking before an ellipsis would leave it alone at the start of the
        // next line, apart from the text it follows
        while (space > start && text.startsWith(ELLIPSIS, space + 1)) {
            space = text.lastIndexOf(' ', space - 1);
        }

        final int semicolon = text.lastIndexOf(';', limit - 1);
        final int end = Math.max(
                space > start ? space : -1,
                semicolon >= start ? semicolon + 1 : -1
        );

        return end > start ? end : start + cut(text.substring(start, limit), width).length();
    }

    private static int skipBreakingSpace(final String text, final int end) {
        return end < text.length() && text.charAt(end) == ' ' ? end + 1 : end;
    }

    // ---- Cause traces -------------------------------------------------------

    // TODO Review generated documentation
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
     * @param maxNames
     *         The maximum number of names shown before the middle of the trace
     *         is left out.
     * @param ends
     *         The number of names to keep at each end of a long trace.
     *
     * @return The joined trace.
     */
    static String joinTrace(
            final List<String> names,
            final String separator,
            final int nameWidth,
            final int maxNames,
            final int ends
    ) {
        final List<String> fitted = names.stream()
                .map(name -> fit(name, nameWidth))
                .toList();
        final List<String> kept = fitted.size() > maxNames ? withoutMiddle(fitted, ends) : fitted;

        return String.join(separator, kept);
    }

    /**
     * Removes the middle of the supplied names, keeping the start of the trace
     * (where the evaluation began) and the end (the root cause), and counting
     * the names left out between them.
     *
     * @param names
     *         The names along the trace, in order.
     * @param ends
     *         The number of names to keep at each end.
     *
     * @return The names at each end, with a single entry in between counting
     * the names left out.
     */
    private static List<String> withoutMiddle(final List<String> names, final int ends) {

        final List<String> kept = new ArrayList<>(names.subList(0, ends));

        kept.add(ELLIPSIS + " " + caption(names.size() - 2 * ends));
        kept.addAll(names.subList(names.size() - ends, names.size()));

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
     * Creates a caption counting what was left out, with the supplied label,
     * such as {@code (+40 more)}.
     *
     * @param count
     *         The number of items left out.
     * @param label
     *         The label that follows the count.
     *
     * @return The caption.
     */
    static String caption(final int count, final String label) {
        return Truncation.caption(count, label);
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

        return caption(count, label);
    }
}
