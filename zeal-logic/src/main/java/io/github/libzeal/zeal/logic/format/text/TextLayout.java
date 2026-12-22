package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.Lines.EscapedLinedBuilder;
import io.github.libzeal.zeal.logic.util.Escaper;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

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

    // Items are separated by a comma and a space, and lines break at the space
    private static final Flow.Token ITEM_BREAK = new Flow.Token.Break(List.of(" "), 0);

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
     *         not fit within the maximum number of lines.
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
         *         did not fit within the maximum number of lines.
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
            return withCaption(lines, hiddenItems > 0 ? caption(hiddenItems, "more") : null);
        }
    }

    // The lines were escaped when they were wrapped, and the caption only
    // holds a count and a label
    private static Lines withCaption(final List<String> lines, final @Nullable String caption) {

        final EscapedLinedBuilder builder = Lines.builder(lines.size() + 1);

        for (final String line : lines) {
            builder.add(Escaped.trusted(line));
        }

        if (caption != null) {
            builder.add(Escaped.trusted(caption));
        }

        return builder.build();
    }

    /**
     * Escapes the carriage returns, newlines, and tabs in the supplied text
     * (e.g., a newline becomes {@code \n}), so that the text stays on a single
     * line.
     *
     * @param text
     *         The text to escape.
     *
     * @return The escaped text.
     */
    static String escape(final String text) {
        return Escaper.escape(text);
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

        final String escaped = escape(text);

        if (escaped.length() <= width) {
            return Escaped.trusted(escaped);
        }

        return Escaped.trusted(cut(escaped, width - ELLIPSIS.length()).stripTrailing() + ELLIPSIS);
    }

    /**
     * Cuts the supplied text to its first {@code end} characters, without
     * splitting a character in two. If the last character kept would be the
     * first half of a pair that belongs together, the text is cut one character
     * earlier, so that the whole pair is left out:
     * <ul>
     *     <li>A surrogate pair: the two {@code char}s that represent a single
     *     character such as an emoji. For example, cutting
     *     {@code "ab[emoji]cd"} at {@code 3} gives {@code "ab"} rather than
     *     {@code "ab"} followed by half of the emoji.</li>
     *     <li>An escape sequence: the two {@code char}s represent an escape
     *     sequence, such {@code \n} in escaped text. For example, cutting
     *     {@code "a\nb"} at {@code 2} gives {@code "a"} rather than
     *     {@code "a\"}.</li>
     * </ul>
     * At least one character is always kept, so that wrapping always makes
     * progress.
     *
     * @param text
     *         The text to cut.
     * @param end
     *         The number of {@code char}s to keep, if no pair would be split.
     *
     * @return The start of the supplied text, with {@code end} or
     * {@code end - 1} {@code char}s.
     */
    static String cut(final String text, final int end) {

        int safeEnd = end;

        if (safeEnd > 1 && (Character.isHighSurrogate(text.charAt(safeEnd - 1)) || text.charAt(safeEnd - 1) == '\\')) {
            safeEnd--;
        }

        return text.substring(0, safeEnd);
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

        final String escaped = escape(text);
        final List<String> lines = new ArrayList<>();
        int start = 0;

        while (start < escaped.length() && lines.size() < maxLines) {

            final int end = lineEnd(escaped, start, width);

            lines.add(escaped.substring(start, end));

            // The end of the line stands in for the space at which it breaks,
            // but only if another line follows; otherwise, the space is hidden
            // like the rest of the text
            start = lines.size() < maxLines ? skipBreakingSpace(escaped, end) : end;
        }

        if (lines.isEmpty()) {
            lines.add("");
        }

        int hidden = escaped.length() - start;

        if (hidden > 0) {

            // The last shown line ends with an ellipsis, which must also fit
            // within the width
            final String last = lines.getLast();
            final String shortened = cut(last, Math.min(last.length(), width - ELLIPSIS.length())).stripTrailing();

            hidden += last.length() - shortened.length();
            lines.set(lines.size() - 1, shortened + ELLIPSIS);
        }

        return new Wrapped(lines, hidden);
    }

    /**
     * Finds the end of the line that starts at the supplied index. The line
     * breaks at the last space or semicolon that fits, so that words are not
     * split, falling back to breaking at the width. A line never breaks at a
     * space that is followed by an ellipsis, so that the ellipsis stays with
     * the text it follows.
     *
     * @param text
     *         The text being wrapped.
     * @param start
     *         The index at which the line starts.
     * @param width
     *         The maximum width of the line.
     *
     * @return The index at which the line ends (exclusive).
     */
    private static int lineEnd(final String text, final int start, final int width) {

        final int limit = start + width;

        if (text.length() <= limit) {
            return text.length();
        }

        int space = text.lastIndexOf(' ', limit);

        // Breaking before an ellipsis would leave it alone at the start of the
        // next line, apart from the text it follows
        while (space > start && text.startsWith(ELLIPSIS, space + 1)) {
            space = text.lastIndexOf(' ', space - 1);
        }

        final int semicolon = text.lastIndexOf(';', limit - 1);
        final int end = Math.max(
                space > start ? space : -1,
                semicolon >= start ? semicolon + 1 : -1
        );

        return end > start ? end : start + cut(text.substring(start, limit), width).length();
    }

    private static int skipBreakingSpace(final String text, final int end) {

        // A space that ends the text is kept, since no line follows it
        return end + 1 < text.length() && text.charAt(end) == ' ' ? end + 1 : end;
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

        final List<String> pieces = pieces(items, open, close, omitted);
        final Iterator<Flow.Token> tokens = itemTokens(pieces);
        final Flow.Result flowed = Flow.lines(tokens, width, Math.max(1, maxLines), TextLayout::splitItem);
        final List<List<Flow.Token>> flowedLines = flowed.lines();
        final List<String> lines = new ArrayList<>(flowedLines.size());
        int placed = 0;

        for (int i = 0; i < flowedLines.size(); i++) {

            for (final Flow.Token token : flowedLines.get(i)) {
                placed += token.hidden();
            }

            if (i < flowedLines.size() - 1) {
                lines.add(join(flowedLines.get(i)));
            }
        }

        final List<Flow.Token> lastLine = flowedLines.getLast();
        final List<Flow.Token> remaining = flowed.remaining();
        final boolean isComplete = remaining.isEmpty() && !tokens.hasNext();
        final int shownItems = Math.min(placed, items.size());
        String line = join(lastLine);

        // An item that did not fit within the maximum number of lines ends
        // with an ellipsis, as text does
        if (!remaining.isEmpty() && remaining.getFirst() instanceof Flow.Token.Text continuation
                && continuation.hidden() == 0) {

            final String shortened = cut(line, Math.min(line.length(), width - ELLIPSIS.length())).stripTrailing();

            lines.add(shortened + ELLIPSIS);

            return new WrappedItems(lines, items.size() - shownItems + omitted);
        }

        // The last line ends with an ellipsis and the closing bracket, so that
        // it is clear that items follow. If it does not fit, the last item on
        // the line is hidden as well.
        if (!isComplete) {

            final String ending = " " + ELLIPSIS + close;
            final int lastPieceStart = lastPieceStart(lastLine);
            int shown = shownItems;

            if (line.length() + ending.length() > width && lastPieceStart > 0) {
                line = line.substring(0, lastPieceStart - 1);
                shown--;
            }

            line = line.length() + ending.length() <= width ?
                    line + ending :
                    cut(line, width - ELLIPSIS.length() - close.length()).stripTrailing() + ELLIPSIS + close;

            lines.add(line);

            return new WrappedItems(lines, items.size() - shown + omitted);
        }

        lines.add(line);

        return new WrappedItems(lines, items.size() - shownItems + omitted);
    }

    // The supplied pieces separated by breaks, created as the lines need them.
    // Each piece counts as one item when it is not shown.
    private static Iterator<Flow.Token> itemTokens(final List<String> pieces) {
        return new Iterator<>() {

            private int index = 0;
            private boolean isBreakNext = false;

            @Override
            public boolean hasNext() {
                return index < pieces.size();
            }

            @Override
            public Flow.Token next() {

                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                if (isBreakNext) {
                    isBreakNext = false;
                    return ITEM_BREAK;
                }

                isBreakNext = true;

                return new Flow.Token.Text(List.of(pieces.get(index++)), 1);
            }
        };
    }

    /**
     * Splits an item that is too wide for a line by itself, as text is wrapped
     * (see {@link #wrap(String, int, int)}). The rest of the item starts the
     * next line, and counts as nothing when it is not shown, since the item
     * is counted with the part on the line.
     */
    private static Flow.Split splitItem(final List<Flow.Token> tokens, final int width) {

        final String item = join(tokens);
        final int end = lineEnd(item, 0, width);
        final String rest = item.substring(skipBreakingSpace(item, end));
        int items = 0;

        for (final Flow.Token token : tokens) {
            items += token.hidden();
        }

        return new Flow.Split(
                List.of(new Flow.Token.Text(List.of(item.substring(0, end)), items)),
                rest.isEmpty() ? List.of() : List.of(new Flow.Token.Text(List.of(rest), 0))
        );
    }

    // The index at which the last item on the line starts, or 0 if it is the
    // only item on the line
    private static int lastPieceStart(final List<Flow.Token> line) {

        int start = 0;
        int lastStart = 0;

        for (final Flow.Token token : line) {

            if (token instanceof Flow.Token.Text) {
                lastStart = start;
            }

            start += token.width();
        }

        return lastStart;
    }

    private static String join(final List<Flow.Token> tokens) {

        final StringBuilder joined = new StringBuilder();

        for (final Flow.Token token : tokens) {
            joined.append(token.texts().getFirst());
        }

        return joined.toString();
    }

    /**
     * Joins each item with its separator or bracket, so that lines can only
     * break between items: {@code [a,}, {@code b,}, {@code c]}.
     */
    private static List<String> pieces(
            final List<String> items,
            final String open,
            final String close,
            final int omitted
    ) {

        final List<String> all = new ArrayList<>(items.stream().map(TextLayout::escape).toList());

        if (omitted > 0) {
            all.add(ELLIPSIS);
        }

        if (all.isEmpty()) {
            return List.of(open + close);
        }

        final List<String> pieces = new ArrayList<>(all.size());

        for (int i = 0; i < all.size(); i++) {

            final String prefix = i == 0 ? open : "";
            final String suffix = i == all.size() - 1 ? close : ",";

            pieces.add(prefix + all.get(i) + suffix);
        }

        return pieces;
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
                .map(name -> fit(name, nameWidth).toString())
                .toList();
        final List<String> kept = fitted.size() > maximumNames ? withoutMiddle(fitted, namesPerEnd) : fitted;

        return String.join(separator, kept);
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
     * Creates a caption counting what was left out, with the supplied label,
     * such as {@code (+40 more)}.
     *
     * @param count
     *         The number of items left out.
     * @param label
     *         The label that follows the count.
     *
     * @return The caption.
     */
    static String caption(final int count, final String label) {
        return Truncation.caption(count, label);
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

        return caption(count, label);
    }

    /**
     * Creates a caption combining several counts of what was left out, such as
     * {@code (+240 characters, +3 diffs)}. Counts of zero are left out of the
     * caption.
     *
     * @param counts
     *         The counts, in the order in which they are shown.
     *
     * @return An {@link Optional} populated with the caption if any count is
     * greater than zero; an empty {@link Optional} otherwise.
     */
    static Optional<String> caption(final Count... counts) {

        final List<String> shown = Arrays.stream(counts)
                .filter(count -> count.count() > 0)
                .map(Count::text)
                .toList();

        if (shown.isEmpty()) {
            return Optional.empty();
        }
        else {
            return Optional.of("(" + String.join(", ", shown) + ")");
        }
    }

    /**
     * A count of something that was left out, labeled in the singular or the
     * plural depending on the count, such as {@code +1 character} or
     * {@code +240 characters}.
     *
     * @param count
     *         The number left out.
     * @param singular
     *         The label used when the count is one.
     * @param plural
     *         The label used for any other count.
     */
    record Count(int count, String singular, String plural) {

        private String text() {

            final String label = count == 1 ? singular : plural;

            return "+" + count + " " + label;
        }
    }
}
