package io.github.libzeal.zeal.report.formatter.text.block;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RuleTest {

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenText_whenOf_thenSameForAnyWidth() {
        assertEquals("~~*~~", Rule.of("~~*~~").render(1, 2));
    }

    @Test
    void givenNoText_whenOf_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Rule.of(""));
    }

    // -------------------------------------------------------------------------
    // repeat
    // -------------------------------------------------------------------------

    @Test
    void givenCount_whenRepeat_thenPatternRepeated() {
        assertEquals("=-=-=-", Rule.repeat("=-", 3).render(1, 2));
    }

    @Test
    void givenVeryLargeCount_whenRepeat_thenNoWiderThanMaximumWidth() {
        assertEquals(Block.MAXIMUM_WIDTH, Rule.repeat("=-", Integer.MAX_VALUE).render(1, 2).length());
    }

    @ParameterizedTest
    @ValueSource(ints = { 0, -1 })
    void givenCountBelowOne_whenRepeat_thenExceptionThrown(final int count) {
        assertThrows(IllegalArgumentException.class, () -> Rule.repeat("-", count));
    }

    @Test
    void givenNoText_whenRepeat_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Rule.repeat("", 3));
    }

    // -------------------------------------------------------------------------
    // matching
    // -------------------------------------------------------------------------

    @Test
    void givenPattern_whenMatching_thenAsWideAsTitle() {
        assertEquals("=-=-=", Rule.matching("=-").render(5, 20));
    }

    @Test
    void givenNoText_whenMatching_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Rule.matching(""));
    }

    // -------------------------------------------------------------------------
    // full
    // -------------------------------------------------------------------------

    @Test
    void givenPattern_whenFull_thenAsWideAsSpace() {
        assertEquals("=-=-=-=", Rule.full("=-").render(5, 7));
    }

    @Test
    void givenVeryLargeWidth_whenFull_thenNoWiderThanMaximumWidth() {
        assertEquals(Block.MAXIMUM_WIDTH, Rule.full("=").render(5, Integer.MAX_VALUE).length());
    }

    @Test
    void givenNegativeWidth_whenFull_thenEmpty() {
        assertEquals("", Rule.full("=").render(5, -1));
    }

    @Test
    void givenNoText_whenFull_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> Rule.full(""));
    }
}
