package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BracketDiffFormatterTest {

    private static final DiffFormatter FORMATTER = new BracketDiffFormatter();

    private static List<DiffLine> format(final String expected, final String actual, final int width, final int lines) {

        final Diff.Pair pair = Diff.between(expected, actual);

        return FORMATTER.format(pair.expected(), pair.actual(), width, lines);
    }

    @Test
    void givenChanges_whenFormat_thenChangesBracketedWithEmptyBracketsForMissingText() {
        assertEquals(
                List.of(
                        new DiffLine.Expected("\"Hello, w[o]rld! Welcome to the [z]eal library.\""),
                        new DiffLine.Actual("\"Hello, w[]rld! Welcome to the [Z]eal library.\"")
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 100, 5)
        );
    }

    @Test
    void givenEmptyExpected_whenFormat_thenEmptyBracketsOnExpectedSide() {
        assertEquals(
                List.of(
                        new DiffLine.Expected("\"[]\""),
                        new DiffLine.Actual("\"[abc]\"")
                ),
                format("", "abc", 100, 5)
        );
    }

    @Test
    void givenNarrowWidth_whenFormat_thenBothStringsBrokenAtSamePoint() {
        assertEquals(
                List.of(
                        new DiffLine.Expected("\"Hello, w[o]rld!"),
                        new DiffLine.Actual("\"Hello, w[]rld!"),
                        new DiffLine.Expected("Welcome to the"),
                        new DiffLine.Actual("Welcome to the"),
                        new DiffLine.Expected("[z]eal library.\""),
                        new DiffLine.Actual("[Z]eal library.\"")
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 18, 5)
        );
    }
}
