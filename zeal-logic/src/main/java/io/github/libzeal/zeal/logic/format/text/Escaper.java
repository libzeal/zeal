package io.github.libzeal.zeal.logic.format.text;

/**
 * Escapes text the way a Java string literal does, so that the text stays on a
 * single line when it is shown, and so that text that looks the same is the
 * same. For example, the text {@code C:\new}, followed by a newline, is shown
 * as {@code C:\\new\n}. The following are escaped:
 * <ul>
 *     <li>A backslash, as {@code \\}, so that a backslash in the text is never
 *     mistaken for the start of an escape sequence.</li>
 *     <li>A newline, carriage return, tab, backspace, and form feed, as
 *     {@code \n}, {@code \r}, {@code \t}, {@code \b}, and {@code \f}.</li>
 *     <li>Every other control character, as {@code \}{@code uXXXX}.</li>
 *     <li>Characters that are invisible or look like a space, as
 *     {@code \}{@code uXXXX}: the no-break space, the zero-width space, the
 *     byte order mark, the line and paragraph separators, and the
 *     bidirectional controls, which can make text read in an order other than
 *     the order of its characters.</li>
 * </ul>
 * The zero-width joiner is not escaped, since it joins emoji into a single
 * emoji, such as a family. Double quotes are not escaped either.
 * <p>
 * Escaped text is unambiguous: each backslash starts an escape sequence, which
 * is either two characters long or, for {@code \}{@code uXXXX}, six.
 *
 * @author Justin Albano
 */
final class Escaper {

    private static final char[] HEX_DIGITS = "0123456789ABCDEF".toCharArray();
    private static final int UNICODE_ESCAPE_LENGTH = 6;
    private static final char LAST_INVISIBLE = 0x2069;
    private static final boolean[] IS_ESCAPED = escapedUpToLastInvisible();

    private Escaper() {
    }

    /**
     * Escapes the supplied text.
     *
     * @param text
     *         The text to escape.
     *
     * @return The escaped text.
     */
    static String escape(final String text) {

        final int length = text.length();
        int first = 0;

        while (first < length && !isEscaped(text.charAt(first))) {
            first++;
        }

        // Most text has nothing to escape, so it is returned as is
        if (first == length) {
            return text;
        }

        final StringBuilder escaped = new StringBuilder(length + 8).append(text, 0, first);

        for (int i = first; i < length; i++) {
            append(escaped, text.charAt(i));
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
    static int escapedLength(final String text, final int limit) {

        int length = 0;

        for (int i = 0; i < text.length() && length <= limit; i++) {
            length += escapedLength(text.charAt(i));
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
     * is never split: if the character at the supplied length escapes to
     * several characters, all of them are included. For example:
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
    static String escapeStart(final String text, final int length) {

        // Each character escapes to at most six, so short text is escaped whole
        // without counting first
        if (text.length() <= length / UNICODE_ESCAPE_LENGTH) {
            return escape(text);
        }

        int escapedLength = 0;
        int end = 0;

        while (end < text.length() && escapedLength <= length) {
            escapedLength += escapedLength(text.charAt(end));
            end++;
        }

        return escape(end == text.length() ? text : text.substring(0, end));
    }

    /**
     * Counts the characters of the supplied escaped text, up to the supplied
     * end, as they were before the text was escaped. Each escape sequence
     * counts as the single character that it stands for. For example, the
     * escaped text {@code Sam\nGamgee} counts as 10 characters.
     *
     * @param escaped
     *         The escaped text.
     * @param end
     *         The position in the escaped text at which counting stops, which
     *         must not be inside an escape sequence.
     *
     * @return The number of characters before the text was escaped.
     */
    static int unescapedLength(final String escaped, final int end) {

        int count = 0;
        int position = 0;

        while (position < end) {
            position += escaped.charAt(position) == '\\' ? sequenceLength(escaped, position) : 1;
            count++;
        }

        return count;
    }

    /**
     * Checks if the supplied position is inside an escape sequence of the
     * supplied escaped text, such as between the backslash and the {@code n} of
     * {@code \n}.
     *
     * @param escaped
     *         The escaped text.
     * @param start
     *         A position before the supplied position that is not inside an
     *         escape sequence, such as the start of a line, from which escape
     *         sequences are found.
     * @param position
     *         The position, which may be at or past the end of the text, where
     *         it is never inside an escape sequence.
     *
     * @return True if the position is inside an escape sequence; false
     * otherwise.
     */
    static boolean isWithinEscape(final String escaped, final int start, final int position) {

        if (position >= escaped.length()) {
            return false;
        }

        // An escape sequence is at most six characters long, so only a
        // backslash shortly before the position can start one that the
        // position is inside of. A backslash only starts an escape sequence if
        // an even number of backslashes come right before it, since each pair
        // of backslashes is an escaped backslash.
        final int earliest = Math.max(start, position - UNICODE_ESCAPE_LENGTH + 1);

        for (int candidate = position - 1; candidate >= earliest; candidate--) {
            if (escaped.charAt(candidate) == '\\' && isEscapeStart(escaped, start, candidate)) {
                return candidate + sequenceLength(escaped, candidate) > position;
            }
        }

        return false;
    }

    /**
     * Checks if the supplied text is escaped: every character that is escaped
     * is part of an escape sequence, and every backslash starts a whole escape
     * sequence.
     *
     * @param text
     *         The text.
     *
     * @return True if the text is escaped; false otherwise.
     */
    static boolean isEscaped(final String text) {

        int position = 0;

        while (position < text.length()) {

            final char character = text.charAt(position);

            if (character == '\\') {

                if (!isSequenceAt(text, position)) {
                    return false;
                }

                position += sequenceLength(text, position);
            }
            else if (isEscaped(character)) {
                return false;
            }
            else {
                position++;
            }
        }

        return true;
    }

    private static boolean isEscapeStart(final String escaped, final int start, final int backslash) {

        int preceding = 0;

        while (backslash - preceding - 1 >= start && escaped.charAt(backslash - preceding - 1) == '\\') {
            preceding++;
        }

        return preceding % 2 == 0;
    }

    private static boolean isSequenceAt(final String text, final int backslash) {

        if (backslash + 1 >= text.length()) {
            return false;
        }

        return switch (text.charAt(backslash + 1)) {
            case '\\', 'n', 'r', 't', 'b', 'f' -> true;
            case 'u' -> backslash + UNICODE_ESCAPE_LENGTH <= text.length()
                    && isHexDigits(text, backslash + 2, backslash + UNICODE_ESCAPE_LENGTH);
            default -> false;
        };
    }

    private static boolean isHexDigits(final String text, final int start, final int end) {

        for (int i = start; i < end; i++) {
            if (Character.digit(text.charAt(i), 16) < 0) {
                return false;
            }
        }

        return true;
    }

    private static int sequenceLength(final String escaped, final int backslash) {
        return backslash + 1 < escaped.length() && escaped.charAt(backslash + 1) == 'u' ? UNICODE_ESCAPE_LENGTH : 2;
    }

    private static void append(final StringBuilder escaped, final char character) {
        switch (character) {
            case '\\' -> escaped.append("\\\\");
            case '\n' -> escaped.append("\\n");
            case '\r' -> escaped.append("\\r");
            case '\t' -> escaped.append("\\t");
            case '\b' -> escaped.append("\\b");
            case '\f' -> escaped.append("\\f");
            default -> {
                if (isEscaped(character)) {
                    escaped.append("\\u")
                            .append(HEX_DIGITS[character >> 12 & 0xF])
                            .append(HEX_DIGITS[character >> 8 & 0xF])
                            .append(HEX_DIGITS[character >> 4 & 0xF])
                            .append(HEX_DIGITS[character & 0xF]);
                }
                else {
                    escaped.append(character);
                }
            }
        }
    }

    private static int escapedLength(final char character) {

        if (!isEscaped(character)) {
            return 1;
        }

        return switch (character) {
            case '\\', '\n', '\r', '\t', '\b', '\f' -> 2;
            default -> UNICODE_ESCAPE_LENGTH;
        };
    }

    private static boolean isEscaped(final char character) {

        // Escaped characters are looked up, apart from the byte order mark,
        // which is far past the others
        return character <= LAST_INVISIBLE ? IS_ESCAPED[character] : character == 0xFEFF;
    }

    private static boolean[] escapedUpToLastInvisible() {

        final boolean[] escaped = new boolean[LAST_INVISIBLE + 1];

        for (char character = 0; character <= LAST_INVISIBLE; character++) {
            escaped[character] = isEscapedCharacter(character);
        }

        return escaped;
    }

    private static boolean isEscapedCharacter(final char character) {

        // The backslash, the controls and the no-break space just after them,
        // and the invisible characters (zero-width space, direction marks,
        // line and paragraph separators, and direction embeddings, overrides
        // and isolates)
        return character == '\\'
                || character < 0x20
                || (character >= 0x7F && character <= 0xA0)
                || character == 0x200B
                || character == 0x200E || character == 0x200F
                || (character >= 0x2028 && character <= 0x202E)
                || (character >= 0x2066 && character <= LAST_INVISIBLE);
    }
}
