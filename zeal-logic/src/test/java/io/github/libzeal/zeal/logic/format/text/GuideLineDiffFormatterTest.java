package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.CharacterMatcher;
import io.github.libzeal.zeal.logic.describe.Description.Diff;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.logic.format.text.FormatFixtures.renderDiff;
import static org.junit.jupiter.api.Assertions.*;

class GuideLineDiffFormatterTest {

    private static final DiffFormatter FORMATTER = new GuideLineDiffFormatter();

    private static Lines format(final String expected, final String actual, final int width, final int lines) {

        final Diff.Pair pair = Diff.between(expected, actual);

        return renderDiff(FORMATTER.format(pair.expected(), pair.actual(), width, lines));
    }

    @Test
    void givenChanges_whenFormat_thenGuideLinesMarkChanges() {
        assertEquals(
                Lines.of(
                        "Expected : \"Hello, world! Welcome to the zeal library.\"",
                        "                    -                    ^",
                        "Actual   : \"Hello, wrld! Welcome to the Zeal library.\"",
                        "                                        ^"
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 100, 5)
        );
    }

    @Test
    void givenDifferentCaseIgnored_whenFormat_thenEachLineKeepsItsCase() {

        final Diff.Pair pair = Diff.between("Hello World", "hello Worl", CharacterMatcher.IGNORING_CASE);

        assertEquals(
                Lines.of(
                        "Expected : \"Hello World\"",
                        "                      -",
                        "Actual   : \"hello Worl\""
                ),
                renderDiff(FORMATTER.format(pair.expected(), pair.actual(), 100, 5))
        );
    }

    @Test
    void givenMatchingCharactersOfDifferentWidths_whenFormat_thenGuideLinesStayAligned() {

        final CharacterMatcher whitespace = (e, a) -> Character.isWhitespace(e) && Character.isWhitespace(a);
        final Diff.Pair pair = Diff.between("one two three", "one\ttwo thrxe", whitespace);

        assertEquals(
                Lines.of(
                        "Expected : \"one two three\"",
                        "                       ^",
                        "Actual   : \"one\ttwo thrxe\"",
                        "                        ^"
                ),
                renderDiff(FORMATTER.format(pair.expected(), pair.actual(), 100, 5))
        );
    }

    @Test
    void givenInsertion_whenFormat_thenOnlyActualHasGuideLine() {
        assertEquals(
                Lines.of(
                        "Expected : \"The cat sat\"",
                        "Actual   : \"The cat xsat\"",
                        "                    +"
                ),
                format("The cat sat", "The cat xsat", 100, 5)
        );
    }

    @Test
    void givenNarrowWidth_whenFormat_thenBothStringsBrokenAtSamePoint() {
        assertEquals(
                Lines.of(
                        "Expected : \"Hello, world! Welcome",
                        "                    -",
                        "Actual   : \"Hello, wrld! Welcome",
                        "           to the zeal library.\"",
                        "                  ^",
                        "           to the Zeal library.\"",
                        "                  ^"
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 22, 5)
        );
    }

    @Test
    void givenMoreLinesThanMaximum_whenFormat_thenLastLineEndsWithEllipsisAndCaptionCountsRest() {

        final Lines lines = format(
                "aaaa bbbb cccc dddd eeee ffff",
                "aaaa bbbb cccc dddd eeee fffX",
                10,
                2
        );

        assertEquals(
                Lines.of(
                        "Expected : \"aaaa bbbb",
                        "Actual   : \"aaaa bbbb",
                        "           cccc...",
                        "           cccc...",
                        "           (+15 characters, +1 diff)"
                ),
                lines
        );
    }

    @Test
    void givenOmittedText_whenFormat_thenEllipsisShownAndCaptionCountsOmittedCharacters() {

        final String prefix = "a".repeat(100) + " the context is here ";

        final Lines lines = format(prefix + "X", prefix + "Y", 100, 5);

        assertEquals(
                Lines.of(
                        "Expected : \"...the context is here X\"",
                        "                                   ^",
                        "Actual   : \"...the context is here Y\"",
                        "                                   ^",
                        "           (+101 characters)"
                ),
                lines
        );
    }

    @Test
    void givenChangeWiderThanLine_whenFormat_thenChangeSplitAcrossLines() {

        final Lines lines = format("x".repeat(30), "y".repeat(30), 20, 5);

        assertTrue(lines.width() <= "Expected : ".length() + 20, lines.toString());

        // The label also contains an x
        assertEquals(31, lines.toString().chars().filter(c -> c == 'x').count());
    }

    @Test
    void givenChangeWiderThanLineInOnlyOneString_whenFormat_thenOtherStringIsBlank() {
        assertEquals(
                Lines.of(
                        "Expected : \"",
                        "Actual   : \"yyyyy",
                        "            +++++",
                        "           \"",
                        "           yyyyyyy\"",
                        "           +++++++"
                ),
                format("", "y".repeat(12), 10, 5)
        );
    }

    @Test
    void givenTwoLines_whenFormat_thenPartsPairedByLine() {

        final Diff.Pair pair = Diff.between(
                "Not all those who wander are lost.",
                "Not all those who wonder are lost."
        );
        final List<DiffPart> parts = FORMATTER.format(pair.expected(), pair.actual(), 25, 5);

        assertEquals(
                List.of(
                        DiffPart.Expected.class,
                        DiffPart.Actual.class,
                        DiffPart.Expected.class,
                        DiffPart.Actual.class
                ),
                parts.stream().map(DiffPart::getClass).toList()
        );
        assertEquals(
                Lines.of(
                        "Expected : \"Not all those who wander",
                        "                               ^",
                        "Actual   : \"Not all those who wonder",
                        "                               ^",
                        "           are lost.\"",
                        "           are lost.\""
                ),
                renderDiff(parts)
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

    @Test
    void givenCustomContext_whenFormat_thenThatManyUnchangedCharactersShown() {

        final Diff.Pair pair = Diff.between(
                "The quick brown fox jumps over the lazy dog far",
                "The quick brown fox jumps over the lazy dog low"
        );

        assertEquals(
                Lines.of(
                        "Expected : \"... dog far\"",
                        "                    ^^^",
                        "Actual   : \"... dog low\"",
                        "                    ^^^",
                        "           (+39 characters)"
                ),
                renderDiff(new GuideLineDiffFormatter(5).format(pair.expected(), pair.actual(), 100, 5))
        );
    }

    @Test
    void givenNegativeContext_whenCreate_thenIllegalArgumentExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new GuideLineDiffFormatter(-1));
    }

    @Test
    void givenChangeCutWhenCapturedAcrossRows_whenFormat_thenGuideEndsAtChange() {

        final Diff.Pair pair = Diff.between("x".repeat(15_000), "y".repeat(15_000));
        final List<DiffPart> parts = FORMATTER.format(pair.expected(), pair.actual(), 5_002, 5);
        final List<String> last = parts.get(parts.size() - 2).content().render(5_002).asList();

        assertEquals(List.of("xxxxxx...\"", "^^^^^^"), last);
    }

    @Test
    void givenChangeEndingRowWithOnlyClosingQuoteAfter_whenFormat_thenClosingRowHasNoGuide() {

        final Diff.Pair pair = Diff.between("x".repeat(15_000), "y".repeat(15_000));
        final List<DiffPart> parts = FORMATTER.format(pair.expected(), pair.actual(), 5_004, 5);

        assertEquals(List.of("\""), parts.get(parts.size() - 2).content().render(5_004).asList());
    }
}
