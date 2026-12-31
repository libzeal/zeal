package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.*;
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
 *     <li>Unchanged stretches are cut to the {@link CaptureLimits#MAX_LENGTH}
 *     characters next to each change, recording how many characters were left
 *     out, so that the descriptions stay bounded regardless of the length of
 *     the values. How much of the unchanged text to show around a change is
 *     left to the formatter.</li>
 *     <li>The result is split into the segments of each value, which hold the
 *     text as it is, leaving how to show it (such as escaping a newline) to
 *     the formatter.</li>
 * </ol>
 * Changes and the unchanged text left out around them never split a
 * character as a reader sees it, such as a letter and its accent (see
 * {@link Cuts}).
 * <p>
 * Characters are unchanged if they are identical or if they match according to
 * a {@link CharacterMatcher}. Each step tracks ranges of both strings, so each
 * description always shows the text of its own string.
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
     * Expected: version [-1.2.3-]
     * Actual:   version {+4.5.6+}
     * </pre>
     * Comparing {@code a....b} with {@code c....d}, however, finds two changes
     * separated by four unchanged characters, so they are kept separate:
     * <pre>
     * Expected: [-a-]....[-b-]
     * Actual:   {+c+}....{+d+}
     * </pre>
     */
    static final int MERGE_GAP = 4;

    private final String expected;
    private final String actual;
    private final CharacterMatcher matcher;
    private final Cuts.Cursor expectedCuts;
    private final Cuts.Cursor actualCuts;

    private StringDiffer(final String expected, final String actual, final CharacterMatcher matcher) {
        this.expected = expected;
        this.actual = actual;
        this.matcher = matcher;
        this.expectedCuts = Cuts.cursor(expected, 0);
        this.actualCuts = Cuts.cursor(actual, 0);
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
        return new StringDiffer(expected, actual, matcher).diff();
    }

    private Diff.Pair diff() {

        final Range wholeExpected = new Range(0, expected.length());
        final Range wholeActual = new Range(0, actual.length());

        // The first difference is the end of the common prefix, which is found
        // directly, since the readability rules may mark unchanged text before
        // it (such as the start of a word)
        final int prefix = commonPrefix();

        if (prefix == expected.length() && prefix == actual.length()) {
            return split(bound(withoutEmptyPieces(List.of(new Common(wholeExpected, wholeActual)))), -1);
        }

        List<ComparedPiece> pieces = compare(wholeExpected, wholeActual, prefix);

        pieces = alignToCharacters(pieces);
        pieces = mergeCloseChanges(pieces);
        pieces = expandToWords(pieces);
        pieces = alignToCharacters(pieces);
        pieces = mergeCloseChanges(pieces);

        if (isMostlyChanged(pieces)) {
            pieces = List.of(new Change(wholeExpected, wholeActual));
        }

        return split(bound(pieces), prefix);
    }

    // ---- Internal pieces ----------------------------------------------------

    // The comparison works on pieces that cover a range of both strings, since
    // merging and expanding changes must consider both strings together. The
    // text of each piece is only read from the strings as the last step, when
    // the pieces are split into the segments of each string.

    /**
     * A range of a string, from the start index (inclusive) to the end index
     * (exclusive).
     */
    private record Range(int start, int end) {

        private int length() {
            return end - start;
        }

        private boolean isEmpty() {
            return start == end;
        }

        /**
         * Obtains a part of this range, using indices that are relative to the
         * start of this range.
         */
        private Range slice(final int from, final int to) {
            return new Range(start + from, start + to);
        }

        /**
         * Obtains the range from the start of this range to the end of the
         * supplied range.
         */
        private Range through(final Range last) {
            return new Range(start, last.end);
        }

        private String of(final String text) {
            return text.substring(start, end);
        }
    }

    private sealed interface Piece permits ComparedPiece, Skip {
    }

    /**
     * A piece found by comparing the strings. Text is only skipped once the
     * comparison is done (see {@link #bound(List)}), so the steps before that
     * never have to handle a {@link Skip}.
     */
    private sealed interface ComparedPiece extends Piece permits Common, Change {
    }

    /**
     * Unchanged text. Both ranges have the same length, but their text may
     * differ if the matcher treats different characters as the same.
     */
    private record Common(
            Range expected, Range actual
    ) implements ComparedPiece {

        private int length() {
            return expected.length();
        }

        private Common slice(final int from, final int to) {
            return new Common(expected.slice(from, to), actual.slice(from, to));
        }
    }

    private record Change(
            Range expected, Range actual
    ) implements ComparedPiece {
    }

    private record Skip(Range expected, Range actual) implements Piece {
    }

    private static List<ComparedPiece> withoutEmptyPieces(final List<ComparedPiece> pieces) {
        return pieces.stream()
                .filter(piece -> !(piece instanceof Common common && common.length() == 0))
                .toList();
    }

    // ---- Comparison ---------------------------------------------------------

    /**
     * Checks if the characters at the supplied indices match. A character that
     * is stored as a surrogate pair is compared as a whole, so each half only
     * matches the same half of a matching character.
     */
    private boolean matches(final int expectedIndex, final int actualIndex) {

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

    private List<ComparedPiece> compare(final Range wholeExpected, final Range wholeActual, final int prefix) {

        final int suffix = commonSuffix(prefix);
        final int expectedEnd = expected.length() - suffix;
        final int actualEnd = actual.length() - suffix;
        final List<ComparedPiece> pieces = new ArrayList<>();

        pieces.add(new Common(wholeExpected.slice(0, prefix), wholeActual.slice(0, prefix)));
        pieces.addAll(compareMiddle(new Range(prefix, expectedEnd), new Range(prefix, actualEnd)));
        pieces.add(new Common(
                new Range(expectedEnd, expected.length()),
                new Range(actualEnd, actual.length())
        ));

        return withoutEmptyPieces(pieces);
    }

    private int commonPrefix() {

        final int limit = Math.min(expected.length(), actual.length());
        int prefix = 0;

        while (prefix < limit && matches(prefix, prefix)) {
            prefix++;
        }

        return prefix;
    }

    private int commonSuffix(final int prefix) {

        final int limit = Math.min(expected.length(), actual.length()) - prefix;
        int suffix = 0;

        while (suffix < limit && matches(expected.length() - 1 - suffix, actual.length() - 1 - suffix)) {
            suffix++;
        }

        return suffix;
    }

    private List<ComparedPiece> compareMiddle(final Range expectedMiddle, final Range actualMiddle) {

        final List<ComparedPiece> whole = List.of(new Change(expectedMiddle, actualMiddle));

        if (expectedMiddle.isEmpty() || actualMiddle.isEmpty()) {
            return whole;
        }

        final List<ComparedPiece> pieces = myers(expectedMiddle, actualMiddle);

        return pieces == null ? whole : pieces;
    }

    /**
     * Obtains the number of edits beyond which the whole value would be marked
     * anyway: if the insertions and deletions exceed half of the combined
     * length of the values, then more than half of one of the values is
     * marked.
     */
    private int editsBeforeMostlyChanged() {
        return (expected.length() + actual.length()) / 2;
    }

    /**
     * Compares the supplied ranges character by character using the Myers
     * difference algorithm, which finds the fewest insertions and deletions
     * that turn the expected text into the actual text.
     *
     * @return The pieces of the comparison, or {@code null} if the ranges
     * differ by more than {@link CaptureLimits.Diff#MAX_EDITS} edits, by so
     * many edits that the whole value would be marked anyway, or if finding the
     * differences takes more than {@link CaptureLimits.Diff#MAX_COMPARISONS}
     * comparisons.
     */
    private @Nullable List<ComparedPiece> myers(final Range expectedRange, final Range actualRange) {

        final int n = expectedRange.length();
        final int m = actualRange.length();
        final int maximumEdits = Math.min(Math.min(n + m, editsBeforeMostlyChanged()), CaptureLimits.Diff.MAX_EDITS);
        // Only the diagonals within the maximum number of edits are reached, so
        // the memory used depends on that number rather than on the lengths
        final int offset = maximumEdits + 1;
        final int[] furthest = new int[2 * maximumEdits + 3];
        final List<int[]> trace = new ArrayList<>();
        long comparisons = 0;

        for (int d = 0; d <= maximumEdits; d++) {

            // Keep only the diagonals that the next step can reach, so that the
            // trace grows with the number of edits rather than the length
            trace.add(Arrays.copyOfRange(furthest, offset - d - 1, offset + d + 2));

            for (int k = -d; k <= d; k += 2) {

                int x = (k == -d || (k != d && furthest[offset + k - 1] < furthest[offset + k + 1]))
                        ? furthest[offset + k + 1]
                        : furthest[offset + k - 1] + 1;
                int y = x - k;
                final int snakeStart = x;

                while (x < n && y < m && matches(expectedRange.start() + x, actualRange.start() + y)) {
                    x++;
                    y++;
                }

                comparisons += x - snakeStart + 1;

                if (comparisons > CaptureLimits.Diff.MAX_COMPARISONS) {
                    return null;
                }

                furthest[offset + k] = x;

                if (x >= n && y >= m) {
                    return backtrack(expectedRange, actualRange, trace);
                }
            }
        }

        return null;
    }

    /**
     * Walks the trace of the comparison backwards, from the end of both ranges,
     * recording each run of matching characters and each change between runs.
     */
    private static List<ComparedPiece> backtrack(
            final Range expectedRange,
            final Range actualRange,
            final List<int[]> trace
    ) {

        final List<ComparedPiece> pieces = new ArrayList<>();
        int x = expectedRange.length();
        int y = actualRange.length();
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

                final int runStartY = runStartX - k;

                addChange(pieces, expectedRange.slice(x, changeEndX), actualRange.slice(y, changeEndY));
                pieces.add(new Common(expectedRange.slice(runStartX, x), actualRange.slice(runStartY, y)));
                changeEndX = runStartX;
                changeEndY = runStartY;
            }

            x = previousX;
            y = previousY;
        }

        addChange(pieces, expectedRange.slice(0, changeEndX), actualRange.slice(0, changeEndY));
        Collections.reverse(pieces);

        return pieces;
    }

    private static void addChange(final List<ComparedPiece> pieces, final Range expected, final Range actual) {
        if (!expected.isEmpty() || !actual.isEmpty()) {
            pieces.add(new Change(expected, actual));
        }
    }

    // ---- Readability rules --------------------------------------------------

    /**
     * Widens each change that starts or ends inside a character as a reader
     * sees it (see {@link Cuts}), such as between a letter and its accent, to
     * the whole character in both strings, taking the characters from the
     * unchanged text next to it. Changes that come to touch are merged later
     * (see {@link #mergeCloseChanges(List)}).
     */
    private List<ComparedPiece> alignToCharacters(final List<ComparedPiece> pieces) {

        final List<ComparedPiece> aligned = new ArrayList<>(pieces);

        for (int i = 0; i < aligned.size(); i++) {
            if (aligned.get(i) instanceof Change change) {

                final Common before = i > 0 && aligned.get(i - 1) instanceof Common common ? common : null;
                final Common after = i + 1 < aligned.size() && aligned.get(i + 1) instanceof Common common
                        ? common
                        : null;
                final int left = before == null ? 0 : charactersToCutBefore(before);
                final int right = after == null ? 0 : charactersToCutAfter(after);

                if (left > 0 || right > 0) {

                    if (before != null) {
                        aligned.set(i - 1, before.slice(0, before.length() - left));
                    }

                    if (after != null) {
                        aligned.set(i + 1, after.slice(right, after.length()));
                    }

                    aligned.set(
                            i,
                            new Change(
                                    change.expected().slice(-left, change.expected().length() + right),
                                    change.actual().slice(-left, change.actual().length() + right)
                            )
                    );
                }
            }
        }

        return withoutEmptyPieces(aligned);
    }

    /**
     * Obtains the number of characters at the end of the supplied unchanged
     * text that must be left out for it to end where both strings can be cut.
     */
    private int charactersToCutBefore(final Common before) {

        int count = 0;

        while (count < before.length() && !isCut(before.expected().end() - count, before.actual().end() - count)) {
            count++;
        }

        return count;
    }

    /**
     * Obtains the number of characters at the start of the supplied unchanged
     * text that must be left out for it to start where both strings can be
     * cut.
     */
    private int charactersToCutAfter(final Common after) {

        int count = 0;

        while (count < after.length() && !isCut(after.expected().start() + count, after.actual().start() + count)) {
            count++;
        }

        return count;
    }

    private boolean isCut(final int expectedPosition, final int actualPosition) {
        return expectedCuts.isAllowed(expectedPosition) && actualCuts.isAllowed(actualPosition);
    }

    private static List<ComparedPiece> mergeCloseChanges(final List<ComparedPiece> pieces) {

        final List<ComparedPiece> merged = new ArrayList<>();

        for (final ComparedPiece piece : pieces) {

            final int size = merged.size();

            if (piece instanceof Change next && size >= 1 && merged.get(size - 1) instanceof Change previous) {
                merged.set(
                        size - 1,
                        new Change(
                                previous.expected().through(next.expected()),
                                previous.actual().through(next.actual())
                        )
                );
            }
            else if (piece instanceof Change next && size >= 2
                    && merged.get(size - 1) instanceof Common gap
                    && gap.length() < MERGE_GAP
                    && merged.get(size - 2) instanceof Change previous) {

                merged.remove(size - 1);
                merged.set(
                        size - 2,
                        new Change(
                                previous.expected().through(next.expected()),
                                previous.actual().through(next.actual())
                        )
                );
            }
            else {
                merged.add(piece);
            }
        }

        return merged;
    }

    private List<ComparedPiece> expandToWords(final List<ComparedPiece> pieces) {

        final List<ComparedPiece> expanded = new ArrayList<>(pieces);

        for (int i = 0; i < expanded.size(); i++) {
            if (expanded.get(i) instanceof Change change) {

                final Common before = i > 0 && expanded.get(i - 1) instanceof Common common ? common : null;
                final Common after = i + 1 < expanded.size() && expanded.get(i + 1) instanceof Common common
                        ? common
                        : null;

                // A word can only be mostly marked if its unmarked part is
                // shorter than the change, so no more than the length of the
                // change needs to be scanned on either side
                final int limit = Math.max(change.expected().length(), change.actual().length());
                final int left = before == null ? 0 : trailingWordCharacters(before.expected(), limit);
                final int right = after == null ? 0 : leadingWordCharacters(after.expected(), limit);

                if (isMostlyMarked(change.expected(), left, right) || isMostlyMarked(change.actual(), left, right)) {

                    if (before != null) {
                        expanded.set(i - 1, before.slice(0, before.length() - left));
                    }

                    if (after != null) {
                        expanded.set(i + 1, after.slice(right, after.length()));
                    }

                    expanded.set(
                            i,
                            new Change(
                                    change.expected().slice(-left, change.expected().length() + right),
                                    change.actual().slice(-left, change.actual().length() + right)
                            )
                    );
                }
            }
        }

        return withoutEmptyPieces(expanded);
    }

    private static boolean isMostlyMarked(final Range marked, final int left, final int right) {
        return 2 * marked.length() > left + marked.length() + right;
    }

    private int trailingWordCharacters(final Range range, final int limit) {

        int count = 0;

        while (count < range.length() && count < limit && isWordCharacter(expected.charAt(range.end() - 1 - count))) {
            count++;
        }

        return count;
    }

    private int leadingWordCharacters(final Range range, final int limit) {

        int count = 0;

        while (count < range.length() && count < limit && isWordCharacter(expected.charAt(range.start() + count))) {
            count++;
        }

        return count;
    }

    private static boolean isWordCharacter(final char character) {

        // Marks, such as accents, are part of the letters that they follow
        return Character.isLetterOrDigit(character) || character == '_' || isMark(character);
    }

    private static boolean isMark(final char character) {
        return switch (Character.getType(character)) {
            case Character.NON_SPACING_MARK, Character.COMBINING_SPACING_MARK,
                 Character.ENCLOSING_MARK -> true;
            default -> false;
        };
    }

    private boolean isMostlyChanged(final List<ComparedPiece> pieces) {

        int expectedMarked = 0;
        int actualMarked = 0;

        for (final ComparedPiece piece : pieces) {
            if (piece instanceof Change(final Range e, final Range a)) {
                expectedMarked += e.length();
                actualMarked += a.length();
            }
        }

        return 2 * expectedMarked > expected.length() || 2 * actualMarked > actual.length();
    }

    // ---- Bounding -----------------------------------------------------------

    private List<Piece> bound(final List<ComparedPiece> pieces) {

        final boolean hasChanges = pieces.stream().anyMatch(Change.class::isInstance);
        final List<Piece> bounded = new ArrayList<>();

        for (int i = 0; i < pieces.size(); i++) {

            final boolean isFirst = i == 0;
            final boolean isLast = i == pieces.size() - 1;

            switch (pieces.get(i)) {
                case Common common when !hasChanges ->
                        boundUnchanged(bounded, common);
                case Common common ->
                        boundContext(bounded, common, !isFirst, !isLast);
                case Change change -> boundChange(bounded, change);
            }
        }

        return bounded;
    }

    private void boundUnchanged(final List<Piece> bounded, final Common common) {

        final int kept = headLength(common, CaptureLimits.MAX_LENGTH);

        bounded.add(common.slice(0, kept));

        if (kept < common.length()) {
            addSkip(bounded, common.slice(kept, common.length()));
        }
    }

    /**
     * Cuts unchanged text to the {@link CaptureLimits#MAX_LENGTH} characters at
     * its start (if it follows a change) and at its end (if it precedes a
     * change).
     */
    private void boundContext(
            final List<Piece> bounded,
            final Common common,
            final boolean followsChange,
            final boolean precedesChange
    ) {

        final int length = common.length();
        final int headEnd = followsChange
                ? headLength(common, CaptureLimits.MAX_LENGTH)
                : 0;
        final int tailStart = precedesChange
                ? length - tailLength(common.slice(headEnd, length), CaptureLimits.MAX_LENGTH)
                : length;

        if (tailStart == headEnd) {
            bounded.add(common);
            return;
        }

        if (followsChange) {
            bounded.add(common.slice(0, headEnd));
        }

        addSkip(bounded, common.slice(headEnd, tailStart));

        if (precedesChange) {
            bounded.add(common.slice(tailStart, length));
        }
    }

    private void boundChange(final List<Piece> bounded, final Change change) {

        final Range expectedRange = change.expected();
        final Range actualRange = change.actual();
        final int expectedKept = headLength(expectedCuts, expectedRange, CaptureLimits.MAX_LENGTH);
        final int actualKept = headLength(actualCuts, actualRange, CaptureLimits.MAX_LENGTH);

        bounded.add(new Change(expectedRange.slice(0, expectedKept), actualRange.slice(0, actualKept)));

        if (expectedKept < expectedRange.length() || actualKept < actualRange.length()) {
            bounded.add(new Skip(
                    expectedRange.slice(expectedKept, expectedRange.length()),
                    actualRange.slice(actualKept, actualRange.length())
            ));
        }
    }

    private static void addSkip(final List<Piece> bounded, final Common omitted) {
        bounded.add(new Skip(omitted.expected(), omitted.actual()));
    }

    /**
     * Obtains the length of the start of the supplied unchanged text that fits
     * within the supplied maximum, ending where both strings can be cut (see
     * {@link Cuts}).
     */
    private int headLength(final Common common, final int maximum) {
        return Cuts.keptLength(
                common.length(),
                maximum,
                kept -> isCut(common.expected().start() + kept, common.actual().start() + kept)
        );
    }

    /**
     * Obtains the length of the end of the supplied unchanged text that fits
     * within the supplied maximum, starting where both strings can be cut (see
     * {@link Cuts}).
     */
    private int tailLength(final Common common, final int maximum) {
        return Cuts.keptLength(
                common.length(),
                maximum,
                kept -> isCut(common.expected().end() - kept, common.actual().end() - kept)
        );
    }

    /**
     * Obtains the length of the start of the supplied range of a string that
     * fits within the supplied maximum, ending where the string can be cut (see
     * {@link Cuts}).
     */
    private static int headLength(final Cuts.Cursor cuts, final Range range, final int maximum) {
        return Cuts.keptLength(range.length(), maximum, kept -> cuts.isAllowed(range.start() + kept));
    }

    // ---- Splitting ----------------------------------------------------------

    /**
     * Splits the supplied pieces into the segments of each string. Both strings
     * receive an unchanged segment for the same stretch of text, in the same
     * order, even where only one string has a change between them (such as text
     * missing from the actual string), so that the strings can be aligned by
     * their unchanged segments.
     */
    private Diff.Pair split(final List<Piece> pieces, final int firstDiffIndex) {

        final List<Segment> expectedSegments = new ArrayList<>();
        final List<Segment> actualSegments = new ArrayList<>();

        for (final Piece piece : pieces) {
            switch (piece) {
                case Common(
                        final Range expectedRange, final Range actualRange
                ) -> addUnchanged(
                        expectedSegments,
                        actualSegments,
                        expectedRange.of(expected),
                        actualRange.of(actual)
                );
                case Change(
                        final Range expectedRange, final Range actualRange
                ) -> addChanged(
                        expectedSegments,
                        actualSegments,
                        expectedRange.of(expected),
                        actualRange.of(actual)
                );
                case Skip(
                        final Range expectedRange, final Range actualRange
                ) -> {
                    addOmitted(expectedSegments, expectedRange);
                    addOmitted(actualSegments, actualRange);
                }
            }
        }

        return Diff.pair(expectedSegments, actualSegments, firstDiffIndex);
    }

    private static void addOmitted(final List<Segment> segments, final Range range) {
        if (!range.isEmpty()) {
            segments.add(new Omitted(range.length()));
        }
    }

    private static void addUnchanged(
            final List<Segment> expected,
            final List<Segment> actual,
            final String expectedText,
            final String actualText
    ) {
        if (!expectedText.isEmpty()) {
            expected.add(new Same(expectedText));
            actual.add(new Same(actualText));
        }
    }

    private static void addChanged(
            final List<Segment> expected,
            final List<Segment> actual,
            final String expectedText,
            final String actualText
    ) {
        if (expectedText.isEmpty()) {
            actual.add(new Added(actualText));
        }
        else if (actualText.isEmpty()) {
            expected.add(new Removed(expectedText));
        }
        else {
            expected.add(new Updated(expectedText));
            actual.add(new Updated(actualText));
        }
    }
}
