package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.CharacterMatcher;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GuideLineDiffFormatterTest {

    private static final DiffFormatter FORMATTER = new GuideLineDiffFormatter();

    private static List<DiffLine> format(final String expected, final String actual, final int width, final int lines) {

        final Diff.Pair pair = Diff.between(expected, actual);

        return FORMATTER.format(pair.expected(), pair.actual(), width, lines);
    }

    @Test
    void givenChanges_whenFormat_thenGuideLinesMarkChanges() {
        assertEquals(
                List.of(
                        new DiffLine.Expected("\"Hello, world! Welcome to the zeal library.\""),
                        new DiffLine.Guide("         -                    ^"),
                        new DiffLine.Actual("\"Hello, wrld! Welcome to the Zeal library.\""),
                        new DiffLine.Guide("                             ^")
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 100, 5)
        );
    }

    @Test
    void givenDifferentCaseIgnored_whenFormat_thenEachLineKeepsItsCase() {

        final Diff.Pair pair = Diff.between("Hello World", "hello Worl", CharacterMatcher.IGNORING_CASE);

        assertEquals(
                List.of(
                        new DiffLine.Expected("\"Hello World\""),
                        new DiffLine.Guide("           -"),
                        new DiffLine.Actual("\"hello Worl\"")
                ),
                FORMATTER.format(pair.expected(), pair.actual(), 100, 5)
        );
    }

    @Test
    void givenMatchingCharactersOfDifferentWidths_whenFormat_thenGuideLinesStayAligned() {

        final CharacterMatcher whitespace = (e, a) -> Character.isWhitespace(e) && Character.isWhitespace(a);
        final Diff.Pair pair = Diff.between("one two three", "one\ttwo thrxe", whitespace);

        assertEquals(
                List.of(
                        new DiffLine.Expected("\"one two three\""),
                        new DiffLine.Guide("            ^"),
                        new DiffLine.Actual("\"one\\ttwo thrxe\""),
                        new DiffLine.Guide("             ^")
                ),
                FORMATTER.format(pair.expected(), pair.actual(), 100, 5)
        );
    }

    @Test
    void givenInsertion_whenFormat_thenOnlyActualHasGuideLine() {
        assertEquals(
                List.of(
                        new DiffLine.Expected("\"The cat sat\""),
                        new DiffLine.Actual("\"The cat xsat\""),
                        new DiffLine.Guide("         +")
                ),
                format("The cat sat", "The cat xsat", 100, 5)
        );
    }

    @Test
    void givenNarrowWidth_whenFormat_thenBothStringsBrokenAtSamePoint() {
        assertEquals(
                List.of(
                        new DiffLine.Expected("\"Hello, world! Welcome"),
                        new DiffLine.Guide("         -"),
                        new DiffLine.Actual("\"Hello, wrld! Welcome"),
                        new DiffLine.Expected("to the zeal library.\""),
                        new DiffLine.Guide("       ^"),
                        new DiffLine.Actual("to the Zeal library.\""),
                        new DiffLine.Guide("       ^")
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 22, 5)
        );
    }

    @Test
    void givenMoreLinesThanMaximum_whenFormat_thenLastLineEndsWithEllipsisAndCaptionCountsRest() {

        final List<DiffLine> lines = format(
                "aaaa bbbb cccc dddd eeee ffff",
                "aaaa bbbb cccc dddd eeee fffX",
                10,
                2
        );

        assertEquals(
                List.of(
                        new DiffLine.Expected("\"aaaa bbbb"),
                        new DiffLine.Actual("\"aaaa bbbb"),
                        new DiffLine.Expected("cccc..."),
                        new DiffLine.Actual("cccc..."),
                        new DiffLine.Caption("(+14 characters, +1 diff)")
                ),
                lines
        );
    }

    @Test
    void givenOmittedText_whenFormat_thenEllipsisShownAndCaptionCountsOmittedCharacters() {

        final String prefix = "a".repeat(100) + " the context is here ";

        final List<DiffLine> lines = format(prefix + "X", prefix + "Y", 100, 5);

        assertEquals(
                List.of(
                        new DiffLine.Expected("\"...the context is here X\""),
                        new DiffLine.Guide("                        ^"),
                        new DiffLine.Actual("\"...the context is here Y\""),
                        new DiffLine.Guide("                        ^"),
                        new DiffLine.Caption("(+101 characters)")
                ),
                lines
        );
    }

    @Test
    void givenChangeWiderThanLine_whenFormat_thenChangeSplitAcrossLines() {

        final List<DiffLine> lines = format("x".repeat(30), "y".repeat(30), 20, 5);

        assertTrue(lines.stream().allMatch(line -> line.text().length() <= 20), lines.toString());
        assertEquals(
                30,
                lines.stream()
                        .filter(line -> line instanceof DiffLine.Expected)
                        .mapToLong(line -> line.text().chars().filter(c -> c == 'x').count())
                        .sum()
        );
    }

    @Test
    void givenDescriptionsOfDifferentPairs_whenFormat_thenExceptionThrown() {

        final Diff.Pair first = Diff.between("a", "b");
        final Diff.Pair second = Diff.between("a", "b");

        assertThrows(
                IllegalArgumentException.class,
                () -> FORMATTER.format(first.expected(), second.actual(), 100, 5)
        );
    }
}
