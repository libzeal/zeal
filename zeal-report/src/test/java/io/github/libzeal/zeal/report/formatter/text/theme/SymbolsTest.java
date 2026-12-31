package io.github.libzeal.zeal.report.formatter.text.theme;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SymbolsTest {

    // -------------------------------------------------------------------------
    // none
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @EnumSource(Role.class)
    void givenRole_whenNone_thenNoSymbols(final Role role) {
        assertEquals(new Symbols.Pair("", ""), Symbols.none().around(role));
    }

    // -------------------------------------------------------------------------
    // Pair
    // -------------------------------------------------------------------------

    @Test
    void givenNullOpening_whenConstructPair_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Symbols.Pair(null, "]"));
    }

    @Test
    void givenNullClosing_whenConstructPair_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> new Symbols.Pair("[", null));
    }
}
