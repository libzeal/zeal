package io.github.libzeal.zeal.logic.format.text.layout;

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
    void givenEscapeAtEnd_whenCut_thenWholeEscapeLeftOut() {
        assertEquals("Sam", TextBreaks.cut("Sam\\nGamgee", 4));
        assertEquals("", TextBreaks.cut("\\u00A0", 5));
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

    @Test
    void givenRunOfSpacesEndingBeforeAccent_whenSpacesEnd_thenSpaceBeforeAccentKept() {
        assertEquals(1, TextBreaks.spacesEnd("  \u0301x", 0, 4));
    }
}
