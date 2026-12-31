package io.github.libzeal.zeal.report.notation;

import io.github.libzeal.zeal.report.notation.Notation.Enclosure;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class NotationTest {

    // -------------------------------------------------------------------------
    // Constants
    // -------------------------------------------------------------------------

    @Test
    void whenEllipsis_thenThreeDots() {
        assertEquals("...", Notation.ellipsis());
    }

    @Test
    void whenSeparator_thenCommaAndSpace() {
        assertEquals(", ", Notation.separator());
    }

    @Test
    void whenKeyValue_thenEqualsSign() {
        assertEquals("=", Notation.keyValue());
    }

    @Test
    void whenMore_thenMore() {
        assertEquals("more", Notation.more());
    }

    // -------------------------------------------------------------------------
    // count
    // -------------------------------------------------------------------------

    @Test
    void givenCount_whenCount_thenInParentheses() {
        assertEquals("(+9)", Notation.count(9));
    }

    @Test
    void givenLabel_whenCount_thenAfterCount() {
        assertEquals("(+9 walkers)", Notation.count(9, "walkers"));
    }

    // -------------------------------------------------------------------------
    // Enclosure
    // -------------------------------------------------------------------------

    private static Stream<Arguments> enclosures() {
        return Stream.of(
                arguments(Enclosure.none(), "ring"),
                arguments(Enclosure.sequence(), "[ring]"),
                arguments(Enclosure.map(), "{ring}"),
                arguments(Enclosure.negated(), "not[ring]")
        );
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("enclosures")
    void givenText_whenAround_thenEnclosed(final Enclosure enclosure, final String expected) {
        assertEquals(expected, enclosure.around("ring"));
    }

    @Test
    void givenInnerEnclosure_whenAround_thenNested() {
        assertEquals("not[{ring}]", Enclosure.negated().around(Enclosure.map()).around("ring"));
    }
}
