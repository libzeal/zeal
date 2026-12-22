package io.github.libzeal.zeal.logic.format.text;

import java.util.*;

/**
 * Places tokens onto lines of a maximum width, filling each line before
 * starting the next. A line can only break at a {@link Token.Break}, and the
 * break at which it does is dropped. If the tokens before the next break are
 * too wide for a line by themselves, they are split by a {@link Splitter}.
 * <p>
 * The flow only decides where lines break. What the tokens hold, how a token
 * that is too wide is split, and how the last line ends when not every token
 * fits are left to the caller.
 *
 * @author Justin Albano
 */
final class Flow {

    private Flow() {
    }

    /**
     * Places the supplied tokens onto lines.
     *
     * @param tokens
     *         The tokens, in order.
     * @param width
     *         The maximum width of each line. A width less than 1 is treated as
     *         1.
     * @param maximumLines
     *         The maximum number of lines.
     * @param splitter
     *         The splitter of tokens that are too wide for a line.
     *
     * @return The lines, along with the tokens that did not fit within the
     * maximum number of lines.
     */
    static Result lines(
            final List<? extends Token> tokens,
            final int width,
            final int maximumLines,
            final Splitter splitter
    ) {

        final Iterator<? extends Token> iterator = tokens.iterator();
        final Result result = lines(iterator, width, maximumLines, splitter);
        final List<Token> remaining = new ArrayList<>(result.remaining());

        iterator.forEachRemaining(remaining::add);

        return new Result(result.lines(), remaining);
    }

    /**
     * Places the tokens of the supplied iterator onto lines, taking only as
     * many tokens as the lines need. This avoids creating the tokens of long
     * text that is not shown.
     *
     * @param tokens
     *         The iterator of the tokens, in order.
     * @param width
     *         The maximum width of each line. A width less than 1 is treated as
     *         1.
     * @param maximumLines
     *         The maximum number of lines.
     * @param splitter
     *         The splitter of tokens that are too wide for a line.
     *
     * @return The lines, along with the tokens that were taken from the
     * iterator but did not fit within the maximum number of lines. The tokens
     * that were never taken are left in the iterator.
     */
    static Result lines(
            final Iterator<? extends Token> tokens,
            final int width,
            final int maximumLines,
            final Splitter splitter
    ) {

        final int lineWidth = Math.max(1, width);
        final Input input = new Input(tokens);
        final List<List<Token>> lines = new ArrayList<>();

        while (input.isNotEmpty() && lines.size() < maximumLines) {
            lines.add(nextLine(input, lineWidth, splitter));
        }

        return new Result(lines, List.copyOf(input.taken));
    }

    private static List<Token> nextLine(final Input input, final int width, final Splitter splitter) {

        final List<Token> line = new ArrayList<>();
        int used = 0;
        int lastBreak = -1;

        while (input.isNotEmpty()) {

            final Token token = input.peekFirst();
            final int tokenWidth = token.width();

            if (token instanceof Token.Break) {

                // A line never breaks before its first token, since the line
                // would be empty
                if (!line.isEmpty() && used <= width) {
                    lastBreak = line.size();
                }
            }
            else if (used + tokenWidth > width) {
                return lastBreak >= 0 ?
                        breakAt(line, lastBreak, input) :
                        split(line, input, width, splitter);
            }

            line.add(input.removeFirst());
            used += tokenWidth;
        }

        // Breaks at the end can still make the line too wide, such as spaces
        // that end the text, in which case the line breaks as it would before
        // any other token that does not fit
        return used > width && lastBreak >= 0 ? breakAt(line, lastBreak, input) : line;
    }

    // The line ends before the break, which is dropped, and whatever followed
    // the break starts the next line
    private static List<Token> breakAt(final List<Token> line, final int index, final Input input) {

        final List<Token> following = line.subList(index + 1, line.size());

        for (int i = following.size() - 1; i >= 0; i--) {
            input.addFirst(following.get(i));
        }

        return new ArrayList<>(line.subList(0, index));
    }

    private static List<Token> split(
            final List<Token> line,
            final Input input,
            final int width,
            final Splitter splitter
    ) {

        line.add(input.removeFirst());

        final Split split = splitter.split(line, width);
        final List<Token> tail = split.tail();

        for (int i = tail.size() - 1; i >= 0; i--) {
            input.addFirst(tail.get(i));
        }

        return split.head();
    }

    // The tokens still to be placed: those taken back from a line, followed by
    // those not yet taken from the iterator
    private static final class Input {

        private final Iterator<? extends Token> source;
        private final Deque<Token> taken = new ArrayDeque<>();

        private Input(final Iterator<? extends Token> source) {
            this.source = source;
        }

        private boolean isNotEmpty() {
            return !taken.isEmpty() || source.hasNext();
        }

        private Token peekFirst() {

            if (taken.isEmpty()) {
                taken.addFirst(source.next());
            }

            assert !taken.isEmpty();

            return taken.peekFirst();
        }

        private Token removeFirst() {
            return taken.isEmpty() ? source.next() : taken.removeFirst();
        }

        private void addFirst(final Token token) {
            taken.addFirst(token);
        }
    }

    /**
     * A piece of what is laid out, with one text for each track. A diff, for
     * example, has two tracks (the expected and actual strings), which break at
     * the same places.
     */
    sealed interface Token {

        /**
         * Obtains the texts of this token, one for each track.
         *
         * @return The texts of this token.
         */
        List<String> texts();

        /**
         * Obtains what this token counts when it is not shown, such as its
         * number of characters.
         *
         * @return What this token counts when it is not shown.
         */
        int hidden();

        /**
         * Obtains the width of this token, which is the width of its widest
         * text.
         *
         * @return The width of this token.
         */
        default int width() {

            int width = 0;

            for (final String text : texts()) {
                width = Math.max(width, text.length());
            }

            return width;
        }

        /**
         * A token that a line never breaks around.
         *
         * @param texts
         *         The texts of the token, one for each track.
         * @param hidden
         *         What the token counts when it is not shown.
         */
        record Text(List<String> texts, int hidden) implements Token {

            /**
             * Creates a token that a line never breaks around.
             *
             * @param texts
             *         The texts of the token, one for each track.
             * @param hidden
             *         What the token counts when it is not shown.
             *
             * @throws NullPointerException
             *         The supplied list is {@code null} or contains a
             *         {@code null} text.
             */
            public Text {
                texts = List.copyOf(texts);
            }

            /**
             * Creates a token with a single track, which counts its characters
             * when it is not shown.
             *
             * @param text
             *         The text of the token.
             *
             * @return The token.
             */
            static Text of(final String text) {
                return new Text(List.of(text), text.length());
            }
        }

        /**
         * A token at which a line can break. If a line breaks at it, the token
         * is dropped; otherwise, it is shown like any other token.
         *
         * @param texts
         *         The texts of the token, one for each track, such as a space.
         * @param hidden
         *         What the token counts when it is not shown.
         */
        record Break(List<String> texts, int hidden) implements Token {

            /**
             * Creates a token at which a line can break.
             *
             * @param texts
             *         The texts of the token, one for each track.
             * @param hidden
             *         What the token counts when it is not shown.
             *
             * @throws NullPointerException
             *         The supplied list is {@code null} or contains a
             *         {@code null} text.
             */
            public Break {
                texts = List.copyOf(texts);
            }

            /**
             * Creates a break with a single track, which counts its characters
             * when it is not shown.
             *
             * @param text
             *         The text of the break, such as a space, or empty text for
             *         a place where a line can break without dropping
             *         anything.
             *
             * @return The break.
             */
            static Break of(final String text) {
                return new Break(List.of(text), text.length());
            }
        }
    }

    /**
     * Splits tokens that are too wide for a line, and that a line cannot break
     * between.
     */
    @FunctionalInterface
    interface Splitter {

        /**
         * Splits the supplied tokens, which are too wide for a line together,
         * into the tokens that fill the line and the tokens that start the next
         * line.
         *
         * @param tokens
         *         The tokens to split, which contain no break except possibly
         *         at the start of the line.
         * @param width
         *         The maximum width of the line.
         *
         * @return The split tokens. The head must not be empty, so that every
         * line shows something.
         */
        Split split(List<Token> tokens, int width);
    }

    /**
     * Tokens split by a {@link Splitter}.
     *
     * @param head
     *         The tokens that fill the line.
     * @param tail
     *         The tokens that start the next line.
     */
    record Split(List<Token> head, List<Token> tail) {
    }

    /**
     * The result of placing tokens onto lines.
     *
     * @param lines
     *         The tokens of each line, in order.
     * @param remaining
     *         The tokens that did not fit within the maximum number of lines.
     */
    record Result(List<List<Token>> lines, List<Token> remaining) {
    }
}
