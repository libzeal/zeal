package io.github.libzeal.zeal.report.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TruncationTest {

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
