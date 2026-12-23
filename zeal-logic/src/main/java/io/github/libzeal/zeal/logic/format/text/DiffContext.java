package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Omitted;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Same;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Segment;
import io.github.libzeal.zeal.logic.util.Cuts;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.IntPredicate;

/**
 * Chooses how much of the unchanged text of a {@link Diff} is shown around its
 * changes. Unchanged text is cut to the context next to each change, and the
 * rest is left out and shown as an ellipsis, unless fewer than
 * {@value #MIN_OMITTED} characters would be left out, since an ellipsis would
 * then save almost nothing.
 * <p>
 * For example, with a context of {@value #DEFAULT_CONTEXT} characters, an
 * unchanged start of 26 characters would leave out only 6, so it is kept:
 * <pre>
 * "The quick brown fox jumps far"
 * "The quick brown fox jumps low"
 * </pre>
 * An unchanged start of 44 characters leaves out 24, so only its last
 * {@value #DEFAULT_CONTEXT} characters are kept:
 * <pre>
 * "...s over the lazy dog far"
 * "...s over the lazy dog low"
 * </pre>
 *
 * @author Justin Albano
 */
final class DiffContext {

    /**
     * The number of unchanged characters shown on each side of a change, unless
     * a formatter chooses another context.
     */
    static final int DEFAULT_CONTEXT = 20;
    private static final int MIN_OMITTED = 10;
    private static final String ELLIPSIS = TextLayout.ELLIPSIS;

    private DiffContext() {
    }

    /**
     * Finds where to cut unchanged text to the supplied context at its start
     * (if it follows a change) and at its end (if it precedes a change).
     *
     * @param length
     *         The length of the unchanged text.
     * @param isAllowed
     *         Checks if the unchanged text can be cut at a position (see
     *         {@link Cuts}).
     * @param followsChange
     *         True if the unchanged text follows a change; false otherwise.
     * @param precedesChange
     *         True if the unchanged text precedes a change; false otherwise.
     * @param context
     *         The number of unchanged characters shown on each side of a
     *         change.
     *
     * @return The cut, or an empty optional if the unchanged text is shown in
     * full, since it is not next to a change or too few characters would be
     * left out.
     */
    static Optional<Cut> cut(
            final int length,
            final IntPredicate isAllowed,
            final boolean followsChange,
            final boolean precedesChange,
            final int context
    ) {

        // Text that is not next to a change has no context to keep, and is
        // only left out next to a change
        if (!followsChange && !precedesChange) {
            return Optional.empty();
        }

        final int headEnd = followsChange ? headLength(length, isAllowed, context) : 0;
        final int tailStart = precedesChange ? length - tailLength(headEnd, length, isAllowed, context) : length;

        if (tailStart - headEnd < MIN_OMITTED) {
            return Optional.empty();
        }

        return Optional.of(new Cut(headEnd, tailStart));
    }

    /**
     * Obtains the text of the supplied description as it is shown by itself,
     * rather than next to the other description of its pair, with the unchanged
     * text of a diff cut to the {@value #DEFAULT_CONTEXT} characters next to
     * each change.
     *
     * @param description
     *         The description.
     *
     * @return The text of the description.
     */
    static String text(final Description description) {
        return switch (description) {
            case final Diff diff -> text(diff, nextToChanges(diff));
            case final Description.Negated negated ->
                    DescribedValue.NOT_OPEN + text(negated.negated()) + DescribedValue.NOT_CLOSE;
            default -> description.text();
        };
    }

    /**
     * Obtains the texts of the supplied expected and actual descriptions, as
     * {@link #text(Description)} does for each, but cutting a pair of diffs by
     * the changes of both diffs. A diff by itself cannot tell that its start or
     * end is next to a change that only the other diff holds, such as text
     * added to the end of the actual string. A diff inside a negated
     * description (such as {@code not[...]}) still counts as part of the pair.
     *
     * @param expected
     *         The expected description.
     * @param actual
     *         The actual description.
     *
     * @return The texts of the expected and actual descriptions.
     */
    static Texts texts(final Description expected, final Description actual) {

        if (diffOf(expected) instanceof final Diff expectedDiff
                && diffOf(actual) instanceof final Diff actualDiff
                && Diff.isPair(expectedDiff, actualDiff)) {

            final NextToChanges nextToChanges = nextToChanges(expectedDiff, actualDiff);

            return new Texts(text(expected, nextToChanges), text(actual, nextToChanges));
        }

        return new Texts(text(expected), text(actual));
    }

    private static @Nullable Diff diffOf(final Description description) {
        return switch (description) {
            case final Diff diff -> diff;
            case final Description.Negated negated -> diffOf(negated.negated());
            default -> null;
        };
    }

    private static String text(final Description description, final NextToChanges nextToChanges) {
        return switch (description) {
            case final Diff diff -> text(diff, nextToChanges);
            case final Description.Negated negated ->
                    DescribedValue.NOT_OPEN + text(negated.negated(), nextToChanges) + DescribedValue.NOT_CLOSE;
            default -> description.text();
        };
    }

    /**
     * The texts of a pair of descriptions, as they are shown by themselves.
     *
     * @param expected
     *         The text of the expected description.
     * @param actual
     *         The text of the actual description.
     */
    record Texts(String expected, String actual) {
    }

    /**
     * Which unchanged segments of a diff follow and precede a change, by the
     * order of the unchanged segment among the unchanged segments, which is the
     * same in both diffs of a pair.
     *
     * @param follows
     *         Whether each unchanged segment follows a change.
     * @param precedes
     *         Whether each unchanged segment precedes a change.
     */
    private record NextToChanges(boolean[] follows, boolean[] precedes) {
    }

    /**
     * Finds which unchanged segments of the supplied diff are next to a change.
     * Without the other diff of its pair, unchanged text is next to a change if
     * a removed, added, or updated segment is next to it, or if another
     * unchanged segment is, since the other diff has a change between them.
     */
    private static NextToChanges nextToChanges(final Diff diff) {

        final List<Segment> segments = diff.segments();
        final int count = (int) segments.stream().filter(Same.class::isInstance).count();
        final boolean[] follows = new boolean[count];
        final boolean[] precedes = new boolean[count];
        int same = 0;

        for (int i = 0; i < segments.size(); i++) {
            if (segments.get(i) instanceof Same) {
                follows[same] = isNextToChange(segments, i, -1);
                precedes[same] = isNextToChange(segments, i, 1);
                same++;
            }
        }

        return new NextToChanges(follows, precedes);
    }

    /**
     * Finds which unchanged segments of the supplied pair are next to a change,
     * which is a stretch between two unchanged segments in which either diff
     * has a removed, added, or updated segment.
     */
    private static NextToChanges nextToChanges(final Diff expected, final Diff actual) {

        final List<Boolean> isChangeBefore = new ArrayList<>();
        final List<Segment> expectedSegments = expected.segments();
        final List<Segment> actualSegments = actual.segments();
        int i = 0;
        int j = 0;

        // Each unchanged segment is recorded with whether a change comes just
        // before it, and the stretch after the last one is recorded last
        boolean isMarked = false;

        while (i < expectedSegments.size() || j < actualSegments.size()) {

            if (i < expectedSegments.size() && j < actualSegments.size()
                    && expectedSegments.get(i) instanceof Same
                    && actualSegments.get(j) instanceof Same) {

                isChangeBefore.add(isMarked);
                isMarked = false;
                i++;
                j++;
                continue;
            }

            while (i < expectedSegments.size() && !(expectedSegments.get(i) instanceof Same)) {
                isMarked |= !(expectedSegments.get(i++) instanceof Omitted);
            }

            while (j < actualSegments.size() && !(actualSegments.get(j) instanceof Same)) {
                isMarked |= !(actualSegments.get(j++) instanceof Omitted);
            }
        }

        final int count = isChangeBefore.size();
        final boolean[] follows = new boolean[count];
        final boolean[] precedes = new boolean[count];

        for (int same = 0; same < count; same++) {
            follows[same] = isChangeBefore.get(same);
            precedes[same] = same + 1 < count ? isChangeBefore.get(same + 1) : isMarked;
        }

        return new NextToChanges(follows, precedes);
    }

    /**
     * Obtains the text of the supplied diff, with its unchanged text cut to the
     * {@value #DEFAULT_CONTEXT} characters next to each change.
     */
    private static String text(final Diff diff, final NextToChanges nextToChanges) {

        // Consecutive text left out is shown as a single ellipsis
        final StringBuilder text = new StringBuilder();
        boolean endsWithOmitted = false;
        int same = 0;

        for (final Segment segment : diff.segments()) {

            if (segment instanceof Same(final String unchanged)) {

                final Cuts.Cursor cuts = Cuts.cursor(unchanged, 0);
                final Optional<Cut> cut = cut(
                        unchanged.length(),
                        cuts::isAllowed,
                        nextToChanges.follows()[same],
                        nextToChanges.precedes()[same],
                        DEFAULT_CONTEXT
                );

                same++;

                if (cut.isEmpty()) {
                    text.append(unchanged);
                    endsWithOmitted = false;
                    continue;
                }

                text.append(unchanged, 0, cut.get().headEnd());

                if (cut.get().headEnd() > 0 || !endsWithOmitted) {
                    text.append(ELLIPSIS);
                }

                text.append(unchanged, cut.get().tailStart(), unchanged.length());
                endsWithOmitted = cut.get().tailStart() == unchanged.length();
            }
            else if (segment instanceof Omitted) {

                if (!endsWithOmitted) {
                    text.append(ELLIPSIS);
                }

                endsWithOmitted = true;
            }
            else {
                text.append(segment.text());
                endsWithOmitted = false;
            }
        }

        return text.toString();
    }

    /**
     * Checks if the unchanged segment at the supplied index is next to a change
     * in the supplied direction (-1 for before it, 1 for after it). Text left
     * out between them is skipped, but unchanged text left out between two
     * unchanged segments is not a change.
     */
    private static boolean isNextToChange(final List<Segment> segments, final int index, final int direction) {

        int i = index + direction;
        boolean isAcrossOmitted = false;

        while (i >= 0 && i < segments.size() && segments.get(i) instanceof Omitted) {
            i += direction;
            isAcrossOmitted = true;
        }

        if (i < 0 || i >= segments.size()) {
            return false;
        }

        return !(segments.get(i) instanceof Same) || !isAcrossOmitted;
    }

    private static int headLength(final int length, final IntPredicate isAllowed, final int context) {

        if (length <= context) {
            return length;
        }

        int kept = context;

        while (kept > 0 && !isAllowed.test(kept)) {
            kept--;
        }

        return kept;
    }

    private static int tailLength(final int start, final int length, final IntPredicate isAllowed, final int context) {

        if (length - start <= context) {
            return length - start;
        }

        int kept = context;

        while (kept > 0 && !isAllowed.test(length - kept)) {
            kept--;
        }

        return kept;
    }

    /**
     * Where unchanged text is cut: the start of the text is kept up to the head
     * end, and the end of the text from the tail start, leaving out the
     * characters between them.
     *
     * @param headEnd
     *         The end of the start of the text that is kept.
     * @param tailStart
     *         The start of the end of the text that is kept.
     */
    record Cut(int headEnd, int tailStart) {

        /**
         * Obtains the number of characters left out.
         *
         * @return The number of characters left out.
         */
        int omitted() {
            return tailStart - headEnd;
        }
    }
}
