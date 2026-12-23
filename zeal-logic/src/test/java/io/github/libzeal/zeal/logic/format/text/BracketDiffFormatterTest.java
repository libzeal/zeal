package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static io.github.libzeal.zeal.logic.format.text.FormatFixtures.renderDiff;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BracketDiffFormatterTest {

    private static final DiffFormatter FORMATTER = new BracketDiffFormatter();

    private static Lines format(final String expected, final String actual, final int width, final int lines) {

        final Diff.Pair pair = Diff.between(expected, actual);

        return renderDiff(FORMATTER.format(pair.expected(), pair.actual(), width, lines));
    }

    @Test
    void givenChanges_whenFormat_thenChangesBracketedWithEmptyBracketsForMissingText() {
        assertEquals(
                Lines.of(
                        "Expected : \"Hello, w[o]rld! Welcome to the [z]eal library.\"",
                        "Actual   : \"Hello, w[]rld! Welcome to the [Z]eal library.\""
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 100, 5)
        );
    }

    @Test
    void givenEmptyExpected_whenFormat_thenEmptyBracketsOnExpectedSide() {
        assertEquals(
                Lines.of(
                        "Expected : \"[]\"",
                        "Actual   : \"[abc]\""
                ),
                format("", "abc", 100, 5)
        );
    }

    @Test
    void givenNarrowWidth_whenFormat_thenBothStringsBrokenAtSamePoint() {
        assertEquals(
                Lines.of(
                        "Expected : \"Hello, w[o]rld!",
                        "Actual   : \"Hello, w[]rld!",
                        "           Welcome to the",
                        "           Welcome to the",
                        "           [z]eal library.\"",
                        "           [Z]eal library.\""
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.", 18, 5)
        );
    }

    @Test
    void givenChangeWiderThanRowWithCharacterAtCut_whenFormat_thenCharacterNotSplit() {
        assertEquals(
                Lines.of(
                        "Expected : \"[Frodo",
                        "Actual   : \"[Samwi",
                        "           ]",
                        "           \uD83D\uDE00seXX",
                        "           \"",
                        "           \nYYYYYYYY]\""
                ),
                format("Frodo", "Samwi\uD83D\uDE00seXX\nYYYYYYYY", 12, 10)
        );
    }

    @Test
    void givenChangeWiderThanRowWithEscapeAtCut_whenFormat_thenEscapeNotSplit() {
        assertEquals(
                Lines.of(
                        "Expected : \"[Frodo",
                        "Actual   : \"[Sam\n",
                        "           ]\"",
                        "           Gamgee]\""
                ),
                format("Frodo", "Sam\nGamgee", 8, 10)
        );
    }

    @Test
    void givenCharacterWiderThanRow_whenFormat_thenCharacterGivenItsOwnRow() {

        final Lines lines = format("a\uD83D\uDE00b", "a\uD83D\uDE01b", 1, 10);

        assertTrue(lines.toString().contains("\n           \uD83D\uDE00\n           \uD83D\uDE01\n"));
    }

    @Test
    void givenHiddenEscapedCharactersInSplitChange_whenFormat_thenHiddenCountedAsOriginalCharacters() {

        // "Sam" and 8 of the 10 newlines are shown, leaving 2 newlines and
        // "wise" hidden, without counting the opening bracket
        assertEquals(
                Lines.of(
                        "Expected : \"[Frodo]",
                        "Actual   : \"[Sam\n\n\n",
                        "           ...",
                        "           \n\n\n\n\n...",
                        "           (+6 characters)"
                ),
                format("Frodo", "Sam" + "\n".repeat(10) + "wise", 16, 2)
        );
    }

    @Test
    void givenBackslash_whenFormat_thenBackslashEscapedOnce() {
        assertEquals(
                Lines.of(
                        "Expected : \"C:\\[new]\"",
                        "Actual   : \"C:\\[old]\""
                ),
                format("C:\\new", "C:\\old", 60, 5)
        );
    }

    @Test
    void givenSpaceBeforeAccent_whenFormat_thenRowsNotBrokenThere() {
        assertEquals(
                Lines.of(
                        "Expected : \"Frodo",
                        "Actual   : \"Frodo",
                        "           and \u0301Sam",
                        "           and \u0301Sam",
                        "           [w]alk\"",
                        "           [t]alk\""
                ),
                format("Frodo and \u0301Sam walk", "Frodo and \u0301Sam talk", 12, 5)
        );
    }

    @Test
    void givenUnchangedStartLeavingOutEnough_whenFormat_thenOnlyContextShown() {
        assertEquals(
                Lines.of(
                        "Expected : \"...s over the lazy dog [far]\"",
                        "Actual   : \"...s over the lazy dog [low]\"",
                        "           (+24 characters)"
                ),
                format("The quick brown fox jumps over the lazy dog far", "The quick brown fox jumps over the lazy dog low", 100, 5)
        );
    }

    @Test
    void givenUnchangedStartLeavingOutTooLittle_whenFormat_thenShownWhole() {
        assertEquals(
                Lines.of(
                        "Expected : \"The quick brown fox jumps [far]\"",
                        "Actual   : \"The quick brown fox jumps [low]\""
                ),
                format("The quick brown fox jumps far", "The quick brown fox jumps low", 100, 5)
        );
    }

    @Test
    void givenLongUnchangedTextBetweenChanges_whenFormat_thenContextShownAroundEachChange() {

        final String between = " not all those who wander are lost, the old that is strong does not wither ";

        assertEquals(
                Lines.of(
                        "Expected : \"[X] not all those who w...ong does not wither [X]\"",
                        "Actual   : \"[Y] not all those who w...ong does not wither [Y]\"",
                        "           (+35 characters)"
                ),
                format("X" + between + "X", "Y" + between + "Y", 100, 5)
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
                        "Expected : \"... dog [far]\"",
                        "Actual   : \"... dog [low]\"",
                        "           (+39 characters)"
                ),
                renderDiff(new BracketDiffFormatter(5).format(pair.expected(), pair.actual(), 100, 5))
        );
    }

    @Test
    void givenNoContext_whenFormat_thenOnlyChangesShown() {

        final Diff.Pair pair = Diff.between(
                "The quick brown fox jumps over the lazy dog far",
                "The quick brown fox jumps over the lazy dog low"
        );

        assertEquals(
                Lines.of(
                        "Expected : \"...[far]\"",
                        "Actual   : \"...[low]\"",
                        "           (+44 characters)"
                ),
                renderDiff(new BracketDiffFormatter(0).format(pair.expected(), pair.actual(), 100, 5))
        );
    }

    @Test
    void givenContextLargerThanUnchangedText_whenFormat_thenUnchangedTextShownWhole() {

        final Diff.Pair pair = Diff.between(
                "The quick brown fox jumps over the lazy dog far",
                "The quick brown fox jumps over the lazy dog low"
        );

        assertEquals(
                Lines.of(
                        "Expected : \"The quick brown fox jumps over the lazy dog [far]\"",
                        "Actual   : \"The quick brown fox jumps over the lazy dog [low]\""
                ),
                renderDiff(new BracketDiffFormatter(Integer.MAX_VALUE).format(pair.expected(), pair.actual(), 100, 5))
        );
    }

    @Test
    void givenNoChanges_whenFormat_thenUnchangedTextShownWhole() {

        final String text = "The quick brown fox jumps over the lazy dog";

        assertEquals(
                Lines.of(
                        "Expected : \"" + text + "\"",
                        "Actual   : \"" + text + "\""
                ),
                format(text, text, 100, 5)
        );
    }

    @Test
    void givenNegativeContext_whenCreate_thenIllegalArgumentExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new BracketDiffFormatter(-1));
    }

    @Test
    void givenRunsOfSpacesAtRowBreaks_whenFormat_thenRowsBreakBeforeRunsWithoutLeadingSpaces() {

        final Diff.Pair pair = Diff.between("Frodo  Baggins   of  the    Shire X", "Frodo  Baggins   of  the    Shire Y");

        for (final DiffPart part : new BracketDiffFormatter().format(pair.expected(), pair.actual(), 10, 10)) {
            for (final String line : part.content().render(10).asList()) {
                assertFalse(line.startsWith(" "), line);
                assertTrue(line.length() <= 10, line);
            }
        }
    }
}
