package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Omitted;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Same;
import io.github.libzeal.zeal.logic.describe.Description.Diff.Segment;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;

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
         */
        private Token(
                final String expected,
                final String actual,
                final @Nullable Change change,
                final int offset
        ) {
            this.expected = requireNonNull(expected);
            this.actual = requireNonNull(actual);
            this.change = change;
            this.offset = offset;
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
            return new Token(expected, actual, requireNonNull(change), 0);
        }

        private static Token unchanged(final String expected, final String actual) {
            return new Token(expected, actual, null, 0);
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
    record Change(List<Segment> expected, List<Segment> actual) {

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
         * Creates a piece of unchanged text, such as a word or a space.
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
            return new Piece(Token.unchanged(expected, actual), actual.length(), 0, false);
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
            final int maxLines
    ) {

        requireNonNull(tokenizer);

        final List<Piece> pieces = quoted(fitted(pieces(expected, actual, tokenizer), Math.max(1, width - RESERVED_WIDTH)));
        List<List<Piece>> chunks = chunks(pieces, index -> width);
        boolean isTruncated = false;

        if (chunks.size() > maxLines) {

            // The last shown row ends with an ellipsis, which must also fit
            chunks = chunks(pieces, index -> index == maxLines - 1 ? width - ELLIPSIS.length() : width);
            isTruncated = true;
        }

        final List<List<Piece>> shown = chunks.subList(0, Math.min(maxLines, chunks.size()));
        final List<List<Piece>> hidden = chunks.subList(shown.size(), chunks.size());
        int hiddenCharacters = 0;
        int hiddenDiffs = 0;

        for (final List<Piece> chunk : shown) {
            for (final Piece piece : chunk) {
                hiddenCharacters += piece.actualOmitted();
            }
        }

        for (final List<Piece> chunk : hidden) {
            for (final Piece piece : chunk) {

                hiddenCharacters += piece.actualCharacters();

                if (piece.isChange()) {
                    hiddenDiffs++;
                }
            }
        }

        return new Layout(rows(shown, isTruncated), hiddenCharacters, hiddenDiffs);
    }

    private static List<Row> rows(final List<List<Piece>> chunks, final boolean isTruncated) {

        final List<Row> rows = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {

            final List<Token> tokens = new ArrayList<>();

            withoutSurroundingSpaces(chunks.get(i)).forEach(piece -> tokens.add(piece.token()));

            if (isTruncated && i == chunks.size() - 1) {
                tokens.add(Token.unchanged(ELLIPSIS, ELLIPSIS));
            }

            rows.add(new Row(tokens));
        }

        return rows;
    }

    /**
     * Breaks the supplied pair of descriptions into pieces. The unchanged text
     * is broken into words and spaces, and each change between two unchanged
     * segments becomes a single piece, using the token supplied by the
     * tokenizer.
     */
    private static List<Piece> pieces(
            final Diff expected,
            final Diff actual,
            final ChangeTokenizer tokenizer
    ) {
        requireNonNull(expected);
        requireNonNull(actual);

        if (!Diff.isPair(expected, actual)) {
            throw new IllegalArgumentException("The supplied descriptions are not a pair");
        }

        final List<Segment> expectedSegments = expected.segments();
        final List<Segment> actualSegments = actual.segments();
        final List<Piece> pieces = new ArrayList<>();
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

                pieces.addAll(words(expectedText, actualText));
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

                final Change change = new Change(expectedGroup, actualGroup);

                pieces.add(new Piece(
                        tokenizer.tokenize(change),
                        change.actualCharacters(),
                        change.actualOmitted(),
                        change.hasChanges()
                ));
            }
        }

        return pieces;
    }

    /**
     * Breaks the supplied unchanged text into words and the spaces that both
     * strings share. The characters of the texts line up, unless the text is a
     * single character that is shown differently in each string (such as a
     * space and an escaped tab), which is kept as one piece.
     */
    private static List<Piece> words(final String expected, final String actual) {

        if (expected.length() != actual.length()) {
            return List.of(Piece.unchanged(expected, actual));
        }

        final List<Piece> words = new ArrayList<>();
        int start = 0;

        for (int i = 0; i < expected.length(); i++) {
            if (expected.charAt(i) == ' ' && actual.charAt(i) == ' ') {

                if (i > start) {
                    words.add(Piece.unchanged(expected.substring(start, i), actual.substring(start, i)));
                }

                words.add(Piece.unchanged(" ", " "));
                start = i + 1;
            }
        }

        if (start < expected.length()) {
            words.add(Piece.unchanged(expected.substring(start), actual.substring(start)));
        }

        return words;
    }

    /**
     * Splits any piece that is too wide for a line into pieces that fit.
     */
    private static List<Piece> fitted(final List<Piece> pieces, final int width) {

        final List<Piece> fitted = new ArrayList<>();

        for (final Piece piece : pieces) {
            if (piece.width() <= width) {
                fitted.add(piece);
            }
            else {
                fitted.addAll(split(piece, width));
            }
        }

        return fitted;
    }

    private static List<Piece> split(final Piece piece, final int width) {

        final Token token = piece.token();
        final List<Piece> pieces = new ArrayList<>();
        final int count = (piece.width() + width - 1) / width;
        int remainingCharacters = piece.actualCharacters();

        for (int k = 0; k < count; k++) {

            final String actual = part(token.actual(), k, width);
            final boolean isLast = k == count - 1;

            // The first part counts as the change, and the last part carries
            // whatever characters the earlier parts do not account for
            final int characters = isLast ? remainingCharacters : actual.length();

            remainingCharacters -= characters;
            pieces.add(new Piece(
                    new Token(part(token.expected(), k, width), actual, token.change, token.offset + k * width),
                    characters,
                    isLast ? piece.actualOmitted() : 0,
                    piece.isChange() && k == 0
            ));
        }

        return pieces;
    }

    private static String part(final String text, final int index, final int width) {

        final int start = Math.min(text.length(), index * width);
        final int end = Math.min(text.length(), start + width);

        return text.substring(start, end);
    }

    private static List<Piece> quoted(final List<Piece> pieces) {

        final List<Piece> quoted = new ArrayList<>(pieces.size() + 2);

        quoted.add(Piece.quote());
        quoted.addAll(pieces);
        quoted.add(Piece.quote());

        return quoted;
    }

    /**
     * Groups the supplied pieces into chunks, one for each row, breaking both
     * strings at the same points. Rows break at unchanged spaces, so that the
     * pieces between two spaces (such as a change and the unchanged rest of its
     * word, or a quote and the word it encloses) stay together, unless they are
     * too wide for a row by themselves. Every piece belongs to a chunk,
     * including the spaces at which rows break, so that the hidden characters
     * can be counted exactly; the spaces at the start and end of a row are left
     * out when it is shown.
     */
    private static List<List<Piece>> chunks(final List<Piece> pieces, final IntUnaryOperator widthOfLine) {

        final Chunks chunks = new Chunks(widthOfLine);

        for (final List<Piece> word : words(pieces)) {

            if (chunks.fits(word)) {
                chunks.addAll(word);
            }
            else if (word.size() == 1 && word.getFirst().isSpace()) {
                chunks.addAll(word);
                chunks.flush();
            }
            else {

                chunks.flush();

                if (chunks.fits(word)) {
                    chunks.addAll(word);
                }
                else {
                    for (final Piece piece : word) {

                        if (!chunks.fits(List.of(piece))) {
                            chunks.flush();
                        }

                        chunks.addAll(List.of(piece));
                    }
                }
            }
        }

        return chunks.finish();
    }

    private static List<List<Piece>> words(final List<Piece> pieces) {

        final List<List<Piece>> words = new ArrayList<>();
        List<Piece> word = new ArrayList<>();

        for (final Piece piece : pieces) {
            if (piece.isSpace()) {

                if (!word.isEmpty()) {
                    words.add(word);
                    word = new ArrayList<>();
                }

                words.add(List.of(piece));
            }
            else {
                word.add(piece);
            }
        }

        if (!word.isEmpty()) {
            words.add(word);
        }

        return words;
    }

    private static final class Chunks {

        private final IntUnaryOperator widthOfLine;
        private final List<List<Piece>> chunks = new ArrayList<>();
        private List<Piece> chunk = new ArrayList<>();
        private int expectedWidth = 0;
        private int actualWidth = 0;

        private Chunks(final IntUnaryOperator widthOfLine) {
            this.widthOfLine = widthOfLine;
        }

        private boolean fits(final List<Piece> pieces) {

            final int width = widthOfLine.applyAsInt(chunks.size());
            int expected = expectedWidth;
            int actual = actualWidth;

            for (final Piece piece : pieces) {
                expected += piece.token().expected().length();
                actual += piece.token().actual().length();
            }

            return expected <= width && actual <= width;
        }

        private void addAll(final List<Piece> pieces) {
            for (final Piece piece : pieces) {
                chunk.add(piece);
                expectedWidth += piece.token().expected().length();
                actualWidth += piece.token().actual().length();
            }
        }

        private void flush() {
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
                chunk = new ArrayList<>();
                expectedWidth = 0;
                actualWidth = 0;
            }
        }

        private List<List<Piece>> finish() {
            flush();
            return chunks;
        }
    }

    private static List<Piece> withoutSurroundingSpaces(final List<Piece> chunk) {

        int start = 0;
        int end = chunk.size();

        while (start < end && chunk.get(start).isSpace()) {
            start++;
        }

        while (end > start && chunk.get(end - 1).isSpace()) {
            end--;
        }

        return chunk.subList(start, end);
    }
}
