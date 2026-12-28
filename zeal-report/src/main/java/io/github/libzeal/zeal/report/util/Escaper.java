package io.github.libzeal.zeal.report.util;

/**
 * Escapes text the way a Java string literal does, so that the text stays on a
 * single line when it is shown, and so that text that looks the same is the
 * same. For example, the text {@code C:\new}, followed by a newline, is shown
 * as {@code C:\\new\n}. Every character that is not visible as itself is
 * escaped, along with the backslash:
 * <ul>
 *     <li>A backslash, as {@code \\}, so that a backslash in the text is never
 *     mistaken for the start of an escape sequence.</li>
 *     <li>A newline, carriage return, tab, backspace, and form feed, as
 *     {@code \n}, {@code \r}, {@code \t}, {@code \b}, and {@code \f}.</li>
 *     <li>Every other control character, as {@code \}{@code uXXXX}.</li>
 *     <li>Every character that is shown as nothing: the format characters
 *     (such as the zero-width space, the byte order mark, and the
 *     bidirectional controls, which can make text read in an order other than
 *     the order of its characters) and the characters that Unicode defines as
 *     default ignorable (such as the soft hyphen and the Hangul fillers), as
 *     {@code \}{@code uXXXX}.</li>
 *     <li>Every space other than the plain space, such as the no-break space,
 *     and the line and paragraph separators, as {@code \}{@code uXXXX}. The
 *     ideographic space is not escaped, since it is the space of Chinese,
 *     Japanese, and Korean text.</li>
 *     <li>Half of a surrogate pair without its other half, as
 *     {@code \}{@code uXXXX}, since it is not a character by itself and is
 *     shown as a placeholder (such as {@code ?}), whichever half it is.</li>
 * </ul>
 * A character outside the Basic Multilingual Plane is escaped as both halves
 * of its surrogate pair, as a Java string literal does.
 * <p>
 * Characters that join visible characters into one, or change how the
 * character before them is shown, are not escaped, even though they are not
 * visible by themselves: the zero-width joiner (which joins emoji, such as a
 * family) and non-joiner (which Persian and Indic text need), the variation
 * selectors, the emoji tags (which form flags, such as that of England), and
 * the marks shown along with the digits after them (such as the Arabic number
 * sign). Private-use and unassigned characters are not escaped either, and
 * neither are double quotes.
 * <p>
 * Escaped text is unambiguous: each backslash starts an escape sequence, which
 * is either two characters long or, for {@code \}{@code uXXXX}, six.
 *
 * @author Justin Albano
 */
public final class Escaper {

    private static final char[] HEX_DIGITS = "0123456789ABCDEF".toCharArray();
    private static final int UNICODE_ESCAPE_LENGTH = 6;
    private static final char LAST_IN_TABLE = 0x3164;
    private static final char FIRST_IN_HIGH_TABLE = 0xFE00;
    private static final boolean[] IS_ESCAPED = escaped(0, LAST_IN_TABLE);
    private static final boolean[] IS_ESCAPED_HIGH = escaped(FIRST_IN_HIGH_TABLE, Character.MAX_VALUE);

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
    public static String escape(final String text) {

        // Most text has nothing to escape, so it is returned as is
        final int length = text.length();
        final int first = unescapedEnd(text, 0, length);

        if (first == length) {
            return text;
        }

        final StringBuilder escaped = new StringBuilder(length + 8);

        append(escaped, text, first);

        return escaped.toString();
    }

    /**
     * Escapes the supplied text, appending the escaped text to the supplied
     * builder, rather than creating a string of it.
     *
     * @param escaped
     *         The builder that the escaped text is appended to.
     * @param text
     *         The text to escape.
     */
    public static void escape(final StringBuilder escaped, final String text) {
        append(escaped, text, unescapedEnd(text, 0, text.length()));
    }

    private static void append(final StringBuilder escaped, final String text, final int first) {

        // The text between the characters that are escaped is appended at
        // once, rather than a character at a time
        final int length = text.length();
        int position = first;

        escaped.append(text, 0, first);

        while (position < length) {

            appendEscaped(escaped, text.charAt(position));

            final int end = unescapedEnd(text, position + 1, length);

            escaped.append(text, position + 1, end);
            position = end;
        }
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

        // Only as many characters as are still needed are searched, but a
        // surrogate pair at the end of the search is still taken whole
        long length = 0;
        int position = 0;

        while (position < text.length() && length <= limit) {

            final int searchEnd = (int) Math.min(text.length(), position + (limit - length) + 1);
            final int end = unescapedEnd(text, position, searchEnd);

            length += end - position;
            position = end;

            if (position < searchEnd) {
                length += escapedLengthOf(text.charAt(position));
                position++;
            }
        }

        return (int) Math.min(length, Integer.MAX_VALUE);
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
     * several characters, all of them are included, and a surrogate pair is
     * kept whole. For example:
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

        // Each character escapes to at most six, so short text is escaped whole
        // without counting first. A surrogate pair is read whole, so that its
        // first half is not escaped as if its second half were missing.

        if (text.length() <= length / UNICODE_ESCAPE_LENGTH) {
            return escape(text);
        }

        final int end = escapedEnd(text, length);

        return escape(end == text.length() ? text : text.substring(0, end));
    }

    /**
     * Counts the characters of the supplied escaped text, between the supplied
     * start and end, as they were before the text was escaped. Each escape
     * sequence counts as the single character that it stands for. For example,
     * the escaped text {@code Sam\nGamgee} counts as 10 characters (3 for
     * {@code "Sam"}, 1 for {@code "\n"}, and 6 for {@code "Gamgee"}).
     *
     * @param escaped
     *         The escaped text.
     * @param start
     *         The position in the escaped text at which counting starts, which
     *         must not be inside an escape sequence.
     * @param end
     *         The position in the escaped text at which counting stops, which
     *         must not be inside an escape sequence.
     *
     * @return The number of characters before the text was escaped.
     */
    public static int unescapedLength(final String escaped, final int start, final int end) {

        // Most text holds no escape sequence, which is found at once
        if (escaped.indexOf('\\', start, end) < 0) {
            return end - start;
        }

        int count = 0;
        int position = start;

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
    public static boolean isEscaped(final String text) {

        int position = 0;

        while (position < text.length()) {

            final char character = text.charAt(position);

            if (character == '\\') {

                if (!isSequenceAt(text, position)) {
                    return false;
                }

                position += sequenceLength(text, position);
            }
            else if (isEscapedAt(text, position)) {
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

    /**
     * Finds where the start of the supplied text holds more than the supplied
     * number of escaped characters, counting whole characters, so that an
     * escape sequence or a surrogate pair is never split. This counts as
     * {@link #escapedLength(String, int)} does, but returns where counting
     * stopped.
     */
    public static int escapedEnd(final String text, final int limit) {

        // Only as many characters as are still needed are searched, but a
        // surrogate pair at the end of the search is still taken whole
        long length = 0;
        int position = 0;

        while (position < text.length() && length <= limit) {

            final int searchEnd = (int) Math.min(text.length(), position + (limit - length) + 1);
            final int end = unescapedEnd(text, position, searchEnd);

            length += end - position;
            position = end;

            if (position < searchEnd) {
                length += escapedLengthOf(text.charAt(position));
                position++;
            }
        }

        return position;
    }

    /**
     * Finds the first character from the supplied start that is escaped,
     * searching no further than the supplied end, apart from the second half of
     * a surrogate pair that starts before it. If the character is the first
     * half of a surrogate pair, its second half is escaped too.
     * <p>
     * <strong>Note</strong>: The start must be the start of a character, so a
     * low surrogate at the start is never the second half of a pair.
     *
     * @return The position of the first character that is escaped, or the end
     * of the search if there is none.
     */
    private static int unescapedEnd(final String text, final int start, final int end) {

        // The search stops at a surrogate pair in a plane that holds escaped
        // characters, which is rare, so it is skipped in a separate method if
        // it is not escaped, keeping this method small enough to be inlined
        final int position = candidateEnd(text, start, end);

        if (position < end && Character.isHighSurrogate(text.charAt(position))) {
            return pastUnescapedPairs(text, position, end);
        }

        return position;
    }

    private static int pastUnescapedPairs(final String text, final int start, final int end) {

        int position = start;

        while (position < end && !isEscapedAt(text, position)) {
            position = candidateEnd(text, position + 2, end);
        }

        return position;
    }

    /**
     * Finds the first character from the supplied start that may be escaped, as
     * {@link #unescapedEnd(String, int, int)} does, but also stops at a
     * surrogate pair in a plane that holds escaped characters, whether or not
     * the pair is escaped.
     */
    private static int candidateEnd(final String text, final int start, final int end) {

        // Characters that are never escaped are checked with a single test, so
        // that most text is searched quickly, and any half of a surrogate pair
        // that is not read along with its other half is missing it. The planes
        // that hold escaped characters are checked here rather than through
        // isInEscapedPlane, since that call keeps this search from being
        // inlined, which makes formatting slightly slower.
        int position = start;

        while (position < end) {

            final char character = text.charAt(position);

            if (character <= LAST_IN_TABLE ? !IS_ESCAPED[character] : character < Character.MIN_SURROGATE) {
                position++;
            }
            else if (Character.isHighSurrogate(character)
                    && position + 1 < text.length()
                    && Character.isLowSurrogate(text.charAt(position + 1))
                    && character != 0xD80D
                    && character != 0xD82F
                    && character != 0xD834
                    && (character < 0xDB40 || character > 0xDB43)) {
                position += 2;
            }
            else if (character > Character.MAX_SURROGATE && !isEscaped(character)) {
                position++;
            }
            else {
                break;
            }
        }

        return position;
    }

    private static int escapedLengthOf(final char character) {
        return switch (character) {
            case '\\', '\n', '\r', '\t', '\b', '\f' -> 2;
            default -> UNICODE_ESCAPE_LENGTH;
        };
    }

    private static void appendEscaped(final StringBuilder escaped, final char character) {
        switch (character) {
            case '\\' -> escaped.append("\\\\");
            case '\n' -> escaped.append("\\n");
            case '\r' -> escaped.append("\\r");
            case '\t' -> escaped.append("\\t");
            case '\b' -> escaped.append("\\b");
            case '\f' -> escaped.append("\\f");
            default -> escaped.append("\\u")
                    .append(HEX_DIGITS[character >> 12 & 0xF])
                    .append(HEX_DIGITS[character >> 8 & 0xF])
                    .append(HEX_DIGITS[character >> 4 & 0xF])
                    .append(HEX_DIGITS[character & 0xF]);
        }
    }

    private static boolean isEscapedAt(final String text, final int index) {

        // A half of a surrogate pair is escaped if the other half is missing,
        // or if the character of the pair is escaped
        final char character = text.charAt(index);

        if (!Character.isSurrogate(character)) {
            return isEscaped(character);
        }

        if (Character.isHighSurrogate(character)) {
            return index + 1 >= text.length()
                    || !Character.isLowSurrogate(text.charAt(index + 1))
                    || isEscapedPair(character, text.charAt(index + 1));
        }

        return index == 0
                || !Character.isHighSurrogate(text.charAt(index - 1))
                || isEscapedPair(text.charAt(index - 1), character);
    }

    private static boolean isEscaped(final char character) {

        // Escaped characters are looked up in two tables, since nothing between
        // them is escaped (the surrogates are escaped by whether they are
        // paired, not by this check)
        if (character <= LAST_IN_TABLE) {
            return IS_ESCAPED[character];
        }

        return character >= FIRST_IN_HIGH_TABLE
                && IS_ESCAPED_HIGH[character - FIRST_IN_HIGH_TABLE];
    }

    /**
     * Checks if the character that the supplied surrogate pair stands for is
     * escaped. Only a few first halves start characters that are escaped, so
     * most pairs (such as emoji) are decided by their first half alone.
     */
    private static boolean isEscapedPair(final char high, final char low) {
        return isInEscapedPlane(high) && isEscapedCharacter(Character.toCodePoint(high, low));
    }

    private static boolean isInEscapedPlane(final char high) {
        return high == 0xD80D || high == 0xD82F
                || high == 0xD834 || (high >= 0xDB40 && high <= 0xDB43);
    }

    private static boolean[] escaped(final int first, final int last) {

        final boolean[] escaped = new boolean[last - first + 1];

        for (int character = first; character <= last; character++) {
            escaped[character - first] = isEscapedCharacter(character);
        }

        return escaped;
    }

    /**
     * Checks if the supplied character is escaped: the backslash, and the
     * characters that are not visible as themselves, apart from those that join
     * visible characters into one.
     *
     * @param character
     *         The character (code point).
     *
     * @return True if the character is escaped; false otherwise.
     */
    static boolean isEscapedCharacter(final int character) {

        if (character == '\\') {
            return true;
        }

        // The plain space and the ideographic space (the space of Chinese,
        // Japanese, and Korean text) are shown as they are
        if (character == ' ' || character == 0x3000 || isJoining(character)) {
            return false;
        }

        return switch (Character.getType(character)) {
            case Character.CONTROL, Character.FORMAT, Character.SURROGATE,
                 Character.LINE_SEPARATOR, Character.PARAGRAPH_SEPARATOR,
                 Character.SPACE_SEPARATOR -> true;
            default -> isDefaultIgnorable(character);
        };
    }

    /**
     * Checks if the supplied character joins visible characters into one, or
     * changes how the character before it is shown: the zero-width joiner and
     * non-joiner, the variation selectors (including the Mongolian ones), the
     * emoji tags (which form flags such as that of England), and the marks that
     * are shown along with the digits after them (such as the Arabic number
     * sign).
     */
    private static boolean isJoining(final int character) {

        // Note: an isBetween method is not introduced here because the extra
        // method call may not be inlined or JIT compiled, slowing this path
        // down. Although not as readable, this path is intended to be
        // hyper-performant, and an isBetween method is avoided here. The
        // (character >= lower && character <= upper) can be read as
        // isBetween(character, lower, upper), despite an isBetween method not
        // being used.

        return character == 0x200C || character == 0x200D
                || (character >= 0xFE00 && character <= 0xFE0F)
                || (character >= 0xE0100 && character <= 0xE01EF)
                || (character >= 0x180B && character <= 0x180D) || character == 0x180F
                || (character >= 0xE0020 && character <= 0xE007F)
                || (character >= 0x0600 && character <= 0x0605)
                || character == 0x06DD || character == 0x070F
                || character == 0x0890 || character == 0x0891 || character == 0x08E2
                || character == 0x110BD || character == 0x110CD;
    }

    /**
     * Checks if the supplied character is a default ignorable code point, which
     * Unicode defines as a character that is shown as nothing unless it is
     * supported, such as the soft hyphen or the Hangul fillers.
     */
    private static boolean isDefaultIgnorable(final int character) {

        // Note: An isBetween(character, lower, upper) is not used here for
        // performance. See the isJoining explanation.

        return character == 0x00AD || character == 0x034F || character == 0x061C
                || character == 0x115F || character == 0x1160
                || character == 0x17B4 || character == 0x17B5
                || (character >= 0x180B && character <= 0x180F)
                || (character >= 0x200B && character <= 0x200F)
                || (character >= 0x202A && character <= 0x202E)
                || (character >= 0x2060 && character <= 0x206F)
                || character == 0x3164
                || (character >= 0xFE00 && character <= 0xFE0F)
                || character == 0xFEFF || character == 0xFFA0
                || (character >= 0xFFF0 && character <= 0xFFF8)
                || (character >= 0x1BCA0 && character <= 0x1BCA3)
                || (character >= 0x1D173 && character <= 0x1D17A)
                || (character >= 0xE0000 && character <= 0xE0FFF);
    }
}
