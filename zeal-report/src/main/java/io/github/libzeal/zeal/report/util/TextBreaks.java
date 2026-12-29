package io.github.libzeal.zeal.report.util;

import io.github.libzeal.zeal.logic.describe.Cuts;

import java.util.function.IntPredicate;

/**
 * The rules for where escaped text can break across lines, which are shared by
 * everything that wraps text, such as plain text and the items of a list that
 * are too wide for a line.
 * <p>
 * Text can break at a run of spaces, which is dropped at the break, unless the
 * space is followed by an ellipsis, so that the ellipsis stays with the text it
 * follows. Text can also break just after a semicolon. Text that cannot break
 * within a line is cut, without splitting a character (see {@link Cuts}) or an
 * escape sequence (see {@link Escaper}).
 *
 * @author Justin Albano
 */
public final class TextBreaks {

    private static final String ELLIPSIS = Truncation.ELLIPSIS;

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
    public static int lastBreak(final String text, final int start, final int limit) {

        // A space or semicolon that joins with the character after it, such as
        // a combining accent, is part of that character, so the line does not
        // break there
        final Cuts.Cursor characters = Cuts.cursor(text, start);
        int space = lastIndexOf(text, ' ', limit, start);

        while (space > start && (isEllipsisAt(text, space + 1) || !characters.isAllowed(space + 1))) {
            space = lastIndexOf(text, ' ', space - 1, start);
        }

        // A semicolon before the space breaks no later than the space, so only
        // the semicolons after it are searched
        final int semicolonFloor = space > start ? space - 1 : start - 1;
        int semicolon = lastIndexOf(text, ';', limit - 1, semicolonFloor);

        while (semicolon > semicolonFloor && !characters.isAllowed(semicolon + 1)) {
            semicolon = lastIndexOf(text, ';', semicolon - 1, semicolonFloor);
        }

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
     * Finds where to end a line of the supplied escaped text that cannot break
     * within the line, without splitting a character or an escape sequence. If
     * the first character of the line is wider than the line by itself, such as
     * an escape sequence on a very narrow line, the line holds that whole
     * character, which makes it end past the limit.
     *
     * @param escaped
     *         The escaped text, which holds at least one {@code char} past the
     *         limit, or the whole text.
     * @param start
     *         The start of the line.
     * @param limit
     *         The furthest end of the line.
     *
     * @return The end of the line.
     */
    public static int lineEnd(final String escaped, final int start, final int limit) {

        final IntPredicate isAllowed = isAllowed(escaped, start, limit);
        final int length = escaped.length();
        final int end = Cuts.atOrBefore(isAllowed, start, Math.min(limit, length));

        if (end > start) {
            return end;
        }

        int position = start + 1;

        while (position < length && !isAllowed.test(position)) {
            position++;
        }

        return Math.min(position, length);
    }

    /**
     * Cuts the supplied escaped text to at most its first {@code end}
     * {@code char}s, without splitting a character or an escape sequence. For
     * example, cutting {@code Sam\nGamgee} at {@code 4} gives {@code Sam}
     * rather than {@code Sam\}.
     *
     * @param escaped
     *         The escaped text.
     * @param end
     *         The most {@code char}s to keep.
     *
     * @return The start of the escaped text, which is empty if its first
     * character is longer than {@code end}.
     */
    public static String cut(final String escaped, final int end) {
        return escaped.substring(0, cutEnd(escaped, 0, end));
    }

    /**
     * Finds the furthest position of the supplied escaped text after the
     * supplied start, and no further than the supplied end, at which the text
     * can be cut without splitting a character or an escape sequence.
     *
     * @param escaped
     *         The escaped text.
     * @param start
     *         The position after which to cut, which must not be inside a
     *         character or an escape sequence.
     * @param end
     *         The furthest position at which to cut.
     *
     * @return The position at which to cut, which is the supplied start if the
     * first character after it ends past the supplied end.
     */
    public static int cutEnd(final String escaped, final int start, final int end) {

        final int last = Math.clamp(end, start, escaped.length());

        return Cuts.atOrBefore(isAllowed(escaped, start, last), start, last);
    }

    /**
     * Creates a check of whether the supplied escaped text can be cut at a
     * position, which is neither inside a character (see {@link Cuts}) nor
     * inside an escape sequence (see {@link Escaper}), for a check that is
     * mostly made at positions up to the supplied end, such as the end of a
     * line. Positions past the end can still be checked, but more slowly.
     *
     * @param escaped
     *         The escaped text.
     * @param start
     *         The position from which positions are checked, which must be a
     *         position at which the text can be cut, such as the start of a
     *         line.
     * @param end
     *         The last position that is mostly checked.
     *
     * @return The check.
     */
    private static IntPredicate isAllowed(final String escaped, final int start, final int end) {

        // Every escape sequence starts with a backslash, so a position cannot
        // be inside one if there is no backslash before it. Only the text up
        // to the end is searched, so that the rest of the text is not
        // searched again for every line.
        final Cuts.Cursor characters = Cuts.cursor(escaped, start);
        final int searchEnd = Math.clamp(end, start, escaped.length());

        if (escaped.indexOf('\\', start, searchEnd) < 0) {
            return position -> (position <= searchEnd || !Escaper.isWithinEscape(escaped, start, position))
                    && characters.isAllowed(position);
        }

        return position -> !Escaper.isWithinEscape(escaped, start, position) && characters.isAllowed(position);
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
    public static int spacesEnd(final CharSequence text, final int position, final int end) {

        // A space that joins with the character after it, such as a combining
        // accent, is part of that character, so it is kept
        final Cuts.Cursor characters = Cuts.cursor(text, position);
        int spacesEnd = position;

        while (spacesEnd < end && text.charAt(spacesEnd) == ' ' && characters.isAllowed(spacesEnd + 1)) {
            spacesEnd++;
        }

        return spacesEnd;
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
