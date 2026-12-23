package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.DiffContext.Markers;
import io.github.libzeal.zeal.logic.util.Cuts;

import java.util.Arrays;

/**
 * The escaped text of a diff, enclosed in quotes and with its changes enclosed
 * in markers, along with what is needed to wrap it: where the changes are,
 * since a line breaks inside a change only if it must, and where the spaces of
 * a change are kept rather than dropped; and how many characters of the
 * original string each part of the text stands for, so that the characters that
 * are not shown can be counted. Quotes and markers stand for no characters, and
 * an ellipsis stands for all of the characters that it leaves out.
 * <p>
 * Text is escaped only as far as wrapped lines can reach (see
 * {@link TextLayout#reach(int, int)}), so that a long diff is not escaped in
 * full only to be cut. The characters past the reach are only counted.
 *
 * @author Justin Albano
 */
final class MarkedText {

    private final String escaped;
    private final boolean isCut;
    private final int charactersCut;
    private final int[] spanStarts;
    private final int[] spanEnds;
    private final int spanCount;
    private final int[] pieceStarts;
    private final int[] pieceEnds;
    private final int[] pieceCharacters;
    private final boolean[] isEllipsis;
    private final int pieceCount;

    private MarkedText(final Builder builder) {
        this.escaped = builder.escaped.toString();
        this.isCut = builder.isCut;
        this.charactersCut = builder.charactersCut;
        this.spanStarts = builder.spanStarts;
        this.spanEnds = builder.spanEnds;
        this.spanCount = builder.spanCount;
        this.pieceStarts = builder.pieceStarts;
        this.pieceEnds = builder.pieceEnds;
        this.pieceCharacters = builder.pieceCharacters;
        this.isEllipsis = builder.isEllipsis;
        this.pieceCount = builder.pieceCount;
    }

    /**
     * Obtains the escaped text, which ends at the reach if it is cut.
     *
     * @return The escaped text.
     */
    String escaped() {
        return escaped;
    }

    /**
     * Checks if the escaped text was cut at the reach, short of the whole
     * text.
     *
     * @return True if the escaped text was cut; false otherwise.
     */
    boolean isCut() {
        return isCut;
    }

    /**
     * Finds the furthest position of the escaped text, at or before the
     * supplied position, at which a line can break, which is any position that
     * is not inside a change. A position inside a change gives the start of the
     * change.
     *
     * @param position
     *         The position.
     *
     * @return The furthest position at which a line can break.
     */
    int breakAtOrBefore(final int position) {

        // The last change that starts before the position is the only one that
        // can hold it, since changes do not overlap
        final int found = Arrays.binarySearch(spanStarts, 0, spanCount, position);
        final int span = found >= 0 ? found - 1 : -found - 2;

        return span < 0 || position >= spanEnds[span] ? position : spanStarts[span];
    }

    /**
     * Counts the characters of the original string that are not shown when the
     * escaped text is shown up to the supplied position, which must not be
     * inside an escape sequence. An ellipsis that is not shown whole counts all
     * of the characters that it leaves out.
     *
     * @param position
     *         The position of the escaped text up to which it is shown.
     *
     * @return The number of characters that are not shown.
     */
    int charactersAfter(final int position) {

        long count = charactersCut;

        for (int piece = pieceCount - 1; piece >= 0 && pieceEnds[piece] > position; piece--) {

            final int start = pieceStarts[piece];

            if (start >= position || isEllipsis[piece]) {
                count += pieceCharacters[piece];
            }
            else {

                final String shown = escaped.substring(start, position);

                count += pieceCharacters[piece] - Escaper.unescapedLength(shown, shown.length());
            }
        }

        return (int) Math.min(count, Integer.MAX_VALUE);
    }

    /**
     * Builds marked text, escaping each part of it as it is written, until the
     * reach.
     */
    static final class Builder implements DiffContext.Output {

        private final Markers markers;
        private final String quote;
        private final int reach;
        private final StringBuilder escaped = new StringBuilder();
        private boolean isCut = false;
        private int charactersCut = 0;
        private boolean isSpanOpen = false;
        private int[] spanStarts = new int[4];
        private int[] spanEnds = new int[4];
        private int spanCount = 0;
        private int[] pieceStarts = new int[8];
        private int[] pieceEnds = new int[8];
        private int[] pieceCharacters = new int[8];
        private boolean[] isEllipsis = new boolean[8];
        private int pieceCount = 0;

        /**
         * Creates a builder of text that is enclosed in the supplied quote,
         * whose changes are enclosed in the supplied markers, and which is
         * escaped up to the supplied reach.
         *
         * @param markers
         *         The markers.
         * @param quote
         *         The quote.
         * @param reach
         *         The number of characters of the escaped text that wrapped
         *         lines can reach (see {@link TextLayout#reach(int, int)}).
         */
        Builder(final Markers markers, final String quote, final int reach) {
            this.markers = markers;
            this.quote = quote;
            this.reach = reach;
            escaped.append(quote);
        }

        @Override
        public void text(final String text, final int start, final int end) {

            if (isCut) {
                charactersCut = Counts.sum(charactersCut, end - start);
                return;
            }

            // Each character escapes to at least one character, so no more
            // characters than the room left are needed to reach it
            final int room = Math.max(0, reach - escaped.length());
            final int shownEnd = end - start <= room ? end : Cuts.atOrBefore(text, start, start + room);

            if (shownEnd > start) {

                final int escapedStart = escaped.length();
                final boolean isWhole = start == 0 && shownEnd == text.length();

                escaped.append(Escaper.escape(isWhole ? text : text.substring(start, shownEnd)));
                addPiece(escapedStart, shownEnd - start, false);
            }

            if (shownEnd < end) {
                isCut = true;
                charactersCut = Counts.sum(charactersCut, end - shownEnd);
            }
        }

        @Override
        public void omitted(final int count, final boolean isShown) {

            if (isCut) {
                charactersCut = Counts.sum(charactersCut, count);
            }
            else if (isShown) {

                final int escapedStart = escaped.length();

                escaped.append(TextLayout.ELLIPSIS);
                addPiece(escapedStart, count, true);
            }
            else {

                // The characters are left out next to the last ellipsis, which
                // stands for them as well
                pieceCharacters[pieceCount - 1] = Counts.sum(pieceCharacters[pieceCount - 1], count);
            }
        }

        @Override
        public boolean open() {

            if (!isCut) {

                if (spanCount == spanStarts.length) {
                    spanStarts = Arrays.copyOf(spanStarts, 2 * spanCount);
                    spanEnds = Arrays.copyOf(spanEnds, 2 * spanCount);
                }

                spanStarts[spanCount] = escaped.length();
                escaped.append(markers.open());
                isSpanOpen = true;
            }

            return true;
        }

        @Override
        public void close() {

            if (!isCut) {
                escaped.append(markers.close());
            }

            endSpan();
        }

        private void endSpan() {
            if (isSpanOpen) {
                spanEnds[spanCount++] = escaped.length();
                isSpanOpen = false;
            }
        }

        private void addPiece(final int start, final int characters, final boolean isEllipsis) {

            if (pieceCount == pieceStarts.length) {
                pieceStarts = Arrays.copyOf(pieceStarts, 2 * pieceCount);
                pieceEnds = Arrays.copyOf(pieceEnds, 2 * pieceCount);
                pieceCharacters = Arrays.copyOf(pieceCharacters, 2 * pieceCount);
                this.isEllipsis = Arrays.copyOf(this.isEllipsis, 2 * pieceCount);
            }

            pieceStarts[pieceCount] = start;
            pieceEnds[pieceCount] = escaped.length();
            pieceCharacters[pieceCount] = characters;
            this.isEllipsis[pieceCount] = isEllipsis;
            pieceCount++;
        }

        /**
         * Builds the marked text, closing its quote unless it was cut. A change
         * that was cut ends where the text ends.
         *
         * @return The marked text.
         */
        MarkedText build() {

            if (!isCut) {
                escaped.append(quote);
            }

            endSpan();

            return new MarkedText(this);
        }
    }
}
