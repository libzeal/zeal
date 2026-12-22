package io.github.libzeal.zeal.logic.util;

/**
 * Escapes control characters in text, so that the text stays on a single line
 * when it is shown.
 *
 * @author Justin Albano
 */
public final class Escaper {

    private static final char[] ESCAPED = {'\r', '\n', '\t'};
    private static final int SEARCHED_LENGTH = 64;

    private Escaper() {
    }

    /**
     * Escapes the carriage returns, newlines, and tabs in the supplied text
     * (e.g., a newline becomes {@code \n}), so that the text stays on a single
     * line. Escaping is idempotent: escaping text that is already escaped
     * leaves it unchanged.
     *
     * @param text
     *         The text to escape.
     *
     * @return The escaped text.
     */
    public static String escape(final String text) {

        final int length = text.length();
        final int first = nextEscaped(text, 0, length);

        // Most text has nothing to escape, so it is returned as is
        if (first == length) {
            return text;
        }

        final StringBuilder escaped = new StringBuilder(length + 8).append(text, 0, first);

        for (int i = first; i < length; i++) {

            final char character = text.charAt(i);

            switch (character) {
                case '\r' -> escaped.append("\\r");
                case '\n' -> escaped.append("\\n");
                case '\t' -> escaped.append("\\t");
                default -> escaped.append(character);
            }
        }

        return escaped.toString();
    }

    /**
     * Counts the characters of the supplied text once it is escaped, stopping
     * once the count exceeds the supplied limit.
     *
     * @param text
     *         The text.
     * @param limit
     *         The count after which counting stops.
     *
     * @return The number of characters of the escaped text, or a number greater
     * than the supplied limit if the escaped text is longer than the limit.
     */
    public static int escapedLength(final String text, final int limit) {

        // Each escaped character adds one to the length of the text, so only
        // the escaped characters are counted, which are rare and quick to find
        int length = text.length();
        int next = nextEscaped(text, 0, text.length());

        while (next < text.length() && length <= limit) {
            length++;
            next = nextEscaped(text, next + 1, text.length());
        }

        return length;
    }

    /**
     * Escapes only the start of the supplied text, as far as is needed to hold
     * more than the supplied number of escaped characters (see
     * {@link #escape(String)}). This avoids escaping all of a long text when
     * only its start is shown, such as text that is cut or wrapped onto a
     * limited number of lines.
     * <p>
     * The start is escaped one whole character at a time, so an escape sequence
     * is never split: if the character at the supplied length escapes to two
     * characters, both are included. For example:
     * <pre>{@code
     * String start = Escaper.escapeStart("Frodo\nSam\nMerry", 8);
     *
     * // start is "Frodo\\nSa", which is 9 characters long: the newline
     * // escapes to two characters, and one more character follows the 8th
     * }</pre>
     * The returned text is longer than the supplied length unless it is all of
     * the text, so a result that is no longer than the supplied length is
     * always all of the text, escaped. A result that is longer may also be all
     * of the text, if the text is only slightly longer than the supplied length
     * once escaped; use {@link #escapedLength(String, int)} to find the length
     * of the whole escaped text.
     *
     * @param text
     *         The text.
     * @param length
     *         The number of escaped characters needed. If the supplied length
     *         is less than 0, nothing is escaped and empty text is returned.
     *
     * @return The escaped start of the text, which is longer than the supplied
     * length, or all of the text, escaped, if it is not longer than the
     * supplied length once escaped.
     */
    public static String escapeStart(final String text, final int length) {

        // Each character escapes to at most two, so short text is escaped
        // whole without counting first
        if (text.length() <= length / 2) {
            return escape(text);
        }

        int escapedLength = 0;
        int end = 0;

        while (end < text.length() && escapedLength <= length) {
            escapedLength += isEscaped(text.charAt(end)) ? 2 : 1;
            end++;
        }

        return escape(end == text.length() ? text : text.substring(0, end));
    }

    /**
     * Finds the next character of the supplied text that is escaped (a carriage
     * return, newline, or tab), within the supplied range.
     * <p>
     * For a long range, each escaped character is searched for separately with
     * {@link String#indexOf(int, int, int)}, which is vectorized and so faster
     * than checking every character. Each search ends at the earliest escaped
     * character found so far, since only the first one is needed. For a short
     * range (fewer than {@code SEARCHED_LENGTH} characters), checking every
     * character is faster, since it avoids starting several searches.
     *
     * @param text
     *         The text to search.
     * @param from
     *         The index at which the search starts, inclusive.
     * @param end
     *         The index at which the search ends, exclusive.
     *
     * @return The index of the next escaped character, or the supplied end if
     * there is no escaped character in the range.
     */
    private static int nextEscaped(final String text, final int from, final int end) {

        if (end - from < SEARCHED_LENGTH) {

            int next = from;

            while (next < end && !isEscaped(text.charAt(next))) {
                next++;
            }

            return next;
        }

        int next = end;

        for (final char character : ESCAPED) {

            final int index = text.indexOf(character, from, next);

            if (index >= 0) {
                next = index;
            }
        }

        return next;
    }

    private static boolean isEscaped(final char character) {
        return character == '\r' || character == '\n' || character == '\t';
    }
}
