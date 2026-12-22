package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.util.Cuts;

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

        int space = lastIndexOf(text, ' ', limit, start);

        while (space > start && isEllipsisAt(text, space + 1)) {
            space = lastIndexOf(text, ' ', space - 1, start);
        }

        final int semicolon = lastIndexOf(text, ';', limit - 1, start - 1);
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
     * splitting a character or an escape sequence (see {@link Cuts}). If the
     * first character of the line is wider than the line by itself, the line
     * holds that whole character, which makes it wider than the limit.
     *
     * @param text
     *         The escaped text, which holds at least one {@code char} past the
     *         limit, or the whole text.
     * @param start
     *         The start of the line.
     * @param limit
     *         The furthest end of the line.
     *
     * @return The end of the line.
     */
    static int cut(final String text, final int start, final int limit) {

        final Cuts cuts = Cuts.of(text);
        final int end = cuts.atOrBefore(start, limit);

        return end > start ? end : cuts.after(start);
    }

    /**
     * Finds the last position of the supplied character at or before the
     * supplied position and after the supplied floor.
     *
     * @param text
     *         The text to search.
     * @param character
     *         The character to find.
     * @param from
     *         The position at which to start searching backwards.
     * @param floor
     *         The position before the earliest position searched.
     *
     * @return The last position of the character, or {@code -1} if there is
     * none.
     */
    private static int lastIndexOf(final String text, final char character, final int from, final int floor) {

        // Only the line is searched, rather than all of the text before it, so
        // that text without breaks is not searched again for every line
        
        final int startingPosition = Math.min(from, text.length() - 1);

        for (int position = startingPosition; position > floor; position--) {
            if (text.charAt(position) == character) {
                return position;
            }
        }

        return -1;
    }

    private static boolean isEllipsisAt(final String text, final int position) {
        return text.startsWith(ELLIPSIS, position);
    }
}
