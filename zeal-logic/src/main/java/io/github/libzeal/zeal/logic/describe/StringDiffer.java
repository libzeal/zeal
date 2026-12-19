package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.*;
import io.github.libzeal.zeal.logic.util.Escaper;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Computes the difference between an expected and an actual string, as a pair
 * of {@link Diff} descriptions (one for each value). The difference is computed
 * in the following steps:
 * <ol>
 *     <li>The common prefix and suffix are removed, which leaves only the
 *     middle that differs. This is a linear scan, so values of any length are
 *     handled cheaply.</li>
 *     <li>The middle is compared character by character using the Myers
 *     difference algorithm, if it is short enough and differs by few enough
 *     edits (see {@link CaptureLimits}). Otherwise, the whole middle is marked
 *     as a single change.</li>
 *     <li>Changes that are fewer than {@value #MERGE_GAP} characters apart are
 *     merged, so that a few unchanged characters do not split a change into
 *     fragments.</li>
 *     <li>A change that marks more than half of a word is expanded to the whole
 *     word, so that a mostly changed word reads as one change.</li>
 *     <li>If more than half of either value is marked, the whole value is
 *     marked as a single change, since piecemeal marks would be harder to read
 *     than the two values themselves.</li>
 *     <li>Unchanged stretches are cut to the context around the changes (see
 *     {@link CaptureLimits.Diff#CONTEXT}), recording how many characters were
 *     left out, so that the descriptions stay small regardless of the length
 *     of the values.</li>
 *     <li>The result is split into the segments of each value, escaping the
 *     text that is kept (see {@link Escaper}), so that the segments match the
 *     text that is shown.</li>
 * </ol>
 * The strings are compared before they are escaped, so that a control character
 * (such as a newline) is compared as a single character, and only the text that
 * is kept is escaped. Changes never split a surrogate pair.
 * <p>
 * Characters are unchanged if they are identical or if they match according to
 * a {@link CharacterMatcher}. Matching characters have the same length, so the
 * steps only track the unchanged text of the expected string, and the
 * corresponding text of the actual string is found by its position when the
 * result is split.
 *
 * @author Justin Albano
 */
final class StringDiffer {

    /**
     * The number of unchanged characters below which two changes are merged.
     * <p>
     * When two changes are separated by fewer than this many unchanged
     * characters, the changes and the characters between them are marked as a
     * single change. Marking a few unchanged characters is easier to read than
     * a run of small, separate changes, since the reader can compare the marked
     * stretches as a whole rather than piece by piece.
     * <p>
     * For example, comparing {@code version 1.2.3} with {@code version 4.5.6}
     * finds three changes ({@code 1}, {@code 2}, and {@code 3}), each separated
     * by a single unchanged period. Since the periods are fewer than {@value}
     * characters long, the changes are merged into one change, {@code 1.2.3} to
     * {@code 4.5.6}:
     * <pre>
     * Expected: version 1.2.3
     *                   ^^^^^
     * Actual:   version 4.5.6
     *                   ^^^^^
     * </pre>
     * Comparing {@code a....b} with {@code c....d}, however, finds two changes
     * separated by four unchanged characters, so they are kept separate:
     * <pre>
     * Expected: a....b
     *           ^    ^
     * Actual:   c....d
     *           ^    ^
     * </pre>
     */
    static final int MERGE_GAP = 4;

    private StringDiffer() {
    }

    /**
     * Computes the difference between the supplied strings.
     *
     * @param expected
     *         The expected string.
     * @param actual
     *         The actual string.
     * @param matcher
     *         The matcher that decides which characters that are not identical
     *         are unchanged.
     *
     * @return The descriptions of the expected and actual strings, marking
     * where they differ.
     */
    static Diff.Pair diff(final String expected, final String actual, final CharacterMatcher matcher) {

        // The first difference is the end of the common prefix, which is found
        // directly, since the readability rules may mark unchanged text before
        // it (such as the start of a word)
        final int prefix = commonPrefix(expected, actual, matcher);

        if (prefix == expected.length() && prefix == actual.length()) {
            return split(bound(expected.isEmpty() ? List.of() : List.of(new Common(expected))), actual, -1);
        }

        return split(bound(changes(expected, actual, prefix, matcher)), actual, prefix);
    }

    // ---- Internal pieces ----------------------------------------------------

    // The comparison works on pieces that hold both values, since merging and
    // expanding changes must consider both values together. The pieces are
    // split into the segments of each value as the last step.
    //
    // Unchanged text is the text of the expected value, including any that is
    // moved into the actual text of a change. This text may differ from the
    // text of the actual value (such as in case), but always has the same
    // length, so only the length of the actual text is used when splitting.

    private sealed interface Piece permits Common, Change, Skip {
    }

    private record Common(String text) implements Piece {
    }

    private record Change(String expected, String actual) implements Piece {
    }

    private record Skip(int expected, int actual) implements Piece {
    }

    // ---- Comparison ---------------------------------------------------------

    /**
     * Checks if the characters at the supplied indices match. A character that
     * is stored as a surrogate pair is compared as a whole, so each half only
     * matches the same half of a matching character.
     */
    private static boolean matches(
            final String expected,
            final int expectedIndex,
            final String actual,
            final int actualIndex,
            final CharacterMatcher matcher
    ) {

        final char expectedChar = expected.charAt(expectedIndex);
        final char actualChar = actual.charAt(actualIndex);

        if (!Character.isSurrogate(expectedChar) && !Character.isSurrogate(actualChar)) {
            return expectedChar == actualChar || matcher.matches(expectedChar, actualChar);
        }

        final int expectedStart = characterStart(expected, expectedIndex);
        final int actualStart = characterStart(actual, actualIndex);
        final int expectedCharacter = expected.codePointAt(expectedStart);
        final int actualCharacter = actual.codePointAt(actualStart);

        return expectedIndex - expectedStart == actualIndex - actualStart
                && Character.charCount(expectedCharacter) == Character.charCount(actualCharacter)
                && (expectedCharacter == actualCharacter || matcher.matches(expectedCharacter, actualCharacter));
    }

    private static int characterStart(final String text, final int index) {

        final boolean isSecondHalf = index > 0
                && Character.isSurrogatePair(text.charAt(index - 1), text.charAt(index));

        return isSecondHalf ? index - 1 : index;
    }

    private static List<Piece> changes(
            final String expected,
            final String actual,
            final int prefix,
            final CharacterMatcher matcher
    ) {

        List<Piece> pieces = compareAroundMiddle(expected, actual, prefix, matcher);

        pieces = mergeCloseChanges(pieces);
        pieces = expandToWords(pieces);
        pieces = mergeCloseChanges(pieces);

        if (isMostlyChanged(pieces, expected.length(), actual.length())) {
            return List.of(new Change(expected, actual));
        }

        return pieces;
    }

    private static List<Piece> compareAroundMiddle(
            final String expected,
            final String actual,
            final int prefix,
            final CharacterMatcher matcher
    ) {

        final int suffix = commonSuffix(expected, actual, prefix, matcher);
        final String expectedMiddle = expected.substring(prefix, expected.length() - suffix);
        final String actualMiddle = actual.substring(prefix, actual.length() - suffix);
        final List<Piece> pieces = new ArrayList<>();

        if (prefix > 0) {
            pieces.add(new Common(expected.substring(0, prefix)));
        }

        pieces.addAll(compareMiddle(
                expectedMiddle,
                actualMiddle,
                editsBeforeMostlyChanged(expected, actual),
                matcher
        ));

        if (suffix > 0) {
            pieces.add(new Common(expected.substring(expected.length() - suffix)));
        }

        return keepSurrogatePairsWhole(pieces);
    }

    /**
     * Obtains the number of edits beyond which the whole value would be marked
     * anyway: if the insertions and deletions exceed half of the combined
     * length of the values, then more than half of one of the values is
     * marked.
     */
    private static int editsBeforeMostlyChanged(final String expected, final String actual) {
        return (expected.length() + actual.length()) / 2;
    }

    private static int commonPrefix(final String expected, final String actual, final CharacterMatcher matcher) {

        final int limit = Math.min(expected.length(), actual.length());
        int prefix = 0;

        while (prefix < limit && matches(expected, prefix, actual, prefix, matcher)) {
            prefix++;
        }

        return prefix;
    }

    private static int commonSuffix(
            final String expected,
            final String actual,
            final int prefix,
            final CharacterMatcher matcher
    ) {

        final int limit = Math.min(expected.length(), actual.length()) - prefix;
        int suffix = 0;

        while (suffix < limit && matches(
                expected,
                expected.length() - 1 - suffix,
                actual,
                actual.length() - 1 - suffix,
                matcher
        )) {
            suffix++;
        }

        return suffix;
    }

    private static List<Piece> compareMiddle(
            final String expected,
            final String actual,
            final int maximumEdits,
            final CharacterMatcher matcher
    ) {

        if (expected.isEmpty() && actual.isEmpty()) {
            return List.of();
        }
        else if (expected.isEmpty() || actual.isEmpty()
                || expected.length() + actual.length() > CaptureLimits.MAX_LENGTH) {
            return List.of(new Change(expected, actual));
        }

        final List<Piece> pieces = myers(expected, actual, maximumEdits, matcher);

        return pieces == null ? List.of(new Change(expected, actual)) : pieces;
    }

    /**
     * Compares the supplied strings character by character using the Myers
     * difference algorithm, which finds the fewest insertions and deletions
     * that turn the expected string into the actual string.
     *
     * @return The pieces of the comparison, or {@code null} if the strings
     * differ by more than {@link CaptureLimits.Diff#MAX_EDITS} edits or by more
     * than the supplied number of edits.
     */
    private static @Nullable List<Piece> myers(
            final String expected,
            final String actual,
            final int edits,
            final CharacterMatcher matcher
    ) {

        final int n = expected.length();
        final int m = actual.length();
        final int maximumEdits = Math.min(Math.min(n + m, edits), CaptureLimits.Diff.MAX_EDITS);
        final int offset = n + m + 1;
        final int[] furthest = new int[2 * (n + m) + 3];
        final List<int[]> trace = new ArrayList<>();

        for (int d = 0; d <= maximumEdits; d++) {

            // Keep only the diagonals that the next step can reach, so that the
            // trace grows with the number of edits rather than the length
            trace.add(Arrays.copyOfRange(furthest, offset - d - 1, offset + d + 2));

            for (int k = -d; k <= d; k += 2) {

                int x = (k == -d || (k != d && furthest[offset + k - 1] < furthest[offset + k + 1]))
                        ? furthest[offset + k + 1]
                        : furthest[offset + k - 1] + 1;
                int y = x - k;

                while (x < n && y < m && matches(expected, x, actual, y, matcher)) {
                    x++;
                    y++;
                }

                furthest[offset + k] = x;

                if (x >= n && y >= m) {
                    return backtrack(expected, actual, trace);
                }
            }
        }

        return null;
    }

    /**
     * Walks the trace of the comparison backwards, from the end of both
     * strings, recording each run of matching characters and each change between
     * runs as ranges of the strings, so that each piece is cut from the strings
     * only once.
     */
    private static List<Piece> backtrack(final String expected, final String actual, final List<int[]> trace) {

        final List<Piece> pieces = new ArrayList<>();
        int x = expected.length();
        int y = actual.length();
        int changeEndX = x;
        int changeEndY = y;

        for (int d = trace.size() - 1; d >= 0; d--) {

            final int[] window = trace.get(d);
            final int k = x - y;
            final boolean down = k == -d || (k != d && window[k - 1 + d + 1] < window[k + 1 + d + 1]);
            final int previousK = down ? k + 1 : k - 1;
            final int previousX = window[previousK + d + 1];
            final int previousY = previousX - previousK;
            final int runStartX = d == 0 ? 0 : (down ? previousX : previousX + 1);

            if (x > runStartX) {
                addChange(pieces, expected.substring(x, changeEndX), actual.substring(y, changeEndY));
                pieces.add(new Common(expected.substring(runStartX, x)));
                changeEndX = runStartX;
                changeEndY = runStartX - k;
            }

            x = previousX;
            y = previousY;
        }

        addChange(pieces, expected.substring(0, changeEndX), actual.substring(0, changeEndY));
        Collections.reverse(pieces);

        return pieces;
    }

    private static void addChange(final List<Piece> pieces, final String expected, final String actual) {
        if (!expected.isEmpty() || !actual.isEmpty()) {
            pieces.add(new Change(expected, actual));
        }
    }

    /**
     * Moves characters from unchanged pieces into the neighboring changes so
     * that no change splits a surrogate pair.
     */
    private static List<Piece> keepSurrogatePairsWhole(final List<Piece> pieces) {

        final List<Piece> adjusted = new ArrayList<>(pieces);

        for (int i = 0; i < adjusted.size(); i++) {
            if (adjusted.get(i) instanceof Change change) {

                String expected = change.expected();
                String actual = change.actual();

                if (i > 0 && adjusted.get(i - 1) instanceof Common(
                        final String before
                )
                        && !before.isEmpty()
                        && Character.isHighSurrogate(before.charAt(before.length() - 1))) {

                    final String moved = before.substring(before.length() - 1);

                    expected = moved + expected;
                    actual = moved + actual;
                    adjusted.set(i - 1, new Common(before.substring(0, before.length() - 1)));
                }

                if (i + 1 < adjusted.size() && adjusted.get(i + 1) instanceof Common(
                        final String after
                )
                        && Character.isLowSurrogate(after.charAt(0))) {

                    final String moved = after.substring(0, 1);

                    expected = expected + moved;
                    actual = actual + moved;
                    adjusted.set(i + 1, new Common(after.substring(1)));
                }

                adjusted.set(i, new Change(expected, actual));
            }
        }

        return withoutEmptyPieces(adjusted);
    }

    // ---- Readability rules --------------------------------------------------

    private static List<Piece> mergeCloseChanges(final List<Piece> pieces) {

        final List<Piece> merged = new ArrayList<>();

        for (final Piece piece : pieces) {

            final int size = merged.size();

            if (piece instanceof Change next && size >= 2
                    && merged.get(size - 1) instanceof Common(final String gap)
                    && gap.length() < MERGE_GAP
                    && merged.get(size - 2) instanceof Change previous) {

                merged.remove(size - 1);
                merged.set(
                        size - 2, new Change(
                                previous.expected() + gap + next.expected(),
                                previous.actual() + gap + next.actual()
                        )
                );
            }
            else {
                merged.add(piece);
            }
        }

        return merged;
    }

    private static List<Piece> expandToWords(final List<Piece> pieces) {

        final List<Piece> expanded = new ArrayList<>(pieces);

        for (int i = 0; i < expanded.size(); i++) {
            if (expanded.get(i) instanceof Change change) {

                final String before = i > 0 && expanded.get(i - 1) instanceof Common(
                        final String text
                ) ? text : "";
                final String after = i + 1 < expanded.size() && expanded.get(i + 1) instanceof Common(
                        final String text
                )
                        ? text
                        : "";

                // A word can only be mostly marked if its unmarked part is
                // shorter than the change, so no more than the length of the
                // change needs to be scanned on either side
                final int limit = Math.max(change.expected().length(), change.actual().length());
                final int left = trailingWordCharacters(before, limit);
                final int right = leadingWordCharacters(after, limit);

                if (left + right > 0
                        && (isMostlyMarked(change.expected(), left, right)
                        || isMostlyMarked(change.actual(), left, right))) {

                    final String leftPart = before.substring(before.length() - left);
                    final String rightPart = after.substring(0, right);

                    if (left > 0) {
                        expanded.set(i - 1, new Common(before.substring(0, before.length() - left)));
                    }

                    if (right > 0) {
                        expanded.set(i + 1, new Common(after.substring(right)));
                    }

                    expanded.set(
                            i, new Change(
                                    leftPart + change.expected() + rightPart,
                                    leftPart + change.actual() + rightPart
                            )
                    );
                }
            }
        }

        return withoutEmptyPieces(expanded);
    }

    private static boolean isMostlyMarked(final String marked, final int left, final int right) {
        return 2 * marked.length() > left + marked.length() + right;
    }

    private static int trailingWordCharacters(final String text, final int limit) {

        int count = 0;

        while (count < text.length() && count < limit && isWordCharacter(text.charAt(text.length() - 1 - count))) {
            count++;
        }

        return count;
    }

    private static int leadingWordCharacters(final String text, final int limit) {

        int count = 0;

        while (count < text.length() && count < limit && isWordCharacter(text.charAt(count))) {
            count++;
        }

        return count;
    }

    private static boolean isWordCharacter(final char character) {
        return Character.isLetterOrDigit(character) || character == '_';
    }

    private static boolean isMostlyChanged(
            final List<Piece> pieces,
            final int expectedLength,
            final int actualLength
    ) {

        int expectedMarked = 0;
        int actualMarked = 0;

        for (final Piece piece : pieces) {
            if (piece instanceof Change(
                    final String expected, final String actual
            )) {
                expectedMarked += expected.length();
                actualMarked += actual.length();
            }
        }

        return 2 * expectedMarked > expectedLength || 2 * actualMarked > actualLength;
    }

    // ---- Bounding -----------------------------------------------------------

    private static List<Piece> bound(final List<Piece> pieces) {

        final boolean hasChanges = pieces.stream().anyMatch(Change.class::isInstance);
        final List<Piece> bounded = new ArrayList<>();

        for (int i = 0; i < pieces.size(); i++) {

            final boolean isFirst = i == 0;
            final boolean isLast = i == pieces.size() - 1;

            switch (pieces.get(i)) {
                case Common(final String text) when !hasChanges ->
                        boundUnchanged(bounded, text);
                case Common(final String text) when isFirst ->
                        boundLeading(bounded, text);
                case Common(final String text) when isLast ->
                        boundTrailing(bounded, text);
                case Common(final String text) -> boundBetween(bounded, text);
                case Change change -> boundChange(bounded, change);
                case Skip skip -> bounded.add(skip);
            }
        }

        return bounded;
    }

    private static void boundUnchanged(final List<Piece> bounded, final String text) {

        if (text.length() <= CaptureLimits.MAX_LENGTH) {
            bounded.add(new Common(text));
            return;
        }

        final String kept = Truncation.cut(text, CaptureLimits.MAX_LENGTH);
        final int omitted = text.length() - kept.length();

        bounded.add(new Common(kept));
        bounded.add(new Skip(omitted, omitted));
    }

    private static void boundLeading(final List<Piece> bounded, final String text) {

        final String kept = tail(text);
        final int omitted = text.length() - kept.length();

        if (omitted >= CaptureLimits.Diff.MIN_OMITTED) {
            bounded.add(new Skip(omitted, omitted));
            bounded.add(new Common(kept));
        }
        else {
            bounded.add(new Common(text));
        }
    }

    private static void boundTrailing(final List<Piece> bounded, final String text) {

        final String kept = head(text);
        final int omitted = text.length() - kept.length();

        if (omitted >= CaptureLimits.Diff.MIN_OMITTED) {
            bounded.add(new Common(kept));
            bounded.add(new Skip(omitted, omitted));
        }
        else {
            bounded.add(new Common(text));
        }
    }

    private static void boundBetween(final List<Piece> bounded, final String text) {

        final String head = head(text);
        final String tail = tail(text.substring(head.length()));
        final int omitted = text.length() - head.length() - tail.length();

        if (omitted >= CaptureLimits.Diff.MIN_OMITTED) {
            bounded.add(new Common(head));
            bounded.add(new Skip(omitted, omitted));
            bounded.add(new Common(tail));
        }
        else {
            bounded.add(new Common(text));
        }
    }

    private static void boundChange(final List<Piece> bounded, final Change change) {

        final String expected = cutToMaximumLength(change.expected());
        final String actual = cutToMaximumLength(change.actual());

        bounded.add(new Change(expected, actual));

        final int expectedOmitted = change.expected().length() - expected.length();
        final int actualOmitted = change.actual().length() - actual.length();

        if (expectedOmitted > 0 || actualOmitted > 0) {
            bounded.add(new Skip(expectedOmitted, actualOmitted));
        }
    }

    private static String cutToMaximumLength(final String text) {
        return text.length() <= CaptureLimits.MAX_LENGTH ? text : Truncation.cut(text, CaptureLimits.MAX_LENGTH);
    }

    private static String head(final String text) {
        return text.length() <= CaptureLimits.Diff.CONTEXT ? text : Truncation.cut(text, CaptureLimits.Diff.CONTEXT);
    }

    private static String tail(final String text) {

        if (text.length() <= CaptureLimits.Diff.CONTEXT) {
            return text;
        }

        int start = text.length() - CaptureLimits.Diff.CONTEXT;

        // Do not start between the halves of a surrogate pair
        if (Character.isLowSurrogate(text.charAt(start))) {
            start++;
        }

        return text.substring(start);
    }

    private static List<Piece> withoutEmptyPieces(final List<Piece> pieces) {
        return pieces.stream()
                .filter(piece -> !(piece instanceof Common(
                        final String text
                ) && text.isEmpty()))
                .toList();
    }

    // ---- Splitting ----------------------------------------------------------

    /**
     * Splits the supplied pieces into the segments of each value, escaping the
     * text of each segment. Both values receive an unchanged segment for the
     * same stretch of text, in the same order, even where only one value has a
     * change between them (such as text missing from the actual value), so that
     * the values can be aligned by their unchanged segments. The text of the
     * actual value is taken from the actual string, since its unchanged text
     * may differ from that of the expected value.
     */
    private static Diff.Pair split(final List<Piece> pieces, final String actualString, final int firstDiffIndex) {

        final List<Segment> expected = new ArrayList<>();
        final List<Segment> actual = new ArrayList<>();
        int position = 0;

        for (final Piece piece : pieces) {
            switch (piece) {
                case Common(final String text) -> {
                    final int end = position + text.length();
                    addUnchanged(expected, actual, text, actualString.substring(position, end));
                    position = end;
                }
                case Change(final String expectedText, final String trackedText) -> {
                    final int end = position + trackedText.length();
                    addChanged(expected, actual, expectedText, actualString.substring(position, end));
                    position = end;
                }
                case Skip(final int expectedCount, final int actualCount) -> {
                    position += actualCount;
                    if (expectedCount > 0) {
                        expected.add(new Omitted(expectedCount));
                    }
                    if (actualCount > 0) {
                        actual.add(new Omitted(actualCount));
                    }
                }
            }
        }

        return Diff.pair(expected, actual, firstDiffIndex);
    }

    /**
     * Adds unchanged text to the segments of each value. Matching characters
     * may be escaped to different lengths (such as a space and a tab), in which
     * case they are given their own segments, so that the characters of every
     * other pair of unchanged segments line up.
     */
    private static void addUnchanged(
            final List<Segment> expected,
            final List<Segment> actual,
            final String expectedText,
            final String actualText
    ) {

        int start = 0;

        if (!expectedText.equals(actualText)) {
            for (int i = 0; i < expectedText.length(); i++) {
                if (isEscapedUnevenly(expectedText.charAt(i), actualText.charAt(i))) {
                    addSame(expected, actual, expectedText.substring(start, i), actualText.substring(start, i));
                    addSame(expected, actual, expectedText.substring(i, i + 1), actualText.substring(i, i + 1));
                    start = i + 1;
                }
            }
        }

        addSame(expected, actual, expectedText.substring(start), actualText.substring(start));
    }

    private static boolean isEscapedUnevenly(final char expected, final char actual) {
        return expected != actual
                && Escaper.escape(String.valueOf(expected)).length() != Escaper.escape(String.valueOf(actual)).length();
    }

    private static void addSame(
            final List<Segment> expected,
            final List<Segment> actual,
            final String expectedText,
            final String actualText
    ) {
        if (!expectedText.isEmpty()) {
            expected.add(new Same(Escaper.escape(expectedText)));
            actual.add(new Same(Escaper.escape(actualText)));
        }
    }

    private static void addChanged(
            final List<Segment> expected,
            final List<Segment> actual,
            final String expectedText,
            final String actualText
    ) {
        if (expectedText.isEmpty()) {
            actual.add(new Added(Escaper.escape(actualText)));
        }
        else if (actualText.isEmpty()) {
            expected.add(new Removed(Escaper.escape(expectedText)));
        }
        else {
            expected.add(new Updated(Escaper.escape(expectedText)));
            actual.add(new Updated(Escaper.escape(actualText)));
        }
    }
}
