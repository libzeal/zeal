package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RolesTest {

    // -------------------------------------------------------------------------
    // of
    // -------------------------------------------------------------------------

    @Test
    void givenNoRoles_whenOf_thenEmpty() {
        assertEquals(Set.of(), Roles.of());
    }

    @Test
    void givenRoles_whenOf_thenInOrderOfDeclaration() {
        assertEquals(
                List.of(Role.HEADING, Role.LABEL, Role.ADDED),
                List.copyOf(Roles.of(Role.ADDED, Role.HEADING, Role.LABEL))
        );
    }

    @Test
    void givenRoles_whenOf_thenUnmodifiable() {

        final Set<Role> roles = Roles.of(Role.LABEL);

        assertThrows(UnsupportedOperationException.class, roles::clear);
    }

    // -------------------------------------------------------------------------
    // copyOf
    // -------------------------------------------------------------------------

    @Test
    void givenNoRoles_whenCopyOf_thenEmpty() {
        assertEquals(Set.of(), Roles.copyOf(Set.of()));
    }

    @Test
    void givenRolesChangedAfterwards_whenCopyOf_thenCopyKept() {

        final Set<Role> roles = new HashSet<>(Set.of(Role.LABEL));
        final Set<Role> copy = Roles.copyOf(roles);

        roles.clear();

        assertEquals(Set.of(Role.LABEL), copy);
    }

    // -------------------------------------------------------------------------
    // join
    // -------------------------------------------------------------------------

    @Test
    void givenFirstEmpty_whenJoin_thenSecond() {

        final Set<Role> second = Roles.of(Role.LABEL);

        assertSame(second, Roles.join(Roles.of(), second));
    }

    @Test
    void givenSecondEmpty_whenJoin_thenFirst() {

        final Set<Role> first = Roles.of(Role.LABEL);

        assertSame(first, Roles.join(first, Roles.of()));
    }

    @Test
    void givenBothHaveRoles_whenJoin_thenAllRoles() {
        assertEquals(
                Set.of(Role.LABEL, Role.ADDED),
                Roles.join(Roles.of(Role.LABEL), Roles.of(Role.ADDED))
        );
    }
}
