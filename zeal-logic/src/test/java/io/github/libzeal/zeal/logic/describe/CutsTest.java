package io.github.libzeal.zeal.logic.describe;

import org.junit.jupiter.api.Test;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CutsTest {

    private static final String EMOJI = "\uD83D\uDE00";
    private static final String FLAG = "\uD83C\uDDEB\uD83C\uDDF7";
    private static final String FAMILY = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67";

    // -------------------------------------------------------------------------
    // isAllowed
    // -------------------------------------------------------------------------

    @Test
    void givenAsciiText_whenIsAllowed_thenEveryPositionAllowed() {

        final Cuts.Cursor cuts = Cuts.cursor("Frodo", 0);

        for (int position = 0; position <= 5; position++) {
            assertTrue(cuts.isAllowed(position));
        }
    }

    @Test
    void givenCarriageReturnAndLineFeed_whenIsAllowed_thenNotAllowedBetweenThem() {
        assertFalse(Cuts.cursor("Sam\r\nGamgee", 0).isAllowed(4));
    }

    @Test
    void givenBackslash_whenIsAllowed_thenAllowedJustAfterIt() {
        assertTrue(Cuts.cursor("C:\\new", 0).isAllowed(3));
    }

    @Test
    void givenSurrogatePair_whenIsAllowed_thenNotAllowedInside() {

        final Cuts.Cursor cuts = Cuts.cursor("Sam" + EMOJI + "wise", 0);

        assertTrue(cuts.isAllowed(3));
        assertFalse(cuts.isAllowed(4));
        assertTrue(cuts.isAllowed(5));
    }

    @Test
    void givenCombiningAccent_whenIsAllowed_thenNotAllowedBeforeAccent() {

        final Cuts.Cursor cuts = Cuts.cursor("Eowyne\u0301", 0);

        assertTrue(cuts.isAllowed(5));
        assertFalse(cuts.isAllowed(6));
    }

    @Test
    void givenCharactersMadeOfSeveralCodePoints_whenIsAllowed_thenNotAllowedInside() {

        final Cuts.Cursor flag = Cuts.cursor(FLAG + "x", 0);
        final Cuts.Cursor family = Cuts.cursor(FAMILY + "x", 0);

        for (int position = 1; position < FLAG.length(); position++) {
            assertFalse(flag.isAllowed(position));
        }

        for (int position = 1; position < FAMILY.length(); position++) {
            assertFalse(family.isAllowed(position));
        }

        assertTrue(flag.isAllowed(FLAG.length()));
        assertTrue(family.isAllowed(FAMILY.length()));
    }

    @Test
    void givenStartAndEnd_whenIsAllowed_thenAllowed() {

        final Cuts.Cursor cuts = Cuts.cursor(EMOJI, 0);

        assertTrue(cuts.isAllowed(0));
        assertTrue(cuts.isAllowed(2));
    }

    private static boolean isBoundary(final String text, final int position) {

        final BreakIterator characters = BreakIterator.getCharacterInstance();

        characters.setText(text);

        return characters.isBoundary(position);
    }

    @Test
    void givenEveryCharacterNextToLetters_whenIsAllowed_thenSameAsGraphemeClusters() {

        final List<String> mismatches = new ArrayList<>();

        for (char character = 0; character < Character.MAX_VALUE; character++) {

            if (Character.isSurrogate(character)) {
                continue;
            }

            for (final char letter : new char[]{'a', '\u4E00'}) {
                for (final String pair : List.of("" + letter + character, "" + character + letter)) {

                    final BreakIterator characters = BreakIterator.getCharacterInstance();

                    characters.setText(pair);

                    if (Cuts.cursor(pair, 0).isAllowed(1) != characters.isBoundary(1)) {
                        mismatches.add(String.format("U+%04X", (int) character));
                    }
                }
            }
        }

        assertEquals(List.of(), mismatches);
    }

    @Test
    void givenLongTextOfCharactersThatJoin_whenIsAllowed_thenClustersFoundNearPosition() {

        final String text = ("e\u0301" + FLAG).repeat(5_000);
        final Cuts.Cursor cuts = Cuts.cursor(text, 0);
        final int clusterStart = text.length() - FLAG.length();

        assertTrue(cuts.isAllowed(clusterStart));
        assertFalse(cuts.isAllowed(clusterStart + 2));
        assertFalse(cuts.isAllowed(clusterStart - 1));
    }

    private static String joiningText(final java.util.Random random, final int length) {

        final String[] characters = {"e", "\u0301", "\uD83C\uDDEB", "\uD83C\uDDF7", EMOJI, "\u200D", "\u0E33", "a", " "};
        final StringBuilder text = new StringBuilder();

        while (text.length() < length) {
            text.append(characters[random.nextInt(characters.length)]);
        }

        return text.toString();
    }

    @Test
    void givenLongTextOfCharactersThatJoin_whenIsAllowedForward_thenSameAsGraphemeClusters() {

        final String text = joiningText(new java.util.Random(11), 3_000);
        final Cuts.Cursor cuts = Cuts.cursor(text, 0);

        for (int position = 0; position <= text.length(); position++) {
            assertEquals(isBoundary(text, position), cuts.isAllowed(position), "Position " + position);
        }
    }

    @Test
    void givenLongTextOfCharactersThatJoin_whenIsAllowedBackward_thenSameAsGraphemeClusters() {

        final String text = joiningText(new java.util.Random(12), 3_000);
        final Cuts.Cursor cuts = Cuts.cursor(text, 0);

        for (int position = text.length(); position >= 0; position--) {
            assertEquals(isBoundary(text, position), cuts.isAllowed(position), "Position " + position);
        }
    }

    @Test
    void givenLongTextOfCharactersThatJoin_whenIsAllowedInRandomOrder_thenSameAsGraphemeClusters() {

        final java.util.Random random = new java.util.Random(13);
        final String text = joiningText(random, 3_000);
        final Cuts.Cursor cuts = Cuts.cursor(text, 0);

        for (int i = 0; i < 5_000; i++) {

            final int position = random.nextInt(text.length() + 1);

            assertEquals(isBoundary(text, position), cuts.isAllowed(position), "Position " + position);
        }
    }

    @Test
    void givenCursorStartingInsideText_whenIsAllowed_thenClustersFoundFromStart() {

        // The text is known to be cut at the start, so the regional indicators
        // pair from there, rather than from the start of the whole text
        final String text = "\uDDEB" + FLAG.repeat(3);
        final Cuts.Cursor cuts = Cuts.cursor(text, 1);

        assertTrue(cuts.isAllowed(1 + FLAG.length()));
        assertFalse(cuts.isAllowed(1 + FLAG.length() + 2));
    }

    @Test
    void givenRunOfJoiningCharactersLongerThanContext_whenIsAllowed_thenNoFailure() {

        final String text = "e" + "\u0301".repeat(5_000);
        final Cuts.Cursor cuts = Cuts.cursor(text, 0);

        assertFalse(cuts.isAllowed(4_000));
        assertTrue(cuts.isAllowed(text.length()));
    }

    @Test
    void givenLineBreakBeforeAccent_whenIsAllowed_thenAllowedBetweenThem() {

        final String text = "Sam\r\n\u0301\rx\u0301";

        for (int position = 0; position <= text.length(); position++) {
            assertEquals(isBoundary(text, position), Cuts.cursor(text, 0).isAllowed(position), "Position " + position);
        }
    }

    @Test
    void givenPositionBeforeStart_whenIsAllowed_thenSameAsGraphemeClusters() {

        final String text = "Eowyne\u0301 of Rohan";

        assertFalse(Cuts.cursor(text, 10).isAllowed(6));
        assertTrue(Cuts.cursor(text, 10).isAllowed(7));
    }

    // -------------------------------------------------------------------------
    // atOrBefore
    // -------------------------------------------------------------------------

    @Test
    void givenEndInsideCharacter_whenAtOrBefore_thenBeforeCharacter() {
        assertEquals(3, Cuts.atOrBefore("Sam" + EMOJI, 0, 4));
    }

    @Test
    void givenNoPositionAllowedBeforeEnd_whenAtOrBefore_thenStart() {
        assertEquals(0, Cuts.atOrBefore(FAMILY, 0, 4));
    }

    // -------------------------------------------------------------------------
    // cut
    // -------------------------------------------------------------------------

    @Test
    void givenCharacterAtEnd_whenCut_thenWholeCharacterLeftOut() {
        assertEquals("Sam", Cuts.cut("Sam" + EMOJI, 4));
        assertEquals("", Cuts.cut(FLAG, 2));
    }

    // -------------------------------------------------------------------------
    // keptLength
    // -------------------------------------------------------------------------

    @Test
    void givenStretchNoLongerThanMaximum_whenKeptLength_thenWholeStretchKept() {
        assertEquals(5, Cuts.keptLength(5, 5, kept -> false));
    }

    @Test
    void givenStretchLongerThanMaximum_whenKeptLength_thenMostAllowedUpToMaximumKept() {
        assertEquals(5, Cuts.keptLength(10, 5, kept -> true));
        assertEquals(3, Cuts.keptLength(10, 5, kept -> kept <= 3));
    }

    @Test
    void givenNoCutAllowed_whenKeptLength_thenNothingKept() {
        assertEquals(0, Cuts.keptLength(10, 5, kept -> false));
    }
}
