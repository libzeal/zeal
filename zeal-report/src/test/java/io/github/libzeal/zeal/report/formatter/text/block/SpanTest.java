package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpanTest {

    private static final Set<Role> ROLES = Set.of(Role.LABEL);
    private static final Span SPAN = new Span(2, 5, ROLES);

    // -------------------------------------------------------------------------
    // continues
    // -------------------------------------------------------------------------

    @Test
    void givenSameRolesAndAdjacent_whenContinues_thenTrue() {
        assertTrue(SPAN.continues(ROLES, 2));
    }

    @Test
    void givenGap_whenContinues_thenFalse() {
        assertFalse(SPAN.continues(ROLES, 1));
    }

    @Test
    void givenOtherRoles_whenContinues_thenFalse() {
        assertFalse(SPAN.continues(Set.of(Role.CAPTION), 2));
    }

    // -------------------------------------------------------------------------
    // moved
    // -------------------------------------------------------------------------

    @Test
    void givenCharacters_whenMoved_thenStartAndEndMoved() {
        assertEquals(List.of(new Span(5, 8, ROLES)), Span.moved(List.of(SPAN), 3));
    }

    @Test
    void givenNoCharacters_whenMoved_thenSameList() {

        final List<Span> spans = List.of(SPAN);

        assertSame(spans, Span.moved(spans, 0));
    }

    @Test
    void givenNoSpans_whenMoved_thenNone() {
        assertEquals(List.of(), Span.moved(List.of(), 3));
    }

    // -------------------------------------------------------------------------
    // join
    // -------------------------------------------------------------------------

    @Test
    void givenBothSides_whenJoin_thenRightMovedAfterLeft() {
        assertEquals(
                List.of(SPAN, new Span(12, 15, ROLES)),
                Span.join(List.of(SPAN), List.of(SPAN), 10)
        );
    }

    @Test
    void givenNothingOnRight_whenJoin_thenLeft() {
        assertEquals(List.of(SPAN), Span.join(List.of(SPAN), List.of(), 10));
    }

    @Test
    void givenNothingOnLeft_whenJoin_thenRightMoved() {
        assertEquals(List.of(new Span(12, 15, ROLES)), Span.join(List.of(), List.of(SPAN), 10));
    }
}
