package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextBreaksTest {

    private static final String EMOJI = "\uD83D\uDE00";
    private static final String FLAG = "\uD83C\uDDEB\uD83C\uDDF7";
    private static final String FAMILY = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67";

    // -------------------------------------------------------------------------
    // lastBreak
    // -------------------------------------------------------------------------

    @Test
    void givenSpaces_whenLastBreak_thenStartOfLastRunWithinLimit() {
        assertEquals(7, TextBreaks.lastBreak("Not all  those", 0, 9));
    }

    @Test
    void givenSemicolon_whenLastBreak_thenJustAfterSemicolon() {
        assertEquals(4, TextBreaks.lastBreak("x=1;y=2", 0, 6));
    }

    @Test
    void givenSpaceBeforeEllipsis_whenLastBreak_thenNotBrokenThere() {
        assertEquals(5, TextBreaks.lastBreak("Frodo and ...", 0, 12));
    }

    @Test
    void givenSpaceAtStart_whenLastBreak_thenNoBreak() {
        assertEquals(-1, TextBreaks.lastBreak(" Ringbearer", 0, 5));
    }

    @Test
    void givenNoBreak_whenLastBreak_thenNoBreak() {
        assertEquals(-1, TextBreaks.lastBreak("Ringbearer", 0, 5));
    }

    @Test
    void givenSpaceBeforeAccent_whenLastBreak_thenNotBrokenThere() {
        assertEquals(-1, TextBreaks.lastBreak("ab \u0301cd", 0, 4));
    }

    @Test
    void givenSemicolonBeforeAccent_whenLastBreak_thenNotBrokenThere() {
        assertEquals(-1, TextBreaks.lastBreak("ab;\u0301cd", 0, 4));
    }

    @Test
    void givenSpaceBeforeAccentAfterEarlierSpace_whenLastBreak_thenBrokenAtEarlierSpace() {
        assertEquals(2, TextBreaks.lastBreak("ab cd \u0301ef", 0, 7));
    }

    // -------------------------------------------------------------------------
    // spacesEnd
    // -------------------------------------------------------------------------

    @Test
    void givenRunOfSpaces_whenSpacesEnd_thenEndOfRun() {
        assertEquals(6, TextBreaks.spacesEnd("Sam   Rosie", 3, 11));
    }

    @Test
    void givenRunOfSpacesEndingBeforeAccent_whenSpacesEnd_thenSpaceBeforeAccentKept() {
        assertEquals(1, TextBreaks.spacesEnd("  \u0301x", 0, 4));
    }

    // -------------------------------------------------------------------------
    // lineEnd
    // -------------------------------------------------------------------------

    @Test
    void givenSurrogatePairAtLimit_whenLineEnd_thenNotSplit() {
        assertEquals(3, TextBreaks.lineEnd("Sam" + EMOJI, 0, 4));
    }

    @Test
    void givenCombiningAccentAtLimit_whenLineEnd_thenNotSplit() {
        assertEquals(5, TextBreaks.lineEnd("Eowyne\u0301", 0, 6));
    }

    @Test
    void givenCharacterWiderThanLine_whenLineEnd_thenWholeCharacterKept() {
        assertEquals(FAMILY.length(), TextBreaks.lineEnd(FAMILY + "x", 0, 1));
        assertEquals(1, TextBreaks.lineEnd("ab", 0, 1));
    }

    @Test
    void givenLineStartingBetweenFlags_whenLineEnd_thenFlagsPairedFromStart() {
        assertEquals(2 * FLAG.length(), TextBreaks.lineEnd(FLAG + FLAG + "x", FLAG.length(), FLAG.length() + 1));
    }

    @Test
    void givenEscapeSequenceAtLimit_whenLineEnd_thenNotSplit() {
        assertEquals(3, TextBreaks.lineEnd("Sam\\n", 0, 4));
        assertEquals(3, TextBreaks.lineEnd("Sam\\u00A0", 0, 7));
    }

    @Test
    void givenEscapeWiderThanLine_whenLineEnd_thenWholeEscapeKept() {
        assertEquals(2, TextBreaks.lineEnd("\\nx", 0, 1));
        assertEquals(6, TextBreaks.lineEnd("\\u00A0x", 0, 1));
    }

    @Test
    void givenEscapedBackslashBeforeLetter_whenLineEnd_thenCutAfterBackslash() {
        assertEquals(2, TextBreaks.lineEnd("\\\\nx", 0, 2));
    }

    @Test
    void givenEscapeSequenceBeforeSurrogatePairAtLimit_whenLineEnd_thenPairNotSplit() {
        assertEquals(2, TextBreaks.lineEnd("\\n" + EMOJI, 0, 3));
    }

    @Test
    void givenNoRoomBeforeEscapeSequence_whenLineEnd_thenWholeEscapeSequenceKept() {
        assertEquals(2, TextBreaks.lineEnd("\\nx", 0, 0));
    }

    // -------------------------------------------------------------------------
    // cut
    // -------------------------------------------------------------------------

    @Test
    void givenEscapeAtEnd_whenCut_thenWholeEscapeLeftOut() {
        assertEquals("Sam", TextBreaks.cut("Sam\\nGamgee", 4));
        assertEquals("", TextBreaks.cut("\\u00A0", 5));
    }
}
