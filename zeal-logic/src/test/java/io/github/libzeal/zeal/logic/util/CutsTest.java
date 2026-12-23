package io.github.libzeal.zeal.logic.util;

import org.junit.jupiter.api.Test;

import java.text.BreakIterator;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CutsTest {

    private static final String EMOJI = "\uD83D\uDE00";
    private static final String FLAG = "\uD83C\uDDEB\uD83C\uDDF7";
    private static final String FAMILY = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67";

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
    void givenBackslash_whenIsAllowed_thenNotAllowedJustAfterIt() {

        final Cuts.Cursor cuts = Cuts.cursor("Sam\\nGamgee", 0);

        assertTrue(cuts.isAllowed(3));
        assertFalse(cuts.isAllowed(4));
        assertTrue(cuts.isAllowed(5));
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

    @Test
    void givenEndInsideCharacter_whenAtOrBefore_thenBeforeCharacter() {
        assertEquals(3, Cuts.atOrBefore("Sam" + EMOJI, 0, 4));
    }

    @Test
    void givenNoPositionAllowedBeforeEnd_whenAtOrBefore_thenStart() {
        assertEquals(0, Cuts.atOrBefore(FAMILY, 0, 4));
    }

    @Test
    void givenEscapeSequenceAtLimit_whenLineEnd_thenNotSplit() {
        assertEquals(3, Cuts.lineEnd("Sam\\n", 0, 4));
    }

    @Test
    void givenSurrogatePairAtLimit_whenLineEnd_thenNotSplit() {
        assertEquals(3, Cuts.lineEnd("Sam" + EMOJI, 0, 4));
    }

    @Test
    void givenCombiningAccentAtLimit_whenLineEnd_thenNotSplit() {
        assertEquals(5, Cuts.lineEnd("Eowyne\u0301", 0, 6));
    }

    @Test
    void givenEscapeWiderThanLine_whenLineEnd_thenWholeEscapeKept() {
        assertEquals(2, Cuts.lineEnd("\\nx", 0, 1));
    }

    @Test
    void givenCharacterWiderThanLine_whenLineEnd_thenWholeCharacterKept() {
        assertEquals(FAMILY.length(), Cuts.lineEnd(FAMILY + "x", 0, 1));
        assertEquals(1, Cuts.lineEnd("ab", 0, 1));
    }

    @Test
    void givenLineStartingBetweenFlags_whenLineEnd_thenFlagsPairedFromStart() {
        assertEquals(2 * FLAG.length(), Cuts.lineEnd(FLAG + FLAG + "x", FLAG.length(), FLAG.length() + 1));
    }

    @Test
    void givenTwoTexts_whenLineEnd_thenEndAllowedInBoth() {

        final Cuts.Cursor expected = Cuts.cursor("Sam" + EMOJI, 0);
        final Cuts.Cursor actual = Cuts.cursor("Samwi", 0);

        assertEquals(3, Cuts.lineEnd(position -> expected.isAllowed(position) && actual.isAllowed(position), 0, 4, 5));
    }

    @Test
    void givenEveryCharacterNextToLetters_whenIsAllowed_thenSameAsGraphemeClusters() {

        final List<String> mismatches = new ArrayList<>();

        for (char character = 0; character < Character.MAX_VALUE; character++) {

            if (Character.isSurrogate(character) || character == '\\') {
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
}
