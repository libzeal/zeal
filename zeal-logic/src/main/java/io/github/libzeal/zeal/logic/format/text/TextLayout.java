package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.Lines.EscapedLinedBuilder;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * A utility class that fits text within a width, by escaping, cutting, and
 * wrapping it. Text is fitted either onto a single line (such as a name in the
 * evaluation tree) or onto multiple lines (such as an expected or actual
 * value), with captions counting what was left out (if any).
 *
 * @author Justin Albano
 */
final class TextLayout {

    static final String ELLIPSIS = Truncation.ELLIPSIS;

    private TextLayout() {
    }

    /**
     * The result of wrapping text onto multiple lines.
     *
     * @param lines
     *         The wrapped lines. If the text was truncated, the last line ends
     *         with an ellipsis.
     * @param hiddenCharacters
     *         The number of characters that were left out because the text did
     *         not fit within the maximum number of lines, counted as they were
     *         before the text was escaped.
     */
    record Wrapped(List<String> lines, int hiddenCharacters) {

        /**
         * Creates the result of wrapping text.
         *
         * @param lines
         *         The wrapped lines. If the text was truncated, the last line
         *         ends with an ellipsis.
         * @param hiddenCharacters
         *         The number of characters that were left out because the text
         *         did not fit within the maximum number of lines, counted as
         *         they were before the text was escaped.
         *
         * @throws NullPointerException
         *         The supplied lines are {@code null} or contain a {@code null}
         *         line.
         */
        Wrapped {
            lines = List.copyOf(lines);
        }

        /**
         * Checks if the text was truncated (whether any characters were left
         * out because the text did not fit within the maximum number of
         * lines).
         *
         * @return True if the text was truncated; false otherwise.
         */
        boolean isTruncated() {
            return hiddenCharacters > 0;
        }

        /**
         * Obtains the lines, followed by a caption counting the hidden
         * characters (if any). For example:
         * <pre>{@code
         * the first line of the value
         * the second line of the value...
         * (+240 characters)
         * }</pre>
         *
         * @return The lines and caption.
         */
        Lines linesWithCaption() {
            return withCaption(lines, isTruncated() ? caption(hiddenCharacters, "character", "characters") : null);
        }
    }

    /**
     * The result of wrapping the items of a sequence or map.
     *
     * @param lines
     *         The wrapped lines.
     * @param hiddenItems
     *         The number of items that are not shown, either because they were
     *         left out when the value was captured or because they did not fit
     *         within the maximum number of lines.
     *
     * @see #wrapItems(List, String, String, int, int, int)
     */
    record WrappedItems(List<String> lines, int hiddenItems) {

        /**
         * Creates the result of wrapping items.
         *
         * @param lines
         *         The wrapped lines.
         * @param hiddenItems
         *         The number of items that are not shown.
         *
         * @throws NullPointerException
         *         The supplied lines are {@code null} or contain a {@code null}
         *         line.
         */
        WrappedItems {
            lines = List.copyOf(lines);
        }

        /**
         * Obtains the lines, followed by a caption counting the hidden items
         * (if any), such as {@code (+21 more)}.
         *
         * @return The lines and caption.
         */
        Lines linesWithCaption() {
            return withCaption(lines, hiddenItems > 0 ? Truncation.caption(hiddenItems, "more") : null);
        }
    }

    /**
     * Creates lines from the supplied wrapped lines, followed by the supplied
     * caption, if there is one.
     *
     * @param lines
     *         The wrapped lines.
     * @param caption
     *         The caption, or {@code null} if there is none.
     *
     * @return The lines.
     */
    private static Lines withCaption(final List<String> lines, final @Nullable String caption) {

        // The lines were escaped when they were wrapped, and the caption only
        // holds a count and a label, so both are trusted as escaped
        final EscapedLinedBuilder builder = Lines.builder(lines.size() + 1);

        for (final String line : lines) {
            builder.add(Escaped.trusted(line));
        }

        if (caption != null) {
            builder.add(Escaped.trusted(caption));
        }

        return builder.build();
    }

    // ---- Single lines -------------------------------------------------------

    /**
     * Fits a name or line within the supplied width, escaping it and cutting it
     * at the end if it is too long. The ellipsis always marks where text was
     * left out, and any spaces before it are removed, so that the ellipsis is
     * never separated from the text it follows. Brackets are not closed, since
     * closing them could make a cut name look whole.
     * <p>
     * For example, fitting within a width of {@code 20}:
     * <pre>{@code
     * isEqualTo[Order[id=2, status=OPEN]]  ->  isEqualTo[Order[i...
     * }</pre>
     * Or:
     * <pre>{@code
     * line one
     * line two                             ->  line one\nline two
     * }</pre>
     *
     * @param text
     *         The text to fit.
     * @param width
     *         The maximum width of the result.
     *
     * @return The escaped text, cut to fit within the supplied width.
     */
    static Escaped fit(final String text, final int width) {

        final int available = Block.width(width);

        // Only as much of the text is escaped as can be shown, so that long
        // text is not escaped in full only to be cut
        final String escaped = Escaper.escapeStart(text, available);

        if (escaped.length() <= available) {
            return Escaped.trusted(escaped);
        }

        return Escaped.trusted(beforeEnding(escaped, available, ELLIPSIS) + ELLIPSIS);
    }

    /**
     * Cuts the supplied escaped line short enough to be followed by the
     * supplied ending within the supplied width, without splitting a character
     * or an escape sequence, and drops the spaces that the cut line ends with.
     * For example, cutting {@code "Sam\nGamgee"} to be followed by
     * {@code "..."} within a width of {@code 7} gives {@code "Sam"} rather than
     * {@code "Sam\"}.
     *
     * @param line
     *         The escaped line.
     * @param width
     *         The width that the cut line and the ending must fit within.
     * @param ending
     *         The ending that follows the cut line, such as an ellipsis.
     *
     * @return The cut line, without the ending, which is empty if the first
     * character of the line does not fit.
     */
    private static String beforeEnding(final String line, final int width, final String ending) {
        return TextBreaks.cut(line, width - ending.length()).stripTrailing();
    }

    // ---- Multiple lines -----------------------------------------------------

    /**
     * Escapes the supplied text and wraps it onto lines of up to the supplied
     * width, breaking at spaces and semicolons where possible, so that words
     * are not split. If the text needs more than the maximum number of lines,
     * the last line ends with an ellipsis and the characters that were left out
     * are counted.
     *
     * @param text
     *         The text to wrap.
     * @param width
     *         The maximum width of each line.
     * @param maxLines
     *         The maximum number of lines.
     *
     * @return The wrapped text. Empty text is wrapped onto a single, empty
     * line.
     *
     * @see Wrapped#hiddenCharacters()
     */
    static Wrapped wrap(final String text, final int width, final int maxLines) {
        return wrap(text, width, maxLines, 0);
    }

    /**
     * Wraps the supplied text (see {@link #wrap(String, int, int)}), which is
     * the start of a longer text: the supplied number of characters, which
     * follow the text, were left out before it was wrapped. If any characters
     * were left out, the last line ends with an ellipsis, even if the whole of
     * the supplied text is shown, and the characters left out are counted as
     * hidden.
     *
     * @param text
     *         The text to wrap.
     * @param width
     *         The maximum width of each line.
     * @param maxLines
     *         The maximum number of lines.
     * @param omitted
     *         The number of characters that follow the text, which were left
     *         out before it was wrapped.
     *
     * @return The wrapped text.
     */
    static Wrapped wrap(final String text, final int width, final int maxLines, final int omitted) {

        final EscapedText source = new EscapedText(text, reach(width, maxLines));

        return wrap(source, Block.width(width), maxLines, omitted, omitted > 0);
    }

    /**
     * Finds how far wrapped lines reach into the escaped text: at most their
     * widths and the spaces at which they break, along with an ellipsis and the
     * space before it. Text past the reach is never shown.
     *
     * @param width
     *         The maximum width of each line.
     * @param maxLines
     *         The maximum number of lines.
     *
     * @return The number of characters of the escaped text that the lines
     * reach.
     */
    static int reach(final int width, final int maxLines) {

        final long reach = (long) maxLines * (Block.width(width) + 1) + ELLIPSIS.length() + 2;

        return (int) Math.min(Integer.MAX_VALUE / 2, reach);
    }

    /**
     * Wraps the supplied text, which is already escaped, as
     * {@link #wrap(String, int, int)} does, but preferring to break lines where
     * the supplied check allows, and counting hidden characters with the
     * supplied count rather than as the characters of the text. A line that
     * cannot break where the check allows breaks where it does not, but the
     * spaces there are kept at the start of the next line rather than dropped.
     * For example, the changes of a diff are kept whole if they fit on a line,
     * and never lose their spaces.
     *
     * @param escaped
     *         The escaped text to wrap, which is either the whole text or at
     *         least as far as the lines reach (see {@link #reach(int, int)}).
     * @param isCut
     *         True if the escaped text is cut short of the whole text, in which
     *         case the last line ends with an ellipsis, even if all of the
     *         supplied text is shown; false otherwise.
     * @param width
     *         The maximum width of each line.
     * @param maxLines
     *         The maximum number of lines.
     * @param breakAtOrBefore
     *         The furthest position of the escaped text, at or before a
     *         position, at which a line can break.
     * @param charactersAfter
     *         The count of the characters that are hidden if the escaped text
     *         is shown up to a position.
     *
     * @return The wrapped text.
     */
    static Wrapped wrapEscaped(
            final String escaped,
            final boolean isCut,
            final int width,
            final int maxLines,
            final IntUnaryOperator breakAtOrBefore,
            final IntUnaryOperator charactersAfter
    ) {

        final EscapedText source = new EscapedText(escaped, breakAtOrBefore, charactersAfter);

        return wrap(source, Block.width(width), maxLines, 0, isCut);
    }

    private static Wrapped wrap(
            final EscapedText source,
            final int available,
            final int maxLines,
            final int omitted,
            final boolean isCut
    ) {

        final Flow.Result flowed = Flow.lines(source, available, maxLines);
        final List<String> lines = new ArrayList<>(Math.max(1, flowed.count()));

        for (int i = 0; i < flowed.count(); i++) {
            lines.add(source.substring(flowed.start(i), flowed.end(i)));
        }

        if (lines.isEmpty()) {
            lines.add("");
        }

        if (!isCut && source.isEnd(flowed.remaining())) {
            return new Wrapped(lines, 0);
        }

        // The last shown line ends with an ellipsis, which must also fit within
        // the width. Every character after the last one shown is hidden,
        // including a space dropped before a line that is left with only the
        // ellipsis.
        final int last = lines.size() - 1;
        final String shortened = beforeEnding(lines.getLast(), available, ELLIPSIS);
        final int shownEnd = !shortened.isEmpty() ? flowed.start(last) + shortened.length() :
                last > 0 ? flowed.end(last - 1) :
                        0;

        lines.set(last, shortened + ELLIPSIS);

        return new Wrapped(lines, Counts.sum(source.charactersAfter(shownEnd), omitted));
    }

    /**
     * Text to wrap, which is escaped only as far as its lines reach, so that
     * long text is not escaped in full only to be cut. Positions are those of
     * the escaped text.
     */
    private static final class EscapedText implements Flow.Source {

        private final String text;
        private final IntUnaryOperator breakAtOrBefore;
        private final @Nullable IntUnaryOperator charactersAfter;
        private String escaped;
        private boolean isComplete;

        /**
         * Creates text to wrap, which is escaped as far as the supplied reach
         * at first, and further only if the lines need more.
         *
         * @param text
         *         The text, before it is escaped.
         * @param reach
         *         How far to escape the text at first.
         */
        private EscapedText(final String text, final int reach) {

            this.text = text;
            this.breakAtOrBefore = position -> position;
            this.charactersAfter = null;
            this.escaped = Escaper.escapeStart(text, reach);
            this.isComplete = escaped.length() <= reach;
        }

        /**
         * Creates text to wrap that is already escaped, which prefers to break
         * where the supplied search allows, and whose hidden characters are
         * counted by the supplied count.
         *
         * @param escaped
         *         The escaped text.
         * @param breakAtOrBefore
         *         The furthest position, at or before a position, at which a
         *         line can break.
         * @param charactersAfter
         *         The count of the characters that are hidden if the text is
         *         shown up to a position.
         */
        private EscapedText(
                final String escaped,
                final IntUnaryOperator breakAtOrBefore,
                final IntUnaryOperator charactersAfter
        ) {
            this.text = escaped;
            this.breakAtOrBefore = breakAtOrBefore;
            this.charactersAfter = charactersAfter;
            this.escaped = escaped;
            this.isComplete = true;
        }

        /**
         * Obtains the escaped text, escaped at least as far as the supplied
         * length, or whole if it is shorter. Text that is escaped only in part
         * is longer than the length it was escaped to.
         *
         * @param needed
         *         The length that the escaped text must reach, if the text is
         *         that long.
         *
         * @return The escaped text.
         */
        private String escaped(final int needed) {

            while (!isComplete && escaped.length() < needed) {

                final int length = Math.max(needed, 2 * escaped.length());

                escaped = Escaper.escapeStart(text, length);
                isComplete = escaped.length() <= length;
            }

            return escaped;
        }

        /**
         * Counts the characters of the text, before it was escaped, that come
         * after the supplied position of the escaped text. Each escape sequence
         * counts as the single character that it stands for.
         *
         * @param position
         *         The position of the escaped text, which must not be inside an
         *         escape sequence.
         *
         * @return The number of characters after the position.
         */
        private int charactersAfter(final int position) {
            return charactersAfter != null ?
                    charactersAfter.applyAsInt(position) :
                    text.length() - Escaper.unescapedLength(escaped(position), position);
        }

        private String substring(final int start, final int end) {
            return escaped(end).substring(start, end);
        }

        @Override
        public boolean isEnd(final int position) {
            return position >= escaped(position + 1).length() && isComplete;
        }

        @Override
        public int fitEnd(final int start, final int width) {

            final int limit = (int) Math.min(Integer.MAX_VALUE - 2, (long) start + width);

            return Math.min(limit, escaped(limit + 1).length());
        }

        @Override
        public int lastBreak(final int start, final int limit) {

            // A line that cannot break where it is allowed still breaks where
            // it is not, rather than being split inside a word
            final String escaped = escaped(limit + ELLIPSIS.length() + 1);
            final int last = TextBreaks.lastBreak(escaped, start, limit);
            int end = last;

            while (end > start && breakAtOrBefore.applyAsInt(end) != end) {
                end = TextBreaks.lastBreak(escaped, start, breakAtOrBefore.applyAsInt(end));
            }

            return end > start ? end : last;
        }

        @Override
        public int gapEnd(final int position) {

            // Spaces at which a line cannot break are part of the text, so
            // they are kept on the next line rather than dropped
            if (breakAtOrBefore.applyAsInt(position) != position) {
                return position;
            }

            int end = position;

            // The run of spaces may continue past the part that is escaped
            do {
                final String escaped = escaped(end + 1);

                end = TextBreaks.spacesEnd(escaped, end, escaped.length());
            } while (end == escaped.length() && !isComplete);

            return end;
        }

        @Override
        public int split(final int start, final int limit) {

            // Whether the text can be cut at a position depends on the char
            // after it, and a character that is wider than the line is taken
            // whole, so the text is escaped further until the cut is known
            String escaped = escaped(limit + 1);
            int end = TextBreaks.lineEnd(escaped, start, limit);

            while (end >= escaped.length() && !isComplete) {
                escaped = escaped(2 * escaped.length());
                end = TextBreaks.lineEnd(escaped, start, limit);
            }

            return end;
        }
    }

    // ---- Items --------------------------------------------------------------

    /**
     * Wraps the items of a sequence or map, such as the elements of a list,
     * within the supplied width. Lines break only between items, so that each
     * item is kept whole, unless a single item is wider than a line by itself,
     * in which case that item is wrapped like text (see
     * {@link #wrap(String, int, int)}). The items are separated by commas and
     * enclosed in the supplied brackets, such as:
     * <pre>{@code
     * [Order[id=1, status=OPEN], Order[id=2, status=OPEN],
     *  Order[id=3, status=CLOSED], ...]
     * }</pre>
     * If not every item fits within the maximum number of lines, the last line
     * ends with an ellipsis and the closing bracket, and the items that are not
     * shown are counted, along with any items left out when the value was
     * captured.
     *
     * @param items
     *         The plain-text forms of the items.
     * @param open
     *         The opening bracket, such as {@code [}.
     * @param close
     *         The closing bracket, such as {@code ]}.
     * @param omitted
     *         The number of items left out when the value was captured.
     * @param width
     *         The maximum width of each line.
     * @param maxLines
     *         The maximum number of lines.
     *
     * @return The wrapped items.
     */
    static WrappedItems wrapItems(
            final List<String> items,
            final String open,
            final String close,
            final int omitted,
            final int width,
            final int maxLines
    ) {

        final int available = Block.width(width);

        final ItemText source = new ItemText(pieces(items, open, close, omitted));
        final Flow.Result flowed = Flow.lines(source, available, Math.max(1, maxLines));
        final int lastLine = flowed.count() - 1;
        final List<String> lines = new ArrayList<>(flowed.count());

        for (int i = 0; i < lastLine; i++) {
            lines.add(source.substring(flowed.start(i), flowed.end(i)));
        }

        final int remaining = flowed.remaining();
        final int shownItems = Math.min(source.piecesBefore(remaining), items.size());
        String line = source.substring(flowed.start(lastLine), flowed.end(lastLine));

        // An item that did not fit within the maximum number of lines ends
        // with an ellipsis, as text does
        if (source.isWithinPiece(remaining)) {

            lines.add(beforeEnding(line, available, ELLIPSIS) + ELLIPSIS);

            return new WrappedItems(lines, Counts.sum(items.size() - shownItems, omitted));
        }

        // The last line ends with an ellipsis and the closing bracket, so that
        // it is clear that items follow. If it does not fit, the last item on
        // the line is hidden as well.
        if (!source.isEnd(remaining)) {

            final String ending = " " + ELLIPSIS + close;
            final int lastPieceStart = source.lastPieceStart(flowed.start(lastLine), flowed.end(lastLine));
            int shown = shownItems;

            if (line.length() + ending.length() > available && lastPieceStart > 0) {
                line = line.substring(0, lastPieceStart - 1);
                shown--;
            }

            line = line.length() + ending.length() <= available ?
                    line + ending :
                    beforeEnding(line, available, ELLIPSIS + close) + ELLIPSIS + close;

            lines.add(line);

            return new WrappedItems(lines, Counts.sum(items.size() - shown, omitted));
        }

        lines.add(line);

        return new WrappedItems(lines, Counts.sum(items.size() - shownItems, omitted));
    }

    /**
     * The pieces of a list (see {@link #pieces(List, String, String, int)}),
     * joined by spaces as far as the lines reach. Lines break only at the
     * spaces between pieces; a piece that is too wide for a line by itself is
     * wrapped like text (see {@link TextBreaks}). Positions are those of the
     * joined pieces.
     */
    private static final class ItemText implements Flow.Source {

        private final List<String> pieces;
        private final StringBuilder joined = new StringBuilder();
        private int[] pieceStarts = new int[8];
        private int joinedPieces = 0;

        private ItemText(final List<String> pieces) {
            this.pieces = pieces;
        }

        /**
         * Joins pieces until the joined text reaches the supplied length or
         * every piece is joined.
         *
         * @param length
         *         The length that the joined text must reach.
         */
        private void join(final long length) {

            while (joined.length() < length && joinedPieces < pieces.size()) {

                if (joinedPieces > 0) {
                    joined.append(' ');
                }

                if (joinedPieces == pieceStarts.length) {
                    pieceStarts = Arrays.copyOf(pieceStarts, 2 * joinedPieces);
                }

                pieceStarts[joinedPieces++] = joined.length();
                joined.append(pieces.get(joinedPieces - 1));
            }
        }

        private String substring(final int start, final int end) {
            return joined.substring(start, end);
        }

        /**
         * Finds the joined piece that the supplied position is in. A position
         * at the space between two pieces is in the piece before it.
         *
         * @param position
         *         The position.
         *
         * @return The index of the piece.
         */
        private int pieceAt(final int position) {

            int piece = joinedPieces - 1;

            while (piece > 0 && pieceStarts[piece] > position) {
                piece--;
            }

            return piece;
        }

        private boolean isSeparator(final int position) {

            final int next = pieceAt(position) + 1;

            return next < joinedPieces && pieceStarts[next] - 1 == position;
        }

        /**
         * Counts the pieces that start before the supplied position.
         *
         * @param position
         *         The position.
         *
         * @return The number of pieces that start before the position.
         */
        private int piecesBefore(final int position) {
            return position == 0 ? 0 : pieceAt(position - 1) + 1;
        }

        private boolean isWithinPiece(final int position) {
            return !isEnd(position) && !isSeparator(position) && position > pieceStarts[pieceAt(position)];
        }

        /**
         * Finds where the last piece that starts on the supplied line starts,
         * from the start of the line.
         *
         * @param start
         *         The start of the line.
         * @param end
         *         The end of the line.
         *
         * @return The start of the last piece on the line, from the start of
         * the line, or {@code 0} if no other piece starts on the line.
         */
        private int lastPieceStart(final int start, final int end) {

            final int piece = pieceAt(end - 1);

            return pieceStarts[piece] > start ? pieceStarts[piece] - start : 0;
        }

        @Override
        public boolean isEnd(final int position) {

            join((long) position + 1);

            return joinedPieces == pieces.size() && position >= joined.length();
        }

        @Override
        public int fitEnd(final int start, final int width) {

            final long limit = (long) start + width;

            join(limit + 1);

            return (int) Math.min(limit, joined.length());
        }

        @Override
        public int lastBreak(final int start, final int limit) {

            // The space at the limit is before the piece after it
            for (int piece = pieceAt(limit + 1); piece > 0; piece--) {

                final int separator = pieceStarts[piece] - 1;

                if (separator <= start) {
                    break;
                }
                else if (separator <= limit) {
                    return separator;
                }
            }

            return -1;
        }

        @Override
        public int gapEnd(final int position) {

            join((long) position + 2);

            if (isSeparator(position)) {
                return position + 1;
            }

            final int piece = pieceAt(position);
            final int pieceEnd = piece + 1 < joinedPieces ? pieceStarts[piece + 1] - 1 : joined.length();

            return TextBreaks.spacesEnd(joined, position, pieceEnd);
        }

        @Override
        public int split(final int start, final int limit) {

            long reach = (long) limit + ELLIPSIS.length() + 1;

            while (true) {

                join(reach);

                // Only the part of the joined text that the line can reach is
                // searched, since a piece is split only if it is too wide for
                // a line by itself
                final int end = (int) Math.min(joined.length(), reach);
                final String reached = joined.substring(start, end);
                final int lastBreak = TextBreaks.lastBreak(reached, 0, limit - start);

                if (lastBreak > 0) {
                    return start + lastBreak;
                }

                final int cut = TextBreaks.lineEnd(reached, 0, limit - start);
                final boolean isWhole = end == joined.length() && joinedPieces == pieces.size();

                // A character that is wider than the line is taken whole, so
                // more text is joined until the cut is known
                if (cut < reached.length() || isWhole) {
                    return start + cut;
                }

                reach *= 2;
            }
        }
    }

    private static List<String> pieces(
            final List<String> items,
            final String open,
            final String close,
            final int omitted
    ) {

        final int count = items.size() + (omitted > 0 ? 1 : 0);

        if (count == 0) {
            return List.of(open + close);
        }

        // Each piece is created and escaped only when the lines need it, since
        // most items of a long list are not shown
        return new AbstractList<>() {

            @Override
            public String get(final int index) {

                final String item = index < items.size() ? Escaper.escape(items.get(index)) : ELLIPSIS;
                final String prefix = index == 0 ? open : "";
                final String suffix = index == count - 1 ? close : ",";

                return prefix + item + suffix;
            }

            @Override
            public int size() {
                return count;
            }
        };
    }

    // ---- Cause traces -------------------------------------------------------

    /**
     * Joins the names along a cause trace with the supplied separator, so that
     * the trace can be wrapped. Each name is fitted within the supplied name
     * width, so that only abnormally long names are cut. A trace with more than
     * the supplied maximum number of names keeps the supplied number of names
     * at each end and counts the names left out between them, such as:
     * <pre>{@code
     * a -> b -> ... (+26) -> y -> z
     * }</pre>
     * The end of the trace (the root cause) is always kept.
     *
     * @param names
     *         The names along the trace, in order.
     * @param separator
     *         The separator placed between the names.
     * @param nameWidth
     *         The maximum width of each name.
     * @param maximumNames
     *         The maximum number of names shown before the middle of the trace
     *         is left out.
     * @param namesPerEnd
     *         The number of names to keep at each end of a long trace.
     *
     * @return The joined trace.
     */
    static String joinTrace(
            final List<String> names,
            final String separator,
            final int nameWidth,
            final int maximumNames,
            final int namesPerEnd
    ) {
        final List<String> fitted = names.stream()
                .map(name -> fitUnescaped(name, nameWidth))
                .toList();
        final List<String> kept = fitted.size() > maximumNames ? withoutMiddle(fitted, namesPerEnd) : fitted;

        return String.join(separator, kept);
    }

    /**
     * Fits the supplied text within the supplied width once it is escaped, as
     * {@link #fit(String, int)} does, but without escaping it, for text that is
     * escaped later, such as a name along a cause trace, which is escaped when
     * the trace is wrapped.
     *
     * @param text
     *         The text to fit.
     * @param width
     *         The maximum width of the text once it is escaped.
     *
     * @return The text, cut to fit within the supplied width once it is
     * escaped, ending with an ellipsis if it was cut.
     */
    private static String fitUnescaped(final String text, final int width) {

        final int available = Block.width(width);

        if (Escaper.escapedLength(text, available) <= available) {
            return text;
        }

        // The text is cut where its escaped form is cut, so that it is shown
        // the same way once it is escaped
        final String kept = beforeEnding(Escaper.escapeStart(text, available), available, ELLIPSIS);

        return text.substring(0, Escaper.unescapedLength(kept, kept.length())) + ELLIPSIS;
    }

    /**
     * Removes the middle of the supplied names, keeping the start of the trace
     * (where the evaluation began) and the end (the root cause), and counting
     * the names left out between them.
     *
     * @param names
     *         The names along the trace, in order.
     * @param namesPerEnd
     *         The number of names to keep at each end.
     *
     * @return The names at each end, with a single entry in between counting
     * the names left out.
     */
    private static List<String> withoutMiddle(final List<String> names, final int namesPerEnd) {

        final List<String> kept = new ArrayList<>(names.subList(0, namesPerEnd));

        kept.add(ELLIPSIS + " " + caption(names.size() - 2 * namesPerEnd));
        kept.addAll(names.subList(names.size() - namesPerEnd, names.size()));

        return kept;
    }

    // ---- Captions -----------------------------------------------------------

    /**
     * Creates a caption counting what was left out, without a label, such as
     * {@code (+6)}.
     *
     * @param count
     *         The number of items left out.
     *
     * @return The caption.
     */
    static String caption(final int count) {
        return "(+" + count + ")";
    }

    /**
     * Creates a caption counting what was left out, with a singular or plural
     * label depending on the count, such as {@code (+1 character)} or
     * {@code (+240 characters)}.
     *
     * @param count
     *         The number of items left out.
     * @param singular
     *         The label used when the count is one.
     * @param plural
     *         The label used for any other count.
     *
     * @return The caption.
     */
    static String caption(final int count, final String singular, final String plural) {

        final String label = count == 1 ? singular : plural;

        return Truncation.caption(count, label);
    }
}
