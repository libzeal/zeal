package io.github.libzeal.zeal.logic.util;

import org.jspecify.annotations.Nullable;

import java.text.BreakIterator;
import java.util.function.IntPredicate;

import static java.util.Objects.requireNonNull;

/**
 * The positions at which a text can be cut without splitting a character as a
 * reader sees it. A cut never falls inside a grapheme cluster: the
 * {@code char}s that are shown as a single character, such as a surrogate pair
 * (an emoji), a letter followed by a combining accent, or an emoji made of
 * several emoji joined together. For example, the text {@code "Frodo"} followed
 * by a flag (four {@code char}s) can be cut after the {@code o}, or after the
 * whole flag, but not inside the flag.
 * <p>
 * Whether a position can be cut depends on the {@code char} after it, so a text
 * that is the start of a longer text must hold at least one {@code char} past
 * the positions that are checked. Otherwise, its end is treated as the end of
 * the text.
 * <p>
 * Most positions are between two characters that never join with others, such
 * as letters, digits, punctuation, and spaces, and are checked directly. Other
 * positions are checked from the nearest earlier position that is known to be
 * between two characters, looking at most {@value #MAXIMUM_CONTEXT}
 * {@code char}s back, and never before the start of the line being cut, so that
 * long text is never searched in full.
 *
 * @author Justin Albano
 */
public final class Cuts {

    private static final int MAXIMUM_CONTEXT = 1_024;
    private static final int WINDOW_AHEAD = 256;

    private Cuts() {
    }

    /**
     * Finds the furthest position after the supplied start, and no further than
     * the supplied end, at which the supplied text can be cut.
     *
     * @param text
     *         The text.
     * @param start
     *         The position after which to cut, which must be a position at
     *         which the text can be cut, such as the start of a line.
     * @param end
     *         The furthest position at which to cut.
     *
     * @return The furthest position at which the text can be cut, or the
     * supplied start if the text cannot be cut after the start and before the
     * end.
     */
    public static int atOrBefore(final String text, final int start, final int end) {
        return atOrBefore(cursor(text, start)::isAllowed, start, Math.min(end, text.length()));
    }

    /**
     * Finds the end of a line, which is the furthest position after the
     * supplied start, and no further than the supplied limit, at which the
     * supplied check allows a cut. If the check allows no such position, the
     * line ends at the nearest position past the limit that it allows, or at
     * the supplied length. For example, a line that is cut at the same place in
     * two texts allows only the positions that both texts allow.
     *
     * @param isAllowed
     *         The check of whether a position can be cut.
     * @param start
     *         The start of the line, which must be a position at which the text
     *         can be cut.
     * @param limit
     *         The furthest end of the line.
     * @param length
     *         The length of the text.
     *
     * @return The end of the line.
     */
    public static int lineEnd(final IntPredicate isAllowed, final int start, final int limit, final int length) {

        final int end = atOrBefore(isAllowed, start, Math.min(limit, length));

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
     * Finds the furthest position after the supplied start, and no further than
     * the supplied end, at which the supplied check allows a cut.
     *
     * @param isAllowed
     *         The check of whether a position can be cut.
     * @param start
     *         The position after which to cut, which must be a position at
     *         which the text can be cut.
     * @param end
     *         The furthest position at which to cut, which must not be past the
     *         end of the text.
     *
     * @return The furthest position at which the check allows a cut, or the
     * supplied start if it allows none after the start and before the end.
     */
    public static int atOrBefore(
            final IntPredicate isAllowed,
            final int start,
            final int end
    ) {
        int position = end;

        while (position > start && !isAllowed.test(position)) {
            position--;
        }

        return Math.max(start, position);
    }

    /**
     * Finds how many characters of a stretch of text to keep, which is the
     * whole stretch if it is no longer than the supplied maximum, or otherwise
     * the most characters, up to the maximum, after which the supplied check
     * allows a cut. For example, the start of unchanged text kept next to a
     * change is kept up to a position at which the text can be cut.
     *
     * @param length
     *         The length of the stretch.
     * @param maximum
     *         The most characters to keep.
     * @param isAllowed
     *         The check of whether the stretch can be cut after keeping a
     *         number of characters.
     *
     * @return The number of characters to keep, which is 0 if the check allows
     * no cut after keeping between 1 and the maximum characters.
     */
    public static int keptLength(final int length, final int maximum, final IntPredicate isAllowed) {
        return length <= maximum ? length : atOrBefore(isAllowed, 0, maximum);
    }

    /**
     * Creates a cursor that checks the positions at which the supplied text can
     * be cut, from the supplied start onwards.
     *
     * @param text
     *         The text.
     * @param start
     *         The position from which positions are checked, which must be a
     *         position at which the text can be cut, such as the start of a
     *         line.
     *
     * @return The cursor.
     */
    public static Cursor cursor(final CharSequence text, final int start) {
        return new Cursor(text, start);
    }

    /**
     * Checks if the supplied character never joins with the characters next to
     * it, such as a letter, digit, punctuation mark, symbol, or space.
     *
     * @param character
     *         The character.
     *
     * @return True if the character never joins with the characters next to it;
     * false otherwise.
     */
    private static boolean isSeparate(final char character) {

        // Marks, joiners, surrogates, controls, Hangul jamo and syllables, and
        // the few letters that join with their neighbours do not qualify.
        // Symbols that start emoji sequences only join across a joiner, which
        // does not qualify.
        if (Character.isSurrogate(character) || isHangul(character) || isJoiningLetter(character)) {
            return false;
        }

        return switch (Character.getType(character)) {
            case Character.UPPERCASE_LETTER, Character.LOWERCASE_LETTER,
                 Character.TITLECASE_LETTER,
                 Character.MODIFIER_LETTER, Character.OTHER_LETTER,
                 Character.DECIMAL_DIGIT_NUMBER,
                 Character.LETTER_NUMBER, Character.OTHER_NUMBER,
                 Character.CONNECTOR_PUNCTUATION,
                 Character.DASH_PUNCTUATION, Character.START_PUNCTUATION,
                 Character.END_PUNCTUATION,
                 Character.INITIAL_QUOTE_PUNCTUATION,
                 Character.FINAL_QUOTE_PUNCTUATION,
                 Character.OTHER_PUNCTUATION, Character.MATH_SYMBOL,
                 Character.CURRENCY_SYMBOL,
                 Character.MODIFIER_SYMBOL, Character.OTHER_SYMBOL,
                 Character.SPACE_SEPARATOR -> true;
            default -> false;
        };
    }

    private static boolean isHangul(final char character) {
        return (character >= 0x1100 && character <= 0x11FF)
                || (character >= 0xA960 && character <= 0xA97F)
                || (character >= 0xAC00 && character <= 0xD7FF);
    }

    /**
     * Checks if the supplied character is one of the letters that join with the
     * character before them (Thai and Lao vowels, and the halfwidth katakana
     * voicing marks) or after them (the Malayalam dot reph).
     *
     * @param character
     *         The character.
     *
     * @return True if the character is a joining letter; false otherwise.
     */
    private static boolean isJoiningLetter(final char character) {
        return character == 0x0E33 || character == 0x0EB3 || character == 0x0D4E
                || character == 0xFF9E || character == 0xFF9F;
    }

    /**
     * Checks the positions at which a text can be cut, keeping the grapheme
     * clusters that it found for the next check, since positions are usually
     * checked near each other, or in order through the text.
     * <p>
     * <strong>Note</strong>: A cursor is meant for a single pass over a single
     * text, on a single thread.
     */
    public static final class Cursor {

        private final CharSequence text;
        private final int start;
        private @Nullable BreakIterator characters;
        private int windowStart;
        private int windowEnd;

        private Cursor(final CharSequence text, final int start) {
            this.text = text;
            this.start = start;
        }

        /**
         * Checks if the text can be cut at the supplied position. The start and
         * the end of the text can always be cut.
         *
         * @param position
         *         The position, which is the number of {@code char}s before the
         *         cut.
         *
         * @return True if the text can be cut at the supplied position; false
         * otherwise.
         */
        public boolean isAllowed(final int position) {

            if (position <= 0 || position >= text.length()) {
                return true;
            }

            final char before = text.charAt(position - 1);
            final char after = text.charAt(position);

            // Two ASCII characters are always separate characters, except for a
            // carriage return followed by a line feed, so most text is checked
            // without finding the grapheme clusters
            if (before < 0x80 && after < 0x80) {
                return before != '\r' || after != '\n';
            }

            if (isSeparate(before) && isSeparate(after)) {
                return true;
            }

            return isBoundary(position);
        }

        /**
         * Checks if the supplied position is between two grapheme clusters.
         *
         * @param position
         *         The position.
         *
         * @return True if the position is between two grapheme clusters; false
         * otherwise.
         */
        private boolean isBoundary(final int position) {

            // The grapheme clusters are found only in a window around the
            // position, which starts where two characters are known to be
            // separate, since finding them in the whole text takes time in
            // proportion to its length
            if (characters == null || position <= windowStart || position >= windowEnd) {

                windowStart = continuesWindow(position) ? lastBoundaryInWindow() : knownSeparationBefore(position);
                windowEnd = Math.min(text.length(), position + WINDOW_AHEAD);
                characters = BreakIterator.getCharacterInstance();
                characters.setText(text.subSequence(windowStart, windowEnd).toString());
            }

            return characters.isBoundary(position - windowStart);
        }

        /**
         * Checks if the supplied position is just after the window. Positions
         * are often checked in order through the text, so such a position
         * starts the next window where the last one left off.
         *
         * @param position
         *         The position.
         *
         * @return True if the position is just after the window; false
         * otherwise.
         */
        private boolean continuesWindow(final int position) {
            return characters != null && position >= windowEnd && position - windowEnd < WINDOW_AHEAD;
        }

        /**
         * Finds the last boundary in the window that is known, which is any
         * boundary before its last {@code char}, since a boundary depends on
         * the {@code char} after it.
         *
         * @return The last known boundary in the window.
         */
        private int lastBoundaryInWindow() {

            final int boundary = requireNonNull(characters).preceding(windowEnd - windowStart);

            return boundary == BreakIterator.DONE ? windowStart : windowStart + boundary;
        }

        private int knownSeparationBefore(final int position) {

            // The text is known to be cut at the start, so the window never
            // needs to start before it
            final int floor = start < position ? start : 0;
            final int earliest = Math.max(floor, position - MAXIMUM_CONTEXT);

            for (int candidate = position - 1; candidate > earliest; candidate--) {

                final char before = text.charAt(candidate - 1);
                final char after = text.charAt(candidate);
                final boolean isAscii = before < 0x80 && after < 0x80 && (before != '\r' || after != '\n');

                if (isAscii || (isSeparate(before) && isSeparate(after))) {
                    return candidate;
                }
            }

            return earliest;
        }

    }

}
