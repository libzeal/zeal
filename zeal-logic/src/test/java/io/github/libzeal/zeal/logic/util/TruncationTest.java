package io.github.libzeal.zeal.logic.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TruncationTest {

    private static final String EMOJI = "\uD83D\uDE00";
    private static final String FLAG = "\uD83C\uDDEB\uD83C\uDDF7";

    @Test
    void givenCharacterAtEnd_whenCut_thenWholeCharacterLeftOut() {
        assertEquals("Sam", Truncation.cut("Sam" + EMOJI, 4));
        assertEquals("", Truncation.cut(FLAG, 2));
    }

    @Test
    void givenCountAndLabel_whenCaption_thenCountAndLabelInParentheses() {
        assertEquals("(+40 more)", Truncation.caption(40, "more"));
    }

    @Test
    void givenCount_whenCaption_thenCountInParentheses() {
        assertEquals("(+6)", Truncation.caption(6));
    }

    @Test
    void givenSingularAndPlural_whenCaption_thenLabelMatchesCount() {
        assertEquals("(+1 character)", Truncation.caption(1, "character", "characters"));
        assertEquals("(+240 characters)", Truncation.caption(240, "character", "characters"));
    }
}
