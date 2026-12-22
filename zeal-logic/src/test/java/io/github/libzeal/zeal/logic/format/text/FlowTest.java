package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.text.Flow.Token;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FlowTest {

    private static final Token SPACE = Token.Break.of(" ");

    // Splits the text at the width, keeping whatever is left for the next line
    private static final Flow.Splitter AT_WIDTH = (tokens, width) -> {

        final String text = join(tokens);

        return new Flow.Split(
                List.of(Token.Text.of(text.substring(0, width))),
                List.of(Token.Text.of(text.substring(width)))
        );
    };

    @Test
    void givenTokensThatFit_whenLines_thenSingleLine() {
        assertEquals(List.of("Not all"), lines(Flow.lines(words("Not", "all"), 10, 5, AT_WIDTH)));
    }

    @Test
    void givenTokensWiderThanLine_whenLines_thenBrokenAtLastBreakThatFits() {
        assertEquals(
                List.of("Not all", "those who", "wander"),
                lines(Flow.lines(words("Not", "all", "those", "who", "wander"), 9, 5, AT_WIDTH))
        );
    }

    @Test
    void givenTextTooWideForLine_whenLines_thenSplit() {
        assertEquals(
                List.of("Ring", "bear", "er"),
                lines(Flow.lines(words("Ringbearer"), 4, 5, AT_WIDTH))
        );
    }

    @Test
    void givenBreakAtStartOfLine_whenLines_thenLineNotBrokenThere() {
        assertEquals(List.of(" Sam"), lines(Flow.lines(List.of(SPACE, Token.Text.of("Sam")), 4, 5, AT_WIDTH)));
    }

    @Test
    void givenBreaksAtEndThatDoNotFit_whenLines_thenNextLineStartsWithThem() {
        assertEquals(
                List.of("Sam", " "),
                lines(Flow.lines(List.of(Token.Text.of("Sam"), SPACE), 3, 5, AT_WIDTH))
        );
    }

    @Test
    void givenMoreLinesThanMaximum_whenLines_thenRemainingTokensReturnedWithBreakBeforeThem() {

        final Flow.Result result = Flow.lines(words("Frodo", "Sam", "Merry"), 5, 2, AT_WIDTH);

        assertEquals(List.of("Frodo", "Sam"), lines(result));
        assertEquals(List.of(SPACE, Token.Text.of("Merry")), result.remaining());
    }

    @Test
    void givenSeveralTracks_whenLines_thenEachTrackFitsByItself() {

        final Token removed = new Token.Text(List.of("Sam", ""), 3);
        final Token added = new Token.Text(List.of("", "Rosie"), 5);

        assertEquals(1, Flow.lines(List.of(removed, added), 5, 5, AT_WIDTH).lines().size());
        final Token space = new Token.Break(List.of(" ", " "), 1);

        assertEquals(2, Flow.lines(List.of(removed, added, space, removed), 5, 5, AT_WIDTH).lines().size());
    }

    @Test
    void givenWidthOfEachLine_whenLines_thenEachLineFitsItsWidth() {
        assertEquals(
                List.of("Not all", "those", "who", "wander"),
                lines(Flow.lines(words("Not", "all", "those", "who", "wander"), line -> line == 0 ? 9 : 6, 5, AT_WIDTH))
        );
    }

    @Test
    void givenNoWidth_whenLines_thenEveryLineShowsSomething() {
        assertEquals(List.of("a", "b"), lines(Flow.lines(words("ab"), 0, 5, AT_WIDTH)));
    }

    // The supplied words, separated by spaces
    private static List<Token> words(final String... words) {

        final List<Token> tokens = new ArrayList<>();

        for (final String word : words) {

            if (!tokens.isEmpty()) {
                tokens.add(SPACE);
            }

            tokens.add(Token.Text.of(word));
        }

        return tokens;
    }

    private static List<String> lines(final Flow.Result result) {
        return result.lines().stream().map(FlowTest::join).toList();
    }

    private static String join(final List<Token> tokens) {

        final StringBuilder joined = new StringBuilder();

        for (final Token token : tokens) {
            joined.append(token.texts().getFirst());
        }

        return joined.toString();
    }
}
