package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.describe.Cuts;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Omitted;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Same;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Segment;

import java.util.ArrayList;
import java.util.List;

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
record DiffExcerpt(List<Piece> pieces) {

    /**
     * The number of unchanged characters shown on each side of a change, unless
     * a formatter chooses another context.
     */
    static final int DEFAULT_CONTEXT = 20;
    private static final int MIN_OMITTED = 10;

    static DiffExcerpt of(final Diff diff, final int context) {
        return of(diff, changedStretches(diff), context);
    }

    static Pair between(final Diff expected, final Diff actual, final int context) {

        final boolean[] changed = changedStretches(expected, actual);

        return new Pair(of(expected, changed, context), of(actual, changed, context));
    }

    private static DiffExcerpt of(final Diff diff, final boolean[] changed, final int context) {

        final List<Piece> pieces = new ArrayList<>();
        List<Unmarked> stretch = new ArrayList<>();
        int index = 0;

        for (final Segment segment : diff.segments()) {
            switch (segment) {
                case Same(final String unchanged) -> {

                    addStretch(pieces, stretch, changed[index]);
                    addUnchanged(pieces, unchanged, changed[index], changed[index + 1], context);

                    stretch = new ArrayList<>();
                    index++;
                }
                case Omitted(final int count) -> addLeftOut(stretch, count);
                case final Diff.Captured captured -> stretch.add(new Text(captured.text()));
            }
        }

        addStretch(pieces, stretch, changed[index]);

        return new DiffExcerpt(pieces);
    }

    private static void addStretch(
            final List<Piece> pieces,
            final List<Unmarked> stretch,
            final boolean isChanged
    ) {

        if (isChanged) {
            pieces.add(new Change(stretch));
            return;
        }

        for (final Unmarked piece : stretch) {
            switch (piece) {
                case final Text text -> pieces.add(text);
                case LeftOut(final long count) -> addLeftOut(pieces, count);
            }
        }
    }

    private static void addUnchanged(
            final List<Piece> pieces,
            final String unchanged,
            final boolean followsChange,
            final boolean precedesChange,
            final int context
    ) {

        final int length = unchanged.length();

        if (!followsChange && !precedesChange) {
            pieces.add(new Text(unchanged));
            return;
        }

        final Cuts.Cursor cuts = Cuts.cursor(unchanged, 0);
        final int headEnd = followsChange ? Cuts.keptLength(length, context, cuts::isAllowed) : 0;
        final int tailStart = precedesChange ?
                length - Cuts.keptLength(length - headEnd, context, kept -> cuts.isAllowed(length - kept)) :
                length;

        if (tailStart - headEnd < MIN_OMITTED) {
            pieces.add(new Text(unchanged));
            return;
        }

        if (headEnd > 0) {
            pieces.add(new Text(unchanged.substring(0, headEnd)));
        }

        addLeftOut(pieces, tailStart - headEnd);

        if (tailStart < length) {
            pieces.add(new Text(unchanged.substring(tailStart)));
        }
    }

    private static void addLeftOut(final List<? super Unmarked> pieces, final long count) {

        // Text left out next to other text that was left out, such as when it
        // was captured, is left out as one
        if (!pieces.isEmpty() && pieces.getLast() instanceof LeftOut(final long before)) {
            pieces.set(pieces.size() - 1, new LeftOut(before + count));
        }
        else {
            pieces.add(new LeftOut(count));
        }
    }

    /**
     * Finds which stretches of the supplied diff hold a change. A stretch is
     * the text before, between, or after the unchanged segments, so a diff with
     * {@code n} unchanged segments has {@code n + 1} stretches. Without the
     * other diff of its pair, a stretch holds a change if it holds a removed,
     * added, or updated segment, or if it is empty and between two unchanged
     * segments, since the other diff then has a change there.
     */
    private static boolean[] changedStretches(final Diff diff) {

        final List<Segment> segments = diff.segments();
        final boolean[] changed = new boolean[sameCount(segments) + 1];
        int stretch = 0;
        boolean isEmpty = true;

        for (final Segment segment : segments) {
            if (segment instanceof Same) {
                changed[stretch] |= isEmpty && stretch > 0;
                stretch++;
                isEmpty = true;
            }
            else {
                changed[stretch] |= !(segment instanceof Omitted);
                isEmpty = false;
            }
        }

        return changed;
    }

    /**
     * Finds which stretches of the supplied pair hold a change (see
     * {@link #changedStretches(Diff)}), which is a stretch in which either diff
     * has a removed, added, or updated segment. Both diffs of a pair hold the
     * same number of unchanged segments, so their stretches line up.
     */
    private static boolean[] changedStretches(final Diff expected, final Diff actual) {

        final List<Segment> expectedSegments = expected.segments();
        final List<Segment> actualSegments = actual.segments();
        final boolean[] changed = new boolean[sameCount(expectedSegments) + 1];
        int i = 0;
        int j = 0;

        for (int stretch = 0; stretch < changed.length; stretch++) {

            while (i < expectedSegments.size() && !(expectedSegments.get(i) instanceof Same)) {
                changed[stretch] |= !(expectedSegments.get(i++) instanceof Omitted);
            }

            while (j < actualSegments.size() && !(actualSegments.get(j) instanceof Same)) {
                changed[stretch] |= !(actualSegments.get(j++) instanceof Omitted);
            }

            i++;
            j++;
        }

        return changed;
    }

    private static int sameCount(final List<Segment> segments) {

        int count = 0;

        for (final Segment segment : segments) {
            if (segment instanceof Same) {
                count++;
            }
        }

        return count;
    }

    record Pair(DiffExcerpt expected, DiffExcerpt actual) {
    }

    sealed interface Piece permits Unmarked, Change {
    }

    sealed interface Unmarked extends Piece permits Text, LeftOut {
    }

    record Text(String text) implements Unmarked {
    }

    record LeftOut(long count) implements Unmarked {
    }

    record Change(List<Unmarked> pieces) implements Piece {
    }
}
