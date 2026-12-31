package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EscaperTest {

    // -------------------------------------------------------------------------
    // escape
    // -------------------------------------------------------------------------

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
    void givenBuilder_whenEscape_thenEscapedTextAppended() {

        final StringBuilder escaped = new StringBuilder("Frodo ");

        Escaper.escape(escaped, "Sam\tGamgee\n");
        Escaper.escape(escaped, " of the Shire");

        assertEquals("Frodo Sam\\tGamgee\\n of the Shire", escaped.toString());
    }

    @Test
    void givenSoftHyphenAndWordJoiner_whenEscape_thenUnicodeEscaped() {
        assertEquals("Ring\\u00ADbearer\\u2060Frodo", Escaper.escape("Ring\u00ADbearer\u2060Frodo"));
    }

    @Test
    void givenSurrogatePair_whenEscape_thenUnchanged() {

        final String text = "Frodo \uD83D\uDE00";

        assertSame(text, Escaper.escape(text));
    }

    @Test
    void givenLoneHighSurrogate_whenEscape_thenUnicodeEscaped() {
        assertEquals("a\\uD83Db", Escaper.escape("a\uD83Db"));
    }

    @Test
    void givenLoneHighSurrogateAtEnd_whenEscape_thenUnicodeEscaped() {
        assertEquals("a\\uD83D", Escaper.escape("a\uD83D"));
    }

    @Test
    void givenLoneLowSurrogate_whenEscape_thenUnicodeEscaped() {
        assertEquals("\\uDE00b", Escaper.escape("\uDE00b"));
    }

    @Test
    void givenSurrogatesInReverseOrder_whenEscape_thenBothEscaped() {
        assertEquals("\\uDE00\\uD83D", Escaper.escape("\uDE00\uD83D"));
    }

    @Test
    void givenLoneSurrogateNextToPair_whenEscape_thenOnlyLoneSurrogateEscaped() {
        assertEquals("\\uD83D\uD83D\uDE00", Escaper.escape("\uD83D\uD83D\uDE00"));
    }

    @Test
    void givenSurrogates_whenEscape_thenOnlyLoneHalvesEscaped() {

        final String text = "\uD83D\uDE00\uD83D";

        assertEquals("\uD83D\uDE00\\uD83D", Escaper.escape(text));
        assertEquals(8, Escaper.escapedLength(text, Integer.MAX_VALUE - 1));
    }

    @Test
    void givenEveryCharacterOfBasicPlane_whenEscape_thenEscapedOnlyIfRuleSaysSo() {
        for (char character = 0; character < Character.MAX_VALUE; character++) {
            if (!Character.isSurrogate(character)) {

                final String text = String.valueOf(character);
                final boolean isEscaped = !Escaper.escape(text).equals(text);

                assertEquals(Escaper.isEscapedCharacter(character), isEscaped, () -> Integer.toHexString(text.charAt(0)));
                assertEquals(Escaper.escape(text).length(), Escaper.escapedLength(text, Integer.MAX_VALUE - 1));
            }
        }
    }

    @Test
    void givenSpacesOtherThanPlainSpace_whenEscape_thenUnicodeEscaped() {
        assertEquals("a\\u2002b\\u202Fc\\u3164d", Escaper.escape("a\u2002b\u202Fc\u3164d"));
    }

    @Test
    void givenIdeographicSpace_whenEscape_thenUnchanged() {

        final String text = "\u6307\u8F2A\u3000\u7269\u8A9E";

        assertSame(text, Escaper.escape(text));
    }

    @Test
    void givenCombiningGraphemeJoiner_whenEscape_thenUnicodeEscaped() {
        assertEquals("a\\u034Fb", Escaper.escape("a\u034Fb"));
    }

    @Test
    void givenCharactersThatJoinVisibleCharacters_whenEscape_thenUnchanged() {

        final String heart = "\u2764\uFE0F";
        final String persian = "\u0645\u06CC\u200C\u062E\u0648\u0627\u0647\u0645";
        final String england = "\uD83C\uDFF4\uDB40\uDC67\uDB40\uDC62\uDB40\uDC65\uDB40\uDC6E\uDB40\uDC67\uDB40\uDC7F";
        final String arabicNumber = "\u0600\u0661\u0662";
        final String text = heart + persian + england + arabicNumber;

        assertSame(text, Escaper.escape(text));
    }

    @Test
    void givenPrivateUseAndUnassignedCharacters_whenEscape_thenUnchanged() {

        final String text = "\uE000\u0378";

        assertSame(text, Escaper.escape(text));
    }

    @Test
    void givenFormatCharacterOutsideBasicPlane_whenEscape_thenBothHalvesEscaped() {
        assertEquals("a\\uD834\\uDD73b\\uDB40\\uDC01", Escaper.escape("a\uD834\uDD73b\uDB40\uDC01"));
    }

    @Test
    void givenEveryCharacterOutsideBasicPlane_whenEscape_thenEscapedOnlyIfRuleSaysSo() {
        for (int character = Character.MIN_SUPPLEMENTARY_CODE_POINT; character <= Character.MAX_CODE_POINT; character++) {

            final String text = Character.toString(character);
            final boolean isEscaped = !Escaper.escape(text).equals(text);
            final int codePoint = character;

            assertEquals(Escaper.isEscapedCharacter(character), isEscaped, () -> Integer.toHexString(codePoint));
        }
    }

    @Test
    void givenPairInPlaneWithoutEscapedCharacters_whenEscape_thenNotEscaped() {

        final String emoji = "\uD83D\uDE00";

        assertSame(emoji, Escaper.escape(emoji));
    }

    @Test
    void givenPairOfEscapedCharacterInPlaneOfEscapedCharacters_whenEscape_thenEachHalfEscaped() {
        assertEquals("\\uDB40\\uDC01", Escaper.escape("\uDB40\uDC01"));
    }

    @Test
    void givenPairOfVisibleCharacterInPlaneOfEscapedCharacters_whenEscape_thenNotEscaped() {

        // A musical symbol, in the plane of the musical format controls
        final String symbol = "\uD834\uDD1E";

        assertSame(symbol, Escaper.escape(symbol));
    }

    @Test
    void givenLoneLowSurrogateAtStart_whenEscape_thenEscaped() {
        assertEquals("\\uDE00Frodo", Escaper.escape("\uDE00Frodo"));
    }

    @Test
    void givenFormatControlsInEveryPlaneOfEscapedCharacters_whenEscape_thenEscaped() {
        assertEquals("\\uD80D\\uDC30", Escaper.escape("\uD80D\uDC30"));
        assertEquals("\\uD82F\\uDCA0", Escaper.escape("\uD82F\uDCA0"));
        assertEquals("\\uD834\\uDD73", Escaper.escape("\uD834\uDD73"));
        assertEquals("\\uDB43\\uDC00", Escaper.escape("\uDB43\uDC00"));
    }

    // -------------------------------------------------------------------------
    // escapedLength
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenEscapedLength_thenLengthOfEscapedText() {
        assertEquals("Sam\\\\\\n\\u00A0".length(), Escaper.escapedLength("Sam\\\n\u00A0", 100));
    }

    @Test
    void givenFormatCharacterOutsideBasicPlane_whenEscapedLength_thenBothEscapesCounted() {

        final String text = "a\uD834\uDD73";

        assertEquals(13, Escaper.escapedLength(text, Integer.MAX_VALUE - 1));
        assertTrue(Escaper.isEscaped(Escaper.escape(text)));
        assertFalse(Escaper.isEscaped(text));
    }

    // -------------------------------------------------------------------------
    // escapeStart
    // -------------------------------------------------------------------------

    @Test
    void givenUnicodeEscapeAtLength_whenEscapeStart_thenWholeEscapeIncluded() {
        assertEquals("ab\\u00A0", Escaper.escapeStart("ab\u00A0cd", 3));
    }

    @Test
    void givenSurrogatePairAtLength_whenEscapeStart_thenPairKeptWhole() {

        // The 4th escaped character is the first half of the emoji, so its
        // second half is included rather than escaped as missing
        assertEquals("abc\uD83D\uDE00", Escaper.escapeStart("abc\uD83D\uDE00def", 3));
    }

    // -------------------------------------------------------------------------
    // unescapedLength
    // -------------------------------------------------------------------------

    @Test
    void givenEscapedText_whenUnescapedLength_thenEachEscapeCountsOnce() {

        final String escaped = "Sam\\nGam\\\\gee\\u00A0";

        assertEquals(12, Escaper.unescapedLength(escaped, 0, escaped.length()));
        assertEquals(4, Escaper.unescapedLength(escaped, 0, 5));
    }

    @Test
    void givenStartOfEscapedText_whenUnescapedLength_thenCountedFromStart() {

        final String escaped = "Sam\\nGamgee";

        assertEquals(7, Escaper.unescapedLength(escaped, 3, escaped.length()));
        assertEquals(6, Escaper.unescapedLength(escaped, 5, escaped.length()));
    }

    @Test
    void givenBackslashAtEnd_whenUnescapedLength_thenCountedOnce() {
        assertEquals(4, Escaper.unescapedLength("Sam\\", 0, 4));
    }

    // -------------------------------------------------------------------------
    // isWithinEscape
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // isEscaped
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenIsEscaped_thenTrueOnlyForEscapedText() {
        assertTrue(Escaper.isEscaped("Sam\\n\\\\\\u00A0"));
        assertFalse(Escaper.isEscaped("Sam\n"));
        assertFalse(Escaper.isEscaped("C:\\new\\"));
        assertFalse(Escaper.isEscaped("\\u00G0"));
        assertFalse(Escaper.isEscaped("\\q"));
    }

    @Test
    void givenSurrogates_whenIsEscaped_thenTrueOnlyForPairsAndEscapedHalves() {
        assertTrue(Escaper.isEscaped("\uD83D\uDE00"));
        assertTrue(Escaper.isEscaped("\\uD83D"));
        assertFalse(Escaper.isEscaped("\uD83D"));
        assertFalse(Escaper.isEscaped("a\uDE00"));
    }

    @Test
    void givenUnicodeEscapeCutShort_whenIsEscaped_thenFalse() {
        assertFalse(Escaper.isEscaped("\\u12"));
    }

    @Test
    void givenLoneLowSurrogateAtStart_whenIsEscaped_thenFalse() {
        assertFalse(Escaper.isEscaped("\uDE00"));
    }

    @Test
    void givenPrivateUsePairInLastPlane_whenIsEscaped_thenTrue() {
        assertTrue(Escaper.isEscaped("\uDBFF\uDFFD"));
    }
}
