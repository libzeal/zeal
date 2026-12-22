package io.github.libzeal.zeal.logic.format.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextBreaksTest {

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
    void givenRunOfSpaces_whenSpacesEnd_thenEndOfRun() {
        assertEquals(6, TextBreaks.spacesEnd("Sam   Rosie", 3, 11));
    }

    @Test
    void givenEscapeSequenceAtLimit_whenCut_thenNotSplit() {
        assertEquals(3, TextBreaks.cut("Sam\\n", 0, 4));
    }

    @Test
    void givenSurrogatePairAtLimit_whenCut_thenNotSplit() {
        assertEquals(3, TextBreaks.cut("Sam\uD83D\uDE00", 0, 4));
    }

    @Test
    void givenEscapeWiderThanLine_whenCut_thenWholeEscapeKept() {
        assertEquals(2, TextBreaks.cut("\\nx", 0, 1));
    }

    @Test
    void givenCharacterWiderThanLine_whenCut_thenWholeCharacterKept() {
        assertEquals(2, TextBreaks.cut("\uD83D\uDE00x", 0, 1));
    }

    @Test
    void givenCombiningAccentAtLimit_whenCut_thenNotSplit() {
        assertEquals(5, TextBreaks.cut("Eowyne\u0301", 0, 6));
    }
}
