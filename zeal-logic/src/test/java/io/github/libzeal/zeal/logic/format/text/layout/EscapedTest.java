package io.github.libzeal.zeal.logic.format.text.layout;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EscapedTest {

    @Test
    void givenControlCharacters_whenOf_thenEscaped() {
        assertEquals("Not all\\nthose\\twho\\rwander", Escaped.of("Not all\nthose\twho\rwander").toString());
    }

    @Test
    void givenTextWithNothingToEscape_whenOf_thenUnchanged() {

        final String text = "Not all those who wander";

        assertSame(text, Escaped.of(text).toString());
    }

    @Test
    void givenBackslash_whenOf_thenBackslashEscaped() {
        assertEquals("Not all\\\\nthose who wander", Escaped.of("Not all\\nthose who wander").toString());
    }

    @Test
    void givenEscapedTexts_whenJoin_thenJoined() {
        assertEquals("Frodo\\n and Sam", Escaped.join(Escaped.of("Frodo\n"), Escaped.of(" and Sam")).toString());
    }

    @Test
    void givenUnescapedText_whenTrusted_thenAssertionFails() {
        assertThrows(AssertionError.class, () -> Escaped.trusted("Not all\nthose who wander"));
    }

    @Test
    void givenEscapedLine_whenLinesOf_thenNotEscapedAgain() {
        assertEquals(Lines.of("a\nb"), Lines.of(Escaped.trusted("a\\nb")));
    }

    @Test
    void givenSameText_whenEquals_thenEqualWithSameHashCode() {

        final Escaped first = Escaped.of("Frodo\n");
        final Escaped second = Escaped.of("Frodo\n");

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void givenDifferentText_whenEquals_thenNotEqual() {
        assertNotEquals(Escaped.of("Frodo"), Escaped.of("Sam"));
    }

    @Test
    void givenOtherType_whenEquals_thenNotEqual() {
        assertNotEquals(Escaped.of("Frodo"), (Object) "Frodo");
    }
}
