package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.*;
import io.github.libzeal.zeal.logic.util.Cuts;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntPredicate;

import static java.util.Objects.requireNonNull;

/**
 * The layout shared by the {@link DiffFormatter} implementations. A pair of
 * diffs is aligned by its unchanged segments and broken into tokens, each
 * holding the text of both strings at the same place. The tokens are then
 * grouped into rows, one for each line of the strings, breaking both strings at
 * the same points (between words of the unchanged text, or between changes), so
 * that each line of the expected string covers the same stretch as the
 * corresponding line of the actual string.
 * <p>
 * The layout only decides what text goes on each line. How the lines are shown
 * is decided by each formatter: the formatter supplies the text that shows each
 * change (see {@link ChangeTokenizer}) and renders the rows of the resulting
 * {@link Layout}.
 * <p>
 * The strings are quoted, so that leading and trailing whitespace is visible.
 * If the strings need more than the maximum number of lines, the layout is
 * truncated, ending the last row with an ellipsis, and counts what is not shown
 * (see {@link Layout#caption()}).
 *
 * @author Justin Albano
 */
final class DiffLayout {

    private static final String QUOTE = "\"";
    private static final String ELLIPSIS = TextLayout.ELLIPSIS;

    /**
     * Room for the quotes and the ellipsis, so that every token fits on a
     * line.
     */
    private static final int RESERVED_WIDTH = 2 * QUOTE.length() + ELLIPSIS.length();

    private DiffLayout() {
    }

    /**
     * Creates a block that shows the supplied row text, which is already
     * escaped and laid out to fit, so that it is neither escaped again nor
     * cut.
     *
     * @param text
     *         The escaped text of a row.
     *
     * @return The block.
     */
    static Block escapedLine(final String text) {

        final Lines line = Lines.of(Escaped.trusted(text));

        return width -> line;
    }

    /**
     * Adds a line beneath the supplied content.
     *
     * @param content
     *         The content.
     * @param line
     *         The line to add, or {@code null} if there is none.
     *
     * @return The content, followed by the line (if any).
     */
    static Block withLine(final Block content, final @Nullable String line) {
        return Optional.ofNullable(line)
                .<Block>map(text -> Blocks.stacked().add(content).add(Line.of(text)))
                .orElse(content);
    }

    /**
     * A piece of both strings at the same place.
     * <p>
     * This is a class rather than a record, so that the change can be supplied
     * as {@code null} while its accessor returns an {@link Optional}.
     */
    static final class Token {

        private final String expected;
        private final String actual;
        private final @Nullable Change change;
        private final int offset;
        private final int textStart;

        /**
         * Creates a token.
         *
         * @param expected
         *         The text of the expected string.
         * @param actual
         *         The text of the actual string.
         * @param change
         *         The change that the token shows, or {@code null} if the token
         *         is unchanged text.
         * @param offset
         *         The index in the text of the change at which this token
         *         starts. This index is only greater than zero when a change is
         *         too wide for a line and is split into several tokens.
         * @param textStart
         *         The index in the texts of this token at which the text of the
         *         strings starts, after any marker before it (such as an
         *         opening bracket), which is not part of the strings.
         */
        private Token(
                final String expected,
                final String actual,
                final @Nullable Change change,
                final int offset,
                final int textStart
        ) {
            this.expected = requireNonNull(expected);
            this.actual = requireNonNull(actual);
            this.change = change;
            this.offset = offset;
            this.textStart = textStart;
        }

        /**
         * Creates a token that shows the supplied change using the supplied
         * text.
         *
         * @param change
         *         The change.
         * @param expected
         *         The text that shows the change in the expected string.
         * @param actual
         *         The text that shows the change in the actual string.
         *
         * @return A token that shows the supplied change.
         */
        static Token of(final Change change, final String expected, final String actual) {
            return of(change, expected, actual, 0);
        }

        /**
         * Creates a token that shows the supplied change using the supplied
         * text, which starts with a marker that is not part of the strings,
         * such as an opening bracket.
         *
         * @param change
         *         The change.
         * @param expected
         *         The text that shows the change in the expected string.
         * @param actual
         *         The text that shows the change in the actual string.
         * @param textStart
         *         The length of the marker that the texts start with, which is
         *         the index at which the text of the strings starts.
         *
         * @return A token that shows the supplied change.
         */
        static Token of(final Change change, final String expected, final String actual, final int textStart) {
            return new Token(expected, actual, requireNonNull(change), 0, textStart);
        }

        private static Token unchanged(final String expected, final String actual) {
            return new Token(expected, actual, null, 0, 0);
        }

        /**
         * Obtains the text of the expected string.
         *
         * @return The text of the expected string.
         */
        String expected() {
            return expected;
        }

        /**
         * Obtains the text of the actual string.
         *
         * @return The text of the actual string.
         */
        String actual() {
            return actual;
        }

        /**
         * Obtains the change that the token shows.
         *
         * @return An {@link Optional} populated with the change, or an empty
         * {@link Optional} if the token is unchanged text.
         */
        Optional<Change> change() {
            return Optional.ofNullable(change);
        }

        /**
         * Obtains the index in the text of the change at which this token
         * starts. This index is only greater than zero when a change is too
         * wide for a line and is split into several tokens.
         *
         * @return The index at which this token starts.
         */
        int offset() {
            return offset;
        }
    }

    /**
     * A line of both strings.
     *
     * @param tokens
     *         The tokens of the line, in order.
     */
    record Row(List<Token> tokens) {

        Row {
            tokens = List.copyOf(tokens);
        }

        /**
         * Obtains the text of the expected string on this line.
         *
         * @return The text of the expected string.
         */
        String expected() {

            final StringBuilder text = new StringBuilder();

            tokens.forEach(token -> text.append(token.expected()));

            return text.toString();
        }

        /**
         * Obtains the text of the actual string on this line.
         *
         * @return The text of the actual string.
         */
        String actual() {

            final StringBuilder text = new StringBuilder();

            tokens.forEach(token -> text.append(token.actual()));

            return text.toString();
        }
    }

    /**
     * The rows of a pair of strings, along with what is not shown.
     *
     * @param rows
     *         The rows that are shown, in order. If the strings needed more
     *         than the maximum number of lines, the last row ends with an
     *         ellipsis.
     * @param hiddenCharacters
     *         The number of characters of the actual string that are not shown,
     *         both those that were left out when the difference was created and
     *         those that did not fit.
     * @param hiddenDiffs
     *         The number of changes that did not fit.
     */
    record Layout(
            List<Row> rows, int hiddenCharacters, int hiddenDiffs
    ) {

        Layout {
            rows = List.copyOf(rows);
        }

        /**
         * Obtains the caption that counts what is not shown, such as
         * {@code (+240 characters, +3 diffs)}.
         *
         * @return An {@link Optional} populated with the caption if anything is
         * not shown; an empty {@link Optional} otherwise.
         */
        Optional<String> caption() {
            return TextLayout.caption(
                    new TextLayout.Count(hiddenCharacters, "character", "characters"),
                    new TextLayout.Count(hiddenDiffs, "diff", "diffs")
            );
        }

        /**
         * Creates the parts of a diff that shows each string separately, with a
         * part for each string on every row. The caption (if any) is added to
         * the end of the last part.
         *
         * @param expected
         *         The function that creates the content that shows the expected
         *         string of a row.
         * @param actual
         *         The function that creates the content that shows the actual
         *         string of a row.
         *
         * @return The parts, in display order.
         */
        List<DiffPart> parts(
                final Function<Row, Block> expected,
                final Function<Row, Block> actual
        ) {

            final List<DiffPart> parts = new ArrayList<>(2 * rows.size());

            for (int i = 0; i < rows.size(); i++) {

                final Row row = rows.get(i);
                final String ending = i == rows.size() - 1 ? caption().orElse(null) : null;

                parts.add(new DiffPart.Expected(expected.apply(row)));
                parts.add(new DiffPart.Actual(withLine(actual.apply(row), ending)));
            }

            return parts;
        }
    }

    /**
     * The segments of each string between two unchanged segments. Either list
     * may be empty, such as when text is missing from one of the strings.
     *
     * @param expected
     *         The segments of the expected string.
     * @param actual
     *         The segments of the actual string.
     */
    record Change(
            List<Segment> expected, List<Segment> actual
    ) implements Group {

        Change {
            expected = List.copyOf(expected);
            actual = List.copyOf(actual);
        }

        /**
         * Obtains the text of the expected string, as it is shown.
         *
         * @return The text of the expected string.
         */
        String expectedText() {
            return text(expected);
        }

        /**
         * Obtains the text of the actual string, as it is shown.
         *
         * @return The text of the actual string.
         */
        String actualText() {
            return text(actual);
        }

        /**
         * Checks if this change marks any text, rather than only text that was
         * left out (such as a long unchanged stretch).
         *
         * @return True if either string has a removed, added, or updated
         * segment; false otherwise.
         */
        boolean hasChanges() {
            return isMarked(expected) || isMarked(actual);
        }

        /**
         * Obtains the number of characters of the actual string that this
         * change represents, including any that were left out.
         *
         * @return The number of characters of the actual string.
         */
        int actualCharacters() {
            return actual.stream()
                    .mapToInt(segment -> segment instanceof Omitted(
                            final int count
                    ) ? count : segment.text().length())
                    .sum();
        }

        /**
         * Obtains the number of characters that were left out of the actual
         * string within this change.
         *
         * @return The number of characters left out of the actual string.
         */
        int actualOmitted() {
            return actual.stream()
                    .mapToInt(segment -> segment instanceof Omitted(
                            final int count
                    ) ? count : 0)
                    .sum();
        }

        /**
         * Obtains this change with the text of each of its segments escaped, as
         * it is shown.
         *
         * @return The escaped change.
         */
        Change escaped() {
            return new Change(escaped(expected), escaped(actual));
        }

        private static List<Segment> escaped(final List<Segment> segments) {
            return segments.stream().map(Change::escaped).toList();
        }

        private static Segment escaped(final Segment segment) {
            return switch (segment) {
                case Same same -> new Same(Escaper.escape(same.text()));
                case Removed removed ->
                        new Removed(Escaper.escape(removed.text()));
                case Added added -> new Added(Escaper.escape(added.text()));
                case Updated updated ->
                        new Updated(Escaper.escape(updated.text()));
                case Omitted omitted -> omitted;
            };
        }

        private static String text(final List<Segment> segments) {

            final StringBuilder text = new StringBuilder();

            segments.forEach(segment -> text.append(segment.text()));

            return text.toString();
        }

        private static boolean isMarked(final List<Segment> segments) {
            return segments.stream().anyMatch(segment -> !(segment instanceof Omitted));
        }
    }

    /**
     * Supplies the text that shows a change, which decides how the change is
     * shown (such as enclosed in brackets).
     */
    @FunctionalInterface
    interface ChangeTokenizer {

        /**
         * Creates the token that shows the supplied change.
         *
         * @param change
         *         The change.
         *
         * @return The token that shows the supplied change.
         *
         * @see Token#of(Change, String, String)
         */
        Token tokenize(Change change);
    }

    /**
     * A token along with what it represents, which is only needed to lay out
     * the tokens and count what is not shown.
     *
     * @param token
     *         The token.
     * @param actualCharacters
     *         The number of characters of the actual string that the token
     *         represents, including any that were left out (such as the
     *         characters in place of an ellipsis). Quotes represent no
     *         characters, since they are not part of the string.
     * @param actualOmitted
     *         The number of characters of the actual string that were left out
     *         within the token, which are counted even when the token is
     *         shown.
     * @param isChange
     *         True if the token marks a change that is counted when it is not
     *         shown; false otherwise. When a change is split across several
     *         tokens, only its first token counts as the change.
     */
    private record Piece(
            Token token, int actualCharacters, int actualOmitted,
            boolean isChange
    ) {

        /**
         * Creates a piece of unchanged text, such as a word or a space, which
         * is escaped for its token.
         *
         * @param expected
         *         The unchanged text of the expected string.
         * @param actual
         *         The unchanged text of the actual string, which may not be
         *         identical (such as in a different case).
         *
         * @return A piece of the supplied unchanged text.
         */
        private static Piece unchanged(final String expected, final String actual) {
            return new Piece(
                    Token.unchanged(Escaper.escape(expected), Escaper.escape(actual)),
                    actual.length(),
                    0,
                    false
            );
        }

        /**
         * Creates a piece holding a quote that encloses the strings.
         *
         * @return A piece holding a quote.
         */
        private static Piece quote() {
            return new Piece(Token.unchanged(QUOTE, QUOTE), 0, 0, false);
        }

        /**
         * Checks if this piece is an unchanged space, at which rows can break.
         *
         * @return True if this piece is an unchanged space; false otherwise.
         */
        private boolean isSpace() {
            return token.change().isEmpty() && token.expected().equals(" ") && token.actual().equals(" ");
        }

        /**
         * Obtains the width of this piece, which is the width of the wider of
         * its texts.
         *
         * @return The width of this piece.
         */
        private int width() {
            return Math.max(
                    token.expected().length(),
                    token.actual().length()
            );
        }
    }

    // ---- Layout -------------------------------------------------------------

    /**
     * Lays out the supplied pair of diffs into rows.
     *
     * @param expected
     *         The diff of the expected string.
     * @param actual
     *         The diff of the actual string.
     * @param tokenizer
     *         The tokenizer that supplies the text that shows each change.
     * @param width
     *         The maximum width of each row.
     * @param maxLines
     *         The maximum number of rows.
     * @param context
     *         The number of unchanged characters shown on each side of a change
     *         (see {@link DiffContext}).
     *
     * @return The layout of the supplied pair.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments is {@code null}.
     * @throws IllegalArgumentException
     *         The supplied descriptions are not a pair.
     */
    static Layout layout(
            final Diff expected,
            final Diff actual,
            final ChangeTokenizer tokenizer,
            final int width,
            final int maxLines,
            final int context
    ) {

        requireNonNull(tokenizer);

        final int pieceWidth = Math.max(1, width - RESERVED_WIDTH);
        final List<Piece> pieces = quoted(fitted(pieces(expected, actual, tokenizer, context), pieceWidth, width, maxLines));
        final PieceSource source = new PieceSource(pieces);
        Flow.Result flowed = Flow.lines(source, width, maxLines);
        final boolean isTruncated = !source.isEnd(flowed.remaining());

        if (isTruncated) {

            // The last shown row ends with an ellipsis, which must also fit
            flowed = Flow.lines(source, line -> line == maxLines - 1 ? width - ELLIPSIS.length() : width, maxLines);
        }

        final List<List<Piece>> shown = new ArrayList<>(flowed.count());

        for (int i = 0; i < flowed.count(); i++) {
            shown.add(pieces.subList(flowed.start(i), flowed.end(i)));
        }

        final int firstHidden = flowed.remaining();
        int hiddenCharacters = 0;
        int hiddenDiffs = 0;

        for (final Piece piece : pieces.subList(0, firstHidden)) {
            hiddenCharacters = Counts.sum(hiddenCharacters, piece.actualOmitted());
        }

        for (final Piece piece : pieces.subList(firstHidden, pieces.size())) {

            hiddenCharacters = Counts.sum(hiddenCharacters, piece.actualCharacters());

            if (piece.isChange()) {
                hiddenDiffs++;
            }
        }

        return new Layout(rows(shown, isTruncated), hiddenCharacters, hiddenDiffs);
    }

    /**
     * The pieces of a pair of strings, placed onto rows that break at unchanged
     * spaces, so that the pieces between two spaces (such as a change and the
     * unchanged rest of its word, or a quote and the word it encloses) stay
     * together, unless they are too wide for a row by themselves. Positions are
     * the indices of the pieces, and each string must fit within the width by
     * itself.
     */
    private static final class PieceSource implements Flow.Source {

        private final List<Piece> pieces;
        private final int[] expectedWidths;
        private final int[] actualWidths;

        private PieceSource(final List<Piece> pieces) {

            this.pieces = pieces;
            this.expectedWidths = new int[pieces.size() + 1];
            this.actualWidths = new int[pieces.size() + 1];

            // The width of the pieces before each position, so that the width
            // between any two positions is a subtraction
            for (int i = 0; i < pieces.size(); i++) {
                expectedWidths[i + 1] = expectedWidths[i] + pieces.get(i).token().expected().length();
                actualWidths[i + 1] = actualWidths[i] + pieces.get(i).token().actual().length();
            }
        }

        @Override
        public boolean isEnd(final int position) {
            return position >= pieces.size();
        }

        @Override
        public int fitEnd(final int start, final int width) {

            int end = start;

            while (end < pieces.size()
                    && expectedWidths[end + 1] - expectedWidths[start] <= width
                    && actualWidths[end + 1] - actualWidths[start] <= width) {
                end++;
            }

            return end;
        }

        @Override
        public int lastBreak(final int start, final int limit) {

            for (int position = Math.min(limit, pieces.size() - 1); position > start; position--) {
                if (pieces.get(position).isSpace()) {

                    int runStart = position;

                    while (runStart - 1 > start && pieces.get(runStart - 1).isSpace()) {
                        runStart--;
                    }

                    return runStart;
                }
            }

            return -1;
        }

        @Override
        public int gapEnd(final int position) {

            int end = position;

            while (end < pieces.size() && pieces.get(end).isSpace()) {
                end++;
            }

            return end;
        }

        /**
         * {@inheritDoc}
         * <p>
         * The row holds as many whole pieces as fit, or a single piece if none
         * fits.
         */
        @Override
        public int split(final int start, final int limit) {
            return limit;
        }
    }

    private static List<Row> rows(final List<List<Piece>> chunks, final boolean isTruncated) {

        final List<Row> rows = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            final List<Token> tokens = new ArrayList<>();

            chunks.get(i).forEach(piece -> tokens.add(piece.token()));

            if (isTruncated && i == chunks.size() - 1) {
                tokens.add(Token.unchanged(ELLIPSIS, ELLIPSIS));
            }

            rows.add(new Row(tokens));
        }

        return rows;
    }

    /**
     * Breaks the supplied pair of descriptions into pieces. The unchanged text
     * is cut to the supplied context around the changes and broken into words
     * and spaces, and each change between two unchanged segments becomes a
     * single piece, using the token supplied by the tokenizer.
     */
    private static List<Piece> pieces(
            final Diff expected,
            final Diff actual,
            final ChangeTokenizer tokenizer,
            final int context
    ) {

        // A change is shown escaped, but its characters are counted as they
        // are in the strings
        requireNonNull(expected);
        requireNonNull(actual);

        if (!Diff.isPair(expected, actual)) {
            throw new IllegalArgumentException("The supplied descriptions are not a pair");
        }

        final List<Piece> pieces = new ArrayList<>();

        for (final Group group : withContext(groups(expected.segments(), actual.segments()), context)) {
            switch (group) {
                case Unchanged(
                        final String expectedText, final String actualText
                ) -> pieces.addAll(unchanged(expectedText, actualText));
                case Change change -> pieces.add(new Piece(
                        tokenizer.tokenize(change.escaped()),
                        change.actualCharacters(),
                        change.actualOmitted(),
                        change.hasChanges()
                ));
            }
        }

        return pieces;
    }

    /**
     * A stretch of a pair of strings: either unchanged text, which both strings
     * share, or a change, which holds the segments of each string between two
     * unchanged stretches.
     */
    private sealed interface Group permits Unchanged, Change {
    }

    /**
     * Unchanged text of a pair of strings.
     *
     * @param expected
     *         The unchanged text of the expected string.
     * @param actual
     *         The unchanged text of the actual string, which may not be
     *         identical (such as when case is ignored and expected and actual
     *         differ in case).
     */
    private record Unchanged(String expected, String actual) implements Group {
    }

    /**
     * Groups the supplied segments of a pair into unchanged stretches and the
     * changes between them.
     */
    private static List<Group> groups(final List<Segment> expectedSegments, final List<Segment> actualSegments) {

        final List<Group> groups = new ArrayList<>();
        int i = 0;
        int j = 0;

        while (i < expectedSegments.size() || j < actualSegments.size()) {

            if (i < expectedSegments.size() && j < actualSegments.size()
                    && expectedSegments.get(i) instanceof Same(
                    final String expectedText
            )
                    && actualSegments.get(j) instanceof Same(
                    final String actualText
            )) {

                groups.add(new Unchanged(expectedText, actualText));
                i++;
                j++;
            }
            else {

                final List<Segment> expectedGroup = new ArrayList<>();
                final List<Segment> actualGroup = new ArrayList<>();

                while (i < expectedSegments.size() && !(expectedSegments.get(i) instanceof Same)) {
                    expectedGroup.add(expectedSegments.get(i++));
                }

                while (j < actualSegments.size() && !(actualSegments.get(j) instanceof Same)) {
                    actualGroup.add(actualSegments.get(j++));
                }

                groups.add(new Change(expectedGroup, actualGroup));
            }
        }

        return groups;
    }

    /**
     * Cuts each unchanged stretch to the supplied context at its start (if it
     * follows a change) and at its end (if it precedes a change), unless that
     * would leave out too few characters (see {@link DiffContext}). Unchanged
     * text is only cut if the pair has changes, since otherwise there is no
     * change to show the context of.
     */
    private static List<Group> withContext(final List<Group> groups, final int context) {

        if (groups.stream().noneMatch(DiffLayout::isMarkedChange)) {
            return groups;
        }

        final List<Group> cut = new ArrayList<>(groups.size());

        for (int i = 0; i < groups.size(); i++) {

            final Group group = groups.get(i);

            if (group instanceof Unchanged unchanged) {

                final boolean followsChange = i > 0 && isMarkedChange(groups.get(i - 1));
                final boolean precedesChange = i + 1 < groups.size() && isMarkedChange(groups.get(i + 1));

                addWithContext(cut, unchanged, followsChange, precedesChange, context);
            }
            else {
                add(cut, group);
            }
        }

        return cut;
    }

    private static boolean isMarkedChange(final Group group) {
        return group instanceof Change change && change.hasChanges();
    }

    private static void addWithContext(
            final List<Group> cut,
            final Unchanged unchanged,
            final boolean followsChange,
            final boolean precedesChange,
            final int context
    ) {

        // Texts that differ in length (which a character matcher does not
        // produce) cannot be cut at the same positions, so they are kept
        final String expected = unchanged.expected();
        final String actual = unchanged.actual();
        final int length = expected.length();

        if (actual.length() != length) {
            add(cut, unchanged);
            return;
        }

        final Cuts.Cursor expectedCuts = Cuts.cursor(expected, 0);
        final Cuts.Cursor actualCuts = Cuts.cursor(actual, 0);
        final Optional<DiffContext.Cut> found = DiffContext.cut(
                length,
                position -> expectedCuts.isAllowed(position) && actualCuts.isAllowed(position),
                followsChange,
                precedesChange,
                context
        );

        if (found.isEmpty()) {
            add(cut, unchanged);
            return;
        }

        final int headEnd = found.get().headEnd();
        final int tailStart = found.get().tailStart();
        final int omitted = found.get().omitted();

        if (headEnd > 0) {
            add(cut, new Unchanged(expected.substring(0, headEnd), actual.substring(0, headEnd)));
        }

        add(cut, new Change(List.of(new Omitted(omitted)), List.of(new Omitted(omitted))));

        if (tailStart < length) {
            add(cut, new Unchanged(expected.substring(tailStart), actual.substring(tailStart)));
        }
    }

    /**
     * Adds the supplied group, joining text left out with text left out just
     * before it, so that it is counted and shown together. Unchanged text left
     * out next to a change is kept apart from the change, so that it is not
     * shown as part of the change (such as within its brackets).
     */
    private static void add(final List<Group> groups, final Group group) {

        if (group instanceof Change change
                && !change.hasChanges()
                && !groups.isEmpty()
                && groups.getLast() instanceof Change previous
                && !previous.hasChanges()) {
            groups.set(
                    groups.size() - 1, new Change(
                            joined(previous.expected(), change.expected()),
                            joined(previous.actual(), change.actual())
                    )
            );
        }
        else {
            groups.add(group);
        }
    }

    private static List<Segment> joined(final List<Segment> first, final List<Segment> second) {

        final List<Segment> joined = new ArrayList<>(first);

        for (final Segment segment : second) {
            if (segment instanceof Omitted(final int count)
                    && !joined.isEmpty()
                    && joined.getLast() instanceof Omitted(
                    final int previous
            )) {
                joined.set(joined.size() - 1, new Omitted(Counts.sum(previous, count)));
            }
            else {
                joined.add(segment);
            }
        }

        return joined;
    }

    /**
     * Breaks the supplied unchanged text into pieces. Matching characters that
     * are escaped to different lengths (such as a space and a tab, which is
     * escaped as {@code \t}) are each given their own piece, so that the
     * characters of every other piece line up.
     *
     * @param expected
     *         The unchanged text of the expected string.
     * @param actual
     *         The unchanged text of the actual string, which may not be
     *         identical (such as in a different case).
     *
     * @return The pieces of the unchanged text.
     */
    private static List<Piece> unchanged(final String expected, final String actual) {

        if (expected.equals(actual) || expected.length() != actual.length()) {
            return words(expected, actual);
        }

        final List<Piece> pieces = new ArrayList<>();
        int start = 0;

        for (int i = 0; i < expected.length(); i++) {

            final char expectedCharacter = expected.charAt(i);
            final char actualCharacter = actual.charAt(i);
            final boolean isEscapedUnevenly = expectedCharacter != actualCharacter
                    && Escaper.escapedLengthAt(expected, i) != Escaper.escapedLengthAt(actual, i);

            if (isEscapedUnevenly) {
                pieces.addAll(words(expected.substring(start, i), actual.substring(start, i)));
                pieces.add(Piece.unchanged(expected.substring(i, i + 1), actual.substring(i, i + 1)));
                start = i + 1;
            }
        }

        pieces.addAll(words(expected.substring(start), actual.substring(start)));

        return pieces;
    }

    /**
     * Breaks the supplied unchanged text into words and the spaces that both
     * strings share, other than a space that joins with the character after it
     * (such as a combining accent). The characters of the texts line up, unless
     * the texts differ in length, in which case they are kept as one piece.
     *
     * @param expected
     *         The unchanged text of the expected string.
     * @param actual
     *         The unchanged text of the actual string.
     *
     * @return The words and spaces of the unchanged text, which is empty if the
     * text is empty.
     */
    private static List<Piece> words(final String expected, final String actual) {

        // A space that joins with the character after it, such as a combining
        // accent, is part of that character, so rows do not break there

        if (expected.length() != actual.length()) {
            return List.of(Piece.unchanged(expected, actual));
        }

        final Cuts.Cursor expectedCharacters = Cuts.cursor(expected, 0);
        final Cuts.Cursor actualCharacters = Cuts.cursor(actual, 0);
        final List<Piece> words = new ArrayList<>();
        int start = 0;

        for (int i = 0; i < expected.length(); i++) {

            if (expected.charAt(i) == ' ' && actual.charAt(i) == ' '
                    && expectedCharacters.isAllowed(i + 1) && actualCharacters.isAllowed(i + 1)) {

                if (i > start) {
                    words.add(Piece.unchanged(expected.substring(start, i), actual.substring(start, i)));
                }

                words.add(Piece.unchanged(" ", " "));

                start = i + 1;
            }
        }

        if (start < expected.length()) {

            final Piece unchanged = Piece.unchanged(
                    expected.substring(start),
                    actual.substring(start)
            );

            words.add(unchanged);
        }

        return words;
    }

    /**
     * Splits any piece that is too wide for a line into pieces that fit. Only
     * the part of the pieces that the rows can reach is split, since finding
     * where to cut takes time in proportion to the text that is searched; the
     * rest of a piece is kept whole, and is counted but never shown.
     */
    private static List<Piece> fitted(
            final List<Piece> pieces,
            final int width,
            final int rowWidth,
            final int maxLines
    ) {

        final List<Piece> fitted = new ArrayList<>();

        // The characters that the rows can still show, after the opening quote
        long reach = (long) maxLines * rowWidth - QUOTE.length();

        for (final Piece piece : pieces) {
            if (piece.width() <= width) {
                fitted.add(piece);
                reach -= piece.width();
            }
            else {
                reach = split(piece, width, reach, fitted);
            }
        }

        return fitted;
    }

    /**
     * Splits the supplied piece into parts that fit within the supplied width.
     * Both texts of the piece are cut at the same positions, so that their
     * parts line up, and never inside a character or an escape sequence. Once
     * the parts pass the characters that the rows can reach, the rest of the
     * piece is a single part.
     *
     * @param piece
     *         The piece to split.
     * @param width
     *         The maximum width of each part.
     * @param reach
     *         The number of characters that the rows can still show, from the
     *         start of the piece.
     * @param parts
     *         The list to add the parts to.
     *
     * @return The number of characters that the rows can still show after the
     * piece.
     */
    private static long split(final Piece piece, final int width, final long reach, final List<Piece> parts) {

        final Token token = piece.token();
        final IntPredicate isAllowedInExpected = TextBreaks.isAllowed(token.expected(), 0);
        final IntPredicate isAllowedInActual = TextBreaks.isAllowed(token.actual(), 0);
        final IntPredicate isAllowedInBoth = isAllowedInExpected.and(isAllowedInActual);
        final int length = piece.width();
        int remainingCharacters = piece.actualCharacters();
        long remainingReach = reach;
        int start = 0;

        while (start < length) {

            final boolean isReachable = start < remainingReach;
            final int end = isReachable ? Cuts.lineEnd(isAllowedInBoth, start, start + width, length) : length;
            final int partWidth = end - start;

            // A part that holds a single character wider than the width takes
            // a row by itself, which shows more than the width
            if (isReachable && partWidth > width) {
                remainingReach += partWidth - width;
            }

            final String actualPart = part(token.actual(), start, end);
            final boolean isLast = end >= length;

            // The first part counts as the change, and the last part carries
            // whatever characters the earlier parts do not account for. The
            // characters are counted as they are in the string, before they
            // were escaped, and without the marker that the first part may
            // start with.
            final int marker = start == 0 ? Math.min(token.textStart, actualPart.length()) : 0;
            final int characters = isLast ?
                    remainingCharacters :
                    Escaper.unescapedLength(actualPart, actualPart.length()) - marker;

            remainingCharacters -= characters;
            parts.add(new Piece(
                    new Token(part(token.expected(), start, end), actualPart, token.change, token.offset + start, marker),
                    characters,
                    isLast ? piece.actualOmitted() : 0,
                    piece.isChange() && start == 0
            ));

            start = end;
        }

        return remainingReach - length;
    }

    /**
     * Obtains the part of the supplied text between the supplied positions.
     *
     * @param text
     *         The text.
     * @param start
     *         The start of the part.
     * @param end
     *         The end of the part.
     *
     * @return The part of the text, which is empty if the text ends before the
     * start.
     */
    private static String part(final String text, final int start, final int end) {

        final int partStart = Math.min(text.length(), start);
        final int partEnd = Math.min(text.length(), end);

        return text.substring(partStart, partEnd);
    }

    private static List<Piece> quoted(final List<Piece> pieces) {

        final List<Piece> quoted = new ArrayList<>(pieces.size() + 2);

        quoted.add(Piece.quote());
        quoted.addAll(pieces);
        quoted.add(Piece.quote());

        return quoted;
    }
}
