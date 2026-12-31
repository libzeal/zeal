package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description.Diff;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.block.Space;
import io.github.libzeal.zeal.report.formatter.text.theme.Theme;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.github.libzeal.zeal.report.test.FormatFixtures.renderDiff;
import static org.junit.jupiter.api.Assertions.*;

class SplitDiffFormatterTest {

    private static final DiffFormatter FORMATTER = new SplitDiffFormatter();
    private static final String START = "The quick brown fox jumps over the lazy dog ";

    private static Lines format(final String expected, final String actual) {
        return format(FORMATTER, expected, actual, 100, 5);
    }

    private static Lines format(
            final DiffFormatter formatter,
            final String expected,
            final String actual,
            final int width,
            final int lines
    ) {

        final Diff.Pair pair = Diff.between(expected, actual);

        return renderDiff(formatter.format(pair.expected(), pair.actual(), width, lines));
    }

    // -------------------------------------------------------------------------
    // format
    // -------------------------------------------------------------------------

    @Test
    void givenChanges_whenFormat_thenChangesMarkedWithEmptyMarkersForMissingText() {
        assertEquals(
                Lines.of(
                        "Expected : \"Hello, w[-o-]rld! Welcome to the [-z-]eal library.\"",
                        "Actual   : \"Hello, w{++}rld! Welcome to the {+Z+}eal library.\"",
                        "Changes  : ~1, -1"
                ),
                format("Hello, world! Welcome to the zeal library.", "Hello, wrld! Welcome to the Zeal library.")
        );
    }

    @Test
    void givenEmptyExpected_whenFormat_thenEmptyMarkersInExpected() {
        assertEquals(
                Lines.of(
                        "Expected : \"[--]\"",
                        "Actual   : \"{+Frodo+}\"",
                        "Changes  : +5"
                ),
                format("", "Frodo")
        );
    }

    @Test
    void givenChangeLongerInActual_whenFormat_thenExtraCharactersCountedAsAdded() {
        assertEquals(
                Lines.of(
                        "Expected : \"down from the [-door-] where\"",
                        "Actual   : \"down from the {+hills+} where\"",
                        "Changes  : ~4, +1"
                ),
                format("down from the door where", "down from the hills where")
        );
    }

    @Test
    void givenChangeLongerInExpected_whenFormat_thenExtraCharactersCountedAsRemoved() {
        assertEquals(
                Lines.of(
                        "Expected : \"Frodo [-Baggins of-] the Shire\"",
                        "Actual   : \"Frodo {+of+} the Shire\"",
                        "Changes  : ~2, -8"
                ),
                format("Frodo Baggins of the Shire", "Frodo of the Shire")
        );
    }

    @Test
    void givenTextWithBrackets_whenFormat_thenMarkersDistinctFromBrackets() {
        assertEquals(
                Lines.of(
                        "Expected : \"{\"fellowship\":[\"Frodo\",\"[-Sam-]\"],\"ring\":[[-1-]]}\"",
                        "Actual   : \"{\"fellowship\":[\"Frodo\",\"{+Gollum+}\"],\"ring\":[{++}]}\"",
                        "Changes  : ~3, +3, -1"
                ),
                format(
                        "{\"fellowship\":[\"Frodo\",\"Sam\"],\"ring\":[1]}",
                        "{\"fellowship\":[\"Frodo\",\"Gollum\"],\"ring\":[]}"
                )
        );
    }

    @Test
    void givenChangedEscapedCharacters_whenFormat_thenCharactersEscapedInsideMarkers() {
        assertEquals(
                Lines.of(
                        "Expected : \"a[-\t-]b\"",
                        "Actual   : \"a{+\n+}b\"",
                        "Changes  : ~1"
                ),
                format("a\tb", "a\nb")
        );
    }

    @Test
    void givenBackslash_whenFormat_thenBackslashEscapedOnce() {
        assertEquals(
                Lines.of(
                        "Expected : \"C:\\[-old-]\"",
                        "Actual   : \"C:\\{+new+}\"",
                        "Changes  : ~3"
                ),
                format("C:\\old", "C:\\new")
        );
    }

    @Test
    void givenChangedLetterWithCombiningAccent_whenFormat_thenLetterAndAccentMarkedTogether() {
        assertEquals(
                Lines.of(
                        "Expected : \"[-E\u0301-]owyn of Rohan\"",
                        "Actual   : \"{+E+}owyn of Rohan\"",
                        "Changes  : ~1, -1"
                ),
                format("E\u0301owyn of Rohan", "Eowyn of Rohan")
        );
    }

    @Test
    void givenUnchangedStartLeavingOutEnough_whenFormat_thenOnlyContextShown() {
        assertEquals(
                Lines.of(
                        "Expected : \"...s over the lazy dog [-far-]\"",
                        "Actual   : \"...s over the lazy dog {+low+}\"",
                        "Changes  : ~3"
                ),
                format(START + "far", START + "low")
        );
    }

    @Test
    void givenUnchangedStartLeavingOutTooLittle_whenFormat_thenShownWhole() {
        assertEquals(
                Lines.of(
                        "Expected : \"The quick brown fox jumps [-far-]\"",
                        "Actual   : \"The quick brown fox jumps {+low+}\"",
                        "Changes  : ~3"
                ),
                format("The quick brown fox jumps far", "The quick brown fox jumps low")
        );
    }

    @Test
    void givenLongUnchangedTextBetweenChanges_whenFormat_thenContextShownAroundEachChange() {
        assertEquals(
                Lines.of(
                        "Expected : \"[-f-]ar The quick brown f...ver the lazy dog end[--]\"",
                        "Actual   : \"{+ne+}ar The quick brown f...ver the lazy dog end{+!+}\"",
                        "Changes  : ~1, +2"
                ),
                format("far " + START + START + "end", "near " + START + START + "end!")
        );
    }

    @Test
    void givenCustomContext_whenFormat_thenThatManyUnchangedCharactersShown() {
        assertEquals(
                Lines.of(
                        "Expected : \"... dog [-far-]The q...\"",
                        "Actual   : \"... dog {+low+}The q...\"",
                        "Changes  : ~3"
                ),
                format(new SplitDiffFormatter(5), START + "far" + START, START + "low" + START, 100, 5)
        );
    }

    @Test
    void givenNoContext_whenFormat_thenOnlyChangesShown() {
        assertEquals(
                Lines.of(
                        "Expected : \"...[-far-]...\"",
                        "Actual   : \"...{+low+}...\"",
                        "Changes  : ~3"
                ),
                format(new SplitDiffFormatter(0), START + "far" + START, START + "low" + START, 100, 5)
        );
    }

    @Test
    void givenContextLargerThanUnchangedText_whenFormat_thenUnchangedTextShownWhole() {

        final Lines lines = format(new SplitDiffFormatter(1_000), START + "far" + START, START + "low" + START, 200, 5);

        assertEquals("Expected : \"" + START + "[-far-]" + START + "\"", lines.toString().lines().findFirst().orElseThrow());
    }

    @Test
    void givenNoChanges_whenFormat_thenUnchangedTextShownWithoutChanges() {
        assertEquals(
                Lines.of(
                        "Expected : \"Frodo\"",
                        "Actual   : \"Frodo\""
                ),
                format("Frodo", "Frodo")
        );
    }

    @Test
    void givenNarrowWidth_whenFormat_thenEachStringWrappedOnItsOwn() {
        assertEquals(
                Lines.of(
                        "Expected : \"Not all those who",
                        "            w[-a-]nder are",
                        "            lost, the old that",
                        "            is strong does not",
                        "            w[--]ither\"",
                        "Actual   : \"Not all those who",
                        "            w{+o+}nder are",
                        "            lost, the old that",
                        "            is strong does not",
                        "            w{+h+}ither\"",
                        "Changes  : ~1, +1"
                ),
                format(
                        FORMATTER,
                        "Not all those who wander are lost, the old that is strong does not wither",
                        "Not all those who wonder are lost, the old that is strong does not whither",
                        20,
                        10
                )
        );
    }

    @Test
    void givenMoreLinesThanMaximum_whenFormat_thenEachStringCutWithCaptionCountingCharactersOfString() {
        assertEquals(
                Lines.of(
                        "Expected : \"Not all those who",
                        "            w[-a-]nder are...",
                        "           (+45 characters)",
                        "Actual   : \"Not all those who",
                        "            w{+o+}nder are...",
                        "           (+46 characters)",
                        "Changes  : ~1, +1"
                ),
                format(
                        FORMATTER,
                        "Not all those who wander are lost, the old that is strong does not wither",
                        "Not all those who wonder are lost, the old that is strong does not whither",
                        20,
                        2
                )
        );
    }

    @Test
    void givenChangeOfOnlySpacesAtLineEnd_whenFormat_thenSpacesKeptOnNextLine() {
        assertEquals(
                Lines.of(
                        "Expected : \"aaaaaaaaaaaaaa",
                        "            [--]bbbb\"",
                        "Actual   : \"aaaaaaaaaaaaaa",
                        "            {+   +}bbbb\"",
                        "Changes  : +3"
                ),
                format(FORMATTER, "aaaaaaaaaaaaaa bbbb", "aaaaaaaaaaaaaa    bbbb", 18, 5)
        );
    }

    @Test
    void givenChangeThatFitsOnLine_whenFormat_thenLineBreaksBeforeChangeRatherThanInsideIt() {
        assertEquals(
                Lines.of(
                        "Expected : \"Frodo [-of-] the",
                        "            Shire went\"",
                        "Actual   : \"Frodo",
                        "            {+ Baggins of+}",
                        "            the Shire went\"",
                        "Changes  : ~2, +9"
                ),
                format(FORMATTER, "Frodo of the Shire went", "Frodo  Baggins of the Shire went", 17, 5)
        );
    }

    @Test
    void givenChangeWiderThanLine_whenFormat_thenChangeBrokenAtSpacesThatAreKept() {
        assertEquals(
                Lines.of(
                        "Expected : \"[-Sam: x-]\"",
                        "Actual   : \"{+Sam: Not all",
                        "            those who",
                        "            wander are",
                        "            lost+}\"",
                        "Changes  : ~6, +32"
                ),
                format(FORMATTER, "Sam: x", "Sam: Not all those who wander are lost", 16, 5)
        );
    }

    @Test
    void givenUnchangedTextLeftOutAfterShownText_whenFormat_thenCaptionCountsCharactersLeftOut() {

        final String around = START + START;
        final Lines lines = format(FORMATTER, around + "far" + around, around + "low" + around, 30, 1);

        // A dropped space, the change, the context after it, and the 68
        // characters behind the last ellipsis
        assertEquals(
                Lines.of(
                        "Expected : \"...s over the lazy dog...",
                        "           (+92 characters)",
                        "Actual   : \"...s over the lazy dog...",
                        "           (+92 characters)",
                        "Changes  : ~3"
                ),
                lines
        );
    }

    @Test
    void givenEscapedCharactersNotShown_whenFormat_thenCaptionCountsOriginalCharacters() {
        assertEquals(
                Lines.of(
                        "Expected : \"a...",
                        "           (+30 characters)",
                        "Actual   : \"a...",
                        "           (+30 characters)",
                        "Changes  : ~1"
                ),
                format(FORMATTER, "a\tb c d e f g h i j k l m n o p", "a\nb c d e f g h i j k l m n o p", 6, 1)
        );
    }

    @Test
    void givenChangeLongerThanLinesReach_whenFormat_thenChangeWrappedAtSpacesAndRestCounted() {
        assertEquals(
                Lines.of(
                        "Expected : \"[-Sam-]\"",
                        "Actual   : \"{+Sam the ring the",
                        "            ring the ring the",
                        "            ring the ring th...",
                        "           (+4453 characters)",
                        "Changes  : ~3, +4501"
                ),
                format(FORMATTER, "Sam", "Sam " + "the ring ".repeat(500), 20, 3)
        );
    }

    @Test
    void givenEmojiPastEndOfLine_whenFormat_thenWholeLineUsedBeforeEllipsis() {

        final String family = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67";
        final Diff.Pair pair = Diff.between("Sam" + family + " far", "Sam" + family + " low");
        final Block expected = FORMATTER.format(pair.expected(), pair.actual(), 5, 1).getFirst().content();

        assertEquals(Lines.of("\"S...", "(+14 characters)"), expected.render(Space.of(5)));
    }

    @Test
    void givenChangeCutWhenCaptured_whenFormat_thenEllipsisInsideMarkersAndWholeChangeCounted() {

        final Diff.Pair pair = Diff.between("x".repeat(15_000), "y".repeat(15_000));
        final List<DiffPart> parts = FORMATTER.format(pair.expected(), pair.actual(), 100, 200);
        final String expected = parts.getFirst().content().render(new Space(100, Theme.defaults().plainSymbols())).toString().replace("\n", "");

        assertTrue(expected.startsWith("\"[-xxx"), expected);
        assertTrue(expected.endsWith("x...-]\""), expected);
        assertEquals(Lines.of("~15000"), parts.getLast().content().render(Space.of(100)));
    }

    @Test
    void givenDescriptionsOfDifferentPairs_whenFormat_thenExceptionThrown() {

        final Diff expected = Diff.between("Frodo", "Sam").expected();
        final Diff actual = Diff.between("Bilbo", "Gollum").actual();

        assertThrows(IllegalArgumentException.class, () -> FORMATTER.format(expected, actual, 100, 5));
    }

    @Test
    void givenSwappedDescriptions_whenFormat_thenExceptionThrown() {

        final Diff.Pair pair = Diff.between("Frodo", "Sam");

        assertThrows(IllegalArgumentException.class, () -> FORMATTER.format(pair.actual(), pair.expected(), 100, 5));
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNegativeContext_whenCreate_thenIllegalArgumentExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> new SplitDiffFormatter(-1));
    }
}
