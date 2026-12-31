package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpaceTest {

    private static final Symbols SYMBOLS = role -> new Symbols.Pair("<", ">");

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullSymbols_whenConstruct_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Space(10, null));
    }

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenWidth_whenOf_thenNoSymbols() {

        final Space space = Space.of(10);

        assertEquals(10, space.width());
        assertEquals(Symbols.Pair.NONE, space.symbols().around(Role.REMOVED));
    }

    // -------------------------------------------------------------------------
    // withWidth
    // -------------------------------------------------------------------------

    @Test
    void givenWidth_whenWithWidth_thenSymbolsKept() {
        assertEquals(new Space(20, SYMBOLS), new Space(10, SYMBOLS).withWidth(20));
    }

    // -------------------------------------------------------------------------
    // narrowedBy
    // -------------------------------------------------------------------------

    @Test
    void givenColumns_whenNarrowedBy_thenNarrowerWithSameSymbols() {
        assertEquals(new Space(7, SYMBOLS), new Space(10, SYMBOLS).narrowedBy(3));
    }
}
