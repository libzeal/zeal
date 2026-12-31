package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ArrangedLineTest {

    private static final Set<Role> ADDED = Roles.of(Role.ADDED);

    // -------------------------------------------------------------------------
    // build
    // -------------------------------------------------------------------------

    @Test
    void givenPaddedParts_whenBuild_thenSpansMoved() {

        final ArrangedLine sam = new ArrangedLine("Sam", List.of(new Span(0, 3, ADDED)));
        final ArrangedLine line = new ArrangedLine.Builder(10)
                .add("Frodo", Roles.of())
                .padTo(7)
                .add(sam)
                .padTo(2)
                .build();

        assertEquals(new ArrangedLine("Frodo  Sam", List.of(new Span(7, 10, ADDED))), line);
    }

    // -------------------------------------------------------------------------
    // cutTo
    // -------------------------------------------------------------------------

    @Test
    void givenSpansPastCut_whenCutTo_thenCutOrRemoved() {

        final ArrangedLine line = new ArrangedLine.Builder(10)
                .add("Frodo", ADDED)
                .add("Sam", ADDED)
                .cutTo(3)
                .build();

        assertEquals(new ArrangedLine("Fro", List.of(new Span(0, 3, ADDED))), line);
    }

    // -------------------------------------------------------------------------
    // add
    // -------------------------------------------------------------------------

    @Test
    void givenEmptyText_whenAdd_thenNoSpan() {
        assertEquals(new ArrangedLine(""), new ArrangedLine.Builder(0).add("", ADDED).build());
    }

    // -------------------------------------------------------------------------
    // escaped
    // -------------------------------------------------------------------------

    @Test
    void givenEscapedText_whenEscaped_thenLineOfText() {
        assertEquals(new ArrangedLine("a\\nb", List.of()), ArrangedLine.escaped("a\\nb", List.of()));
    }

    @Test
    void givenTextThatIsNotEscaped_whenEscaped_thenErrorThrown() {
        assertThrows(AssertionError.class, () -> ArrangedLine.escaped("a\nb", List.of()));
    }

    // -------------------------------------------------------------------------
    // colorTo
    // -------------------------------------------------------------------------

    @Test
    void givenSpans_whenColorTo_thenOnlySpansColored() {

        final StringBuilder colored = new StringBuilder();

        new ArrangedLine("Hi Sam!", List.of(new Span(3, 6, ADDED))).colorTo(colored, (roles, text) -> "<" + text + ">");

        assertEquals("Hi <Sam>!", colored.toString());
    }

    @Test
    void givenNeighborsWithSameRoles_whenColorTo_thenColoredAsOne() {

        final StringBuilder colored = new StringBuilder();
        final List<Span> spans = List.of(
                new Span(0, 2, ADDED), new Span(2, 5, ADDED), new Span(5, 6, Roles.of(Role.REMOVED)), new Span(7, 8, ADDED)
        );

        new ArrangedLine("Frodo Sam", spans).colorTo(colored, (roles, text) -> "<" + text + ">");

        assertEquals("<Frodo>< >S<a>m", colored.toString());
    }
}
