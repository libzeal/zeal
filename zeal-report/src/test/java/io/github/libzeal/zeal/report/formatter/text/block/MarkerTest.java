package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MarkerTest {

    private static final Marker MARKER = Marker.of(role -> switch (role) {
        case REMOVED -> new Symbols.Pair("[-", "-]");
        case ADDED -> new Symbols.Pair("{+", "+}");
        default -> Symbols.Pair.NONE;
    });

    private static List<String> textsOf(final List<SingleRun> runs) {
        return runs.stream().map(Run::text).toList();
    }

    // -------------------------------------------------------------------------
    // within
    // -------------------------------------------------------------------------

    @Test
    void givenNoRoles_whenWithin_thenSameMarker() {
        assertSame(MARKER, MARKER.within(Set.of()));
    }

    @Test
    void givenRoles_whenWithin_thenAddedToInherited() {
        assertEquals(
                Set.of(Role.REMOVED, Role.LABEL),
                MARKER.within(Set.of(Role.REMOVED)).within(Set.of(Role.LABEL)).inherited()
        );
    }

    // -------------------------------------------------------------------------
    // hasSymbols
    // -------------------------------------------------------------------------

    @Test
    void givenNoRoles_whenHasSymbols_thenFalse() {
        assertFalse(MARKER.hasSymbols(Set.of()));
    }

    @Test
    void givenRoleWithoutSymbols_whenHasSymbols_thenFalse() {
        assertFalse(MARKER.hasSymbols(Set.of(Role.LABEL)));
    }

    @Test
    void givenRoleWithSymbols_whenHasSymbols_thenTrue() {
        assertTrue(MARKER.hasSymbols(Set.of(Role.REMOVED)));
    }

    // -------------------------------------------------------------------------
    // mark
    // -------------------------------------------------------------------------

    @Test
    void givenRunWithSymbols_whenMark_thenSurroundedBySymbols() {

        final List<SingleRun> marked = new ArrayList<>();

        MARKER.mark(Run.text("Frodo").as(Role.REMOVED), marked::add);

        assertEquals(List.of("[-", "Frodo", "-]"), textsOf(marked));
        assertEquals(Set.of(Role.REMOVED, Role.SYMBOL), marked.getFirst().roles());
        assertEquals(Set.of(Role.REMOVED), marked.get(1).roles());
    }

    @Test
    void givenGroup_whenMark_thenEachRunHasRolesOfGroup() {

        final List<SingleRun> marked = new ArrayList<>();
        final Run group = Run.group(List.of(Run.text("Frodo"), Run.text("Sam").as(Role.LABEL)), Role.REMOVED);

        MARKER.mark(group, marked::add);

        assertEquals(List.of("[-", "Frodo", "Sam", "-]"), textsOf(marked));
        assertEquals(Set.of(Role.REMOVED), marked.get(1).roles());
        assertEquals(Set.of(Role.REMOVED, Role.LABEL), marked.get(2).roles());
    }

    // -------------------------------------------------------------------------
    // open
    // -------------------------------------------------------------------------

    @Test
    void givenSeveralRoles_whenOpen_thenOpeningOfEach() {

        final List<SingleRun> marked = new ArrayList<>();

        MARKER.open(Roles.of(Role.LABEL, Role.REMOVED, Role.ADDED), marked::add);

        assertEquals(List.of("[-", "{+"), textsOf(marked));
    }

    // -------------------------------------------------------------------------
    // close
    // -------------------------------------------------------------------------

    @Test
    void givenSeveralRoles_whenClose_thenClosingOfEachInReverse() {

        final List<SingleRun> marked = new ArrayList<>();

        MARKER.close(Roles.of(Role.LABEL, Role.REMOVED, Role.ADDED), marked::add);

        assertEquals(List.of("+}", "-]"), textsOf(marked));
    }

    // -------------------------------------------------------------------------
    // marked
    // -------------------------------------------------------------------------

    @Test
    void givenNothingToMark_whenMarked_thenSameList() {

        final List<Run> runs = List.of(Run.text("Frodo"), Run.text("Sam").as(Role.LABEL));

        assertSame(runs, MARKER.marked(runs));
    }

    @Test
    void givenRunWithSymbols_whenMarked_thenSymbolsAdded() {
        assertEquals(
                List.of("Frodo", "{+", "Sam", "+}"),
                textsOf(MARKER.marked(List.of(Run.text("Frodo"), Run.text("Sam").as(Role.ADDED))))
        );
    }

    @Test
    void givenInheritedRoles_whenMarked_thenRunsHaveInheritedRoles() {

        final List<SingleRun> marked = MARKER.within(Set.of(Role.LABEL)).marked(List.of(Run.text("Frodo")));

        assertEquals(Set.of(Role.LABEL), marked.getFirst().roles());
    }

    @Test
    void givenGroup_whenMarked_thenRunsOfGroupAdded() {
        assertEquals(
                List.of("Frodo", "Sam"),
                textsOf(MARKER.marked(List.of(Run.group(List.of(Run.text("Frodo"), Run.text("Sam")), Role.LABEL))))
        );
    }
}
