package io.github.libzeal.zeal.logic.format.text;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EscaperTest {

    @Test
    void givenControlCharacters_whenEscape_thenEscaped() {
        assertEquals("a\\rb\\nc\\td\\be\\ff", Escaper.escape("a\rb\nc\td\be\ff"));
    }

    @Test
    void givenBackslash_whenEscape_thenBackslashEscaped() {
        assertEquals("C:\\\\new\\n", Escaper.escape("C:\\new\n"));
    }

    @Test
    void givenOtherControlCharacters_whenEscape_thenUnicodeEscaped() {
        assertEquals("\\u0000\\u001B\\u007F\\u0085", Escaper.escape("\u0000\u001B\u007F\u0085"));
    }

    @Test
    void givenInvisibleCharacters_whenEscape_thenUnicodeEscaped() {
        assertEquals(
                "a\\u00A0b\\u200Bc\\uFEFFd\\u202Ee\\u2028f\\u2066g",
                Escaper.escape("a\u00A0b\u200Bc\uFEFFd\u202Ee\u2028f\u2066g")
        );
    }

    @Test
    void givenJoinerAndQuotes_whenEscape_thenUnchanged() {

        final String family = "\uD83D\uDC68\u200D\uD83D\uDC69\u200D\uD83D\uDC67";
        final String text = "\"Frodo\" " + family;

        assertSame(text, Escaper.escape(text));
    }

    @Test
    void givenText_whenEscapedLength_thenLengthOfEscapedText() {
        assertEquals("Sam\\\\\\n\\u00A0".length(), Escaper.escapedLength("Sam\\\n\u00A0", 100));
    }

    @Test
    void givenUnicodeEscapeAtLength_whenEscapeStart_thenWholeEscapeIncluded() {
        assertEquals("ab\\u00A0", Escaper.escapeStart("ab\u00A0cd", 3));
    }

    @Test
    void givenEscapedText_whenUnescapedLength_thenEachEscapeCountsOnce() {

        final String escaped = "Sam\\nGam\\\\gee\\u00A0";

        assertEquals(12, Escaper.unescapedLength(escaped, escaped.length()));
        assertEquals(4, Escaper.unescapedLength(escaped, 5));
    }

    @Test
    void givenEscapeSequences_whenIsWithinEscape_thenOnlyInsideSequences() {

        final String escaped = "a\\nb\\u00A0c";

        assertFalse(Escaper.isWithinEscape(escaped, 0, 1));
        assertTrue(Escaper.isWithinEscape(escaped, 0, 2));
        assertFalse(Escaper.isWithinEscape(escaped, 0, 3));
        assertFalse(Escaper.isWithinEscape(escaped, 0, 4));

        for (int position = 5; position < 10; position++) {
            assertTrue(Escaper.isWithinEscape(escaped, 0, position));
        }

        assertFalse(Escaper.isWithinEscape(escaped, 0, 10));
        assertFalse(Escaper.isWithinEscape(escaped, 0, escaped.length() + 1));
    }

    @Test
    void givenEscapedBackslashBeforeLetter_whenIsWithinEscape_thenLetterNotPartOfEscape() {

        // An escaped backslash followed by an n, rather than a newline
        final String escaped = "\\\\n";

        assertTrue(Escaper.isWithinEscape(escaped, 0, 1));
        assertFalse(Escaper.isWithinEscape(escaped, 0, 2));
    }

    @Test
    void givenText_whenIsEscaped_thenTrueOnlyForEscapedText() {
        assertTrue(Escaper.isEscaped("Sam\\n\\\\\\u00A0"));
        assertFalse(Escaper.isEscaped("Sam\n"));
        assertFalse(Escaper.isEscaped("C:\\new\\"));
        assertFalse(Escaper.isEscaped("\\u00G0"));
        assertFalse(Escaper.isEscaped("\\q"));
    }
}
