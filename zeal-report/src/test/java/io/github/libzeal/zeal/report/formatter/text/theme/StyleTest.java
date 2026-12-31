package io.github.libzeal.zeal.report.formatter.text.theme;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class StyleTest {

    private static final Style YELLOW = Style.color("33");

    // -------------------------------------------------------------------------
    // code
    // -------------------------------------------------------------------------

    private static Stream<Arguments> codes() {
        return Stream.of(
                arguments(Style.none(), ""),
                arguments(Style.bold(), "1"),
                arguments(Style.muted(), "38;5;244"),
                arguments(YELLOW, "33"),
                arguments(YELLOW.with(Style.bold()), "1;33")
        );
    }

    @ParameterizedTest(name = "code \"{1}\"")
    @MethodSource("codes")
    void givenStyle_whenCode_thenItsCode(final Style style, final String expected) {
        assertEquals(expected, style.code());
    }

    // -------------------------------------------------------------------------
    // color
    // -------------------------------------------------------------------------

    @ParameterizedTest
    @ValueSource(strings = { "", "red", "33;", "33m" })
    void givenInvalidCode_whenColor_thenExceptionThrown(final String code) {
        assertThrows(IllegalArgumentException.class, () -> Style.color(code));
    }

    // -------------------------------------------------------------------------
    // withMuted
    // -------------------------------------------------------------------------

    @Test
    void givenMutedCode_whenWithMuted_thenUsedOnlyWhenMuted() {

        final Style style = YELLOW.withMuted("38;5;136");

        assertEquals("33", style.code());
        assertEquals("38;5;136", style.with(Style.muted()).code());
    }

    @Test
    void givenNoColor_whenWithMuted_thenExceptionThrown() {

        final Style bold = Style.bold();

        assertThrows(IllegalStateException.class, () -> bold.withMuted("38;5;136"));
    }

    @Test
    void givenInvalidCode_whenWithMuted_thenExceptionThrown() {
        assertThrows(IllegalArgumentException.class, () -> YELLOW.withMuted("gray"));
    }

    // -------------------------------------------------------------------------
    // with
    // -------------------------------------------------------------------------

    @Test
    void givenOtherColor_whenWith_thenOtherColorUsed() {
        assertEquals("31", YELLOW.with(Style.color("31")).code());
    }

    @Test
    void givenBold_whenWith_thenBoldKept() {
        assertEquals("1;33", Style.bold().with(YELLOW).code());
    }

    @Test
    void givenMuted_whenWith_thenMutedKept() {
        assertEquals("1;38;5;244", Style.muted().with(Style.bold()).code());
    }
}
