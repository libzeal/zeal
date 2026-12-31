package io.github.libzeal.zeal.report.formatter.text.theme;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class DefaultThemeTest {

    private static final Theme THEME = DefaultTheme.INSTANCE;

    // -------------------------------------------------------------------------
    // plainSymbols
    // -------------------------------------------------------------------------

    private static Stream<Arguments> plainSymbols() {
        return Stream.of(
                arguments(Role.REMOVED, new Symbols.Pair("[-", "-]")),
                arguments(Role.ADDED, new Symbols.Pair("{+", "+}")),
                arguments(Role.HEADING, new Symbols.Pair("", ":"))
        );
    }

    @ParameterizedTest(name = "{0}: {1}")
    @MethodSource("plainSymbols")
    void givenRole_whenPlainSymbols_thenItsSymbols(final Role role, final Symbols.Pair expected) {
        assertEquals(expected, THEME.plainSymbols().around(role));
    }

    @ParameterizedTest
    @EnumSource(value = Role.class, mode = EnumSource.Mode.EXCLUDE, names = { "REMOVED", "ADDED", "HEADING" })
    void givenOtherRole_whenPlainSymbols_thenNone(final Role role) {
        assertEquals(Symbols.Pair.NONE, THEME.plainSymbols().around(role));
    }

    // -------------------------------------------------------------------------
    // colorSymbols
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @EnumSource(Role.class)
    void givenRole_whenColorSymbols_thenNone(final Role role) {
        assertEquals(Symbols.Pair.NONE, THEME.colorSymbols().around(role));
    }

    // -------------------------------------------------------------------------
    // colors
    // -------------------------------------------------------------------------

    @Test
    void whenColors_thenDefaultPalette() {
        assertEquals(
                Palette.defaults().color(Set.of(Role.FAILED), "Frodo"),
                THEME.colors().color(Set.of(Role.FAILED), "Frodo")
        );
    }
}
