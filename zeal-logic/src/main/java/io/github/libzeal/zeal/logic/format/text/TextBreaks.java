package io.github.libzeal.zeal.logic.format.text;

/**
 * The rules for where escaped text can break across lines, which are shared by
 * everything that wraps text, such as plain text and the items of a list that
 * are too wide for a line.
 * <p>
 * Text can break at a run of spaces, which is dropped at the break, unless the
 * space is followed by an ellipsis, so that the ellipsis stays with the text it
 * follows. Text can also break just after a semicolon. Text that cannot break
 * within a line is cut, without splitting a character or an escape sequence.
 *
 * @author Justin Albano
 */
final class TextBreaks {

    private static final String ELLIPSIS = TextLayout.ELLIPSIS;

    private TextBreaks() {
    }

    /**
     * Finds the last place, after the supplied start and no later than the
     * supplied limit, at which the supplied text can break.
     *
     * @param text
     *         The escaped text.
     * @param start
     *         The start of the line.
     * @param limit
     *         The furthest end of the line.
     *
     * @return The position of the break, which is the start of a run of spaces
     * or just after a semicolon; or -1 if the text cannot break between the
     * supplied positions.
     */
    static int lastBreak(final String text, final int start, final int limit) {

        int space = text.lastIndexOf(' ', limit);

        while (space > start && isEllipsisAt(text, space + 1)) {
            space = text.lastIndexOf(' ', space - 1);
        }

        final int semicolon = text.lastIndexOf(';', limit - 1);
        int lastBreak = Math.max(space > start ? space : -1, semicolon >= start ? semicolon + 1 : -1);

        if (lastBreak <= start) {
            return -1;
        }

        // The line breaks before the whole run of spaces, which is dropped
        while (lastBreak - 1 > start && text.charAt(lastBreak - 1) == ' ') {
            lastBreak--;
        }

        return lastBreak;
    }

    /**
     * Finds the end of the run of spaces at the supplied position.
     *
     * @param text
     *         The escaped text.
     * @param position
     *         The position of the run.
     * @param end
     *         The position at which the run ends at the latest.
     *
     * @return The end of the run, which is the supplied position if there is no
     * space there.
     */
    static int spacesEnd(final String text, final int position, final int end) {

        int spacesEnd = position;

        while (spacesEnd < end && text.charAt(spacesEnd) == ' ') {
            spacesEnd++;
        }

        return spacesEnd;
    }

    /**
     * Finds where to cut text that cannot break within a line, without
     * splitting a character (a surrogate pair) or an escape sequence.
     *
     * @param text
     *         The escaped text.
     * @param start
     *         The start of the line.
     * @param limit
     *         The furthest end of the line.
     *
     * @return The end of the line.
     */
    static int cut(final String text, final int start, final int limit) {

        final char last = text.charAt(limit - 1);

        return limit - start > 1 && (Character.isHighSurrogate(last) || last == '\\') ? limit - 1 : limit;
    }

    private static boolean isEllipsisAt(final String text, final int position) {
        return text.startsWith(ELLIPSIS, position);
    }
}
