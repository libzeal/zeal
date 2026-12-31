package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DividerTest {

    // -------------------------------------------------------------------------
    // onlyFirstLine
    // -------------------------------------------------------------------------

    @Test
    void givenOnlyFirstLine_whenCreate_thenRemainingLinesAreSpaces() {
        assertEquals(new Divider(" : ", "   "), Divider.onlyFirstLine(" : "));
    }

    // -------------------------------------------------------------------------
    // everyLine
    // -------------------------------------------------------------------------

    @Test
    void givenEveryLine_whenCreate_thenRepeated() {
        assertEquals(new Divider(" | ", " | "), Divider.everyLine(" | "));
    }

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenDifferentWidths_whenCreate_thenShorterPadded() {
        assertEquals(new Divider("=>", "| "), new Divider("=>", "|"));
        assertEquals(new Divider("= ", "||"), new Divider("=", "||"));
        assertEquals(2, new Divider("=", "||").width());
    }

    @Test
    void givenNull_whenCreate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Divider(null, ""));
        assertThrows(NullPointerException.class, () -> new Divider("", null));
    }
}
