package io.github.libzeal.zeal.logic.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EscaperTest {

    @Test
    void givenControlCharacters_whenEscape_thenEscaped() {
        assertEquals("a\\rb\\nc\\td", Escaper.escape("a\rb\nc\td"));
    }

    @Test
    void givenEscapedText_whenEscape_thenUnchanged() {

        final String escaped = Escaper.escape("a\nb");

        assertEquals(escaped, Escaper.escape(escaped));
    }
}
