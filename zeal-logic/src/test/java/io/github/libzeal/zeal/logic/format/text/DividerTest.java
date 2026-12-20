package io.github.libzeal.zeal.logic.format.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DividerTest {

    @Test
    void givenOnlyFirstLine_whenCreate_thenRemainingLinesAreSpaces() {
        assertEquals(new Divider(" : ", "   "), Divider.onlyFirstLine(" : "));
        assertEquals(Lines.of(" : ", "   ", "   "), Divider.onlyFirstLine(" : ").lines(3));
    }

    @Test
    void givenEveryLine_whenCreate_thenRepeated() {
        assertEquals(Lines.of(" | ", " | "), Divider.everyLine(" | ").lines(2));
    }

    @Test
    void givenDifferentWidths_whenCreate_thenShorterPadded() {
        assertEquals(new Divider("=>", "| "), new Divider("=>", "|"));
        assertEquals(new Divider("= ", "||"), new Divider("=", "||"));
        assertEquals(2, new Divider("=", "||").width());
    }

    @Test
    void givenNoHeight_whenLines_thenEmpty() {
        assertEquals(Lines.empty(), Divider.everyLine("|").lines(0));
    }

    @Test
    void givenNull_whenCreate_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Divider(null, ""));
        assertThrows(NullPointerException.class, () -> new Divider("", null));
    }
}
