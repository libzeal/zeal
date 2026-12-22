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

        final Cuts cuts = Cuts.of("Frodo");

        for (int position = 0; position <= 5; position++) {
            assertTrue(cuts.isAllowed(position));
        }
    }

    @Test
    void givenCarriageReturnAndLineFeed_whenIsAllowed_thenNotAllowedBetweenThem() {
        assertFalse(Cuts.of("Sam\r\nGamgee").isAllowed(4));
    }

    @Test
    void givenBackslash_whenIsAllowed_thenNotAllowedJustAfterIt() {

        final Cuts cuts = Cuts.of("Sam\\nGamgee");

        assertTrue(cuts.isAllowed(3));
        assertFalse(cuts.isAllowed(4));
        assertTrue(cuts.isAllowed(5));
    }

    @Test
    void givenSurrogatePair_whenIsAllowed_thenNotAllowedInside() {

        final Cuts cuts = Cuts.of("Sam" + EMOJI + "wise");

        assertTrue(cuts.isAllowed(3));
        assertFalse(cuts.isAllowed(4));
        assertTrue(cuts.isAllowed(5));
    }

    @Test
    void givenCombiningAccent_whenIsAllowed_thenNotAllowedBeforeAccent() {

        final Cuts cuts = Cuts.of("Eowyne\u0301");

        assertTrue(cuts.isAllowed(5));
        assertFalse(cuts.isAllowed(6));
    }

    @Test
    void givenCharactersMadeOfSeveralCodePoints_whenIsAllowed_thenNotAllowedInside() {

        final Cuts flag = Cuts.of(FLAG + "x");
        final Cuts family = Cuts.of(FAMILY + "x");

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

        final Cuts cuts = Cuts.of(EMOJI);

        assertTrue(cuts.isAllowed(0));
        assertTrue(cuts.isAllowed(2));
    }

    @Test
    void givenEndInsideCharacter_whenAtOrBefore_thenBeforeCharacter() {
        assertEquals(3, Cuts.of("Sam" + EMOJI).atOrBefore(0, 4));
    }

    @Test
    void givenNoPositionAllowedBeforeEnd_whenAtOrBefore_thenStart() {
        assertEquals(0, Cuts.of(FAMILY).atOrBefore(0, 4));
    }

    @Test
    void givenCharacterAfterStart_whenAfter_thenEndOfCharacter() {
        assertEquals(FAMILY.length(), Cuts.of(FAMILY + "x").after(0));
        assertEquals(1, Cuts.of("ab").after(0));
    }

    @Test
    void givenCharacterAtEnd_whenTruncationCut_thenWholeCharacterLeftOut() {
        assertEquals("Sam", Truncation.cut("Sam" + EMOJI, 4));
        assertEquals("", Truncation.cut(FLAG, 2));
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

                    if (Cuts.of(pair).isAllowed(1) != characters.isBoundary(1)) {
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
        final Cuts cuts = Cuts.of(text);
        final int clusterStart = text.length() - FLAG.length();

        assertTrue(cuts.isAllowed(clusterStart));
        assertFalse(cuts.isAllowed(clusterStart + 2));
        assertFalse(cuts.isAllowed(clusterStart - 1));
    }
}
