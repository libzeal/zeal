package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupRunTest {

    private static final List<Run> RUNS = List.of(Run.text("Frodo "), Run.text("Baggins"));
    private static final GroupRun GROUP = new GroupRun(RUNS, Roles.of());

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenRunsChangedAfterwards_whenConstruct_thenCopyKept() {

        final List<Run> runs = new ArrayList<>(RUNS);
        final GroupRun group = new GroupRun(runs, Roles.of());

        runs.clear();

        assertEquals(RUNS, group.runs());
    }

    // -------------------------------------------------------------------------
    // text
    // -------------------------------------------------------------------------

    @Test
    void whenText_thenTextOfEachRunJoined() {
        assertEquals("Frodo Baggins", GROUP.text());
    }

    // -------------------------------------------------------------------------
    // count
    // -------------------------------------------------------------------------

    @Test
    void whenCount_thenSumOfEachRun() {
        assertEquals(13, GROUP.count());
    }

    // -------------------------------------------------------------------------
    // as
    // -------------------------------------------------------------------------

    @Test
    void givenRole_whenAs_thenOnlyRolesChanged() {
        assertEquals(new GroupRun(RUNS, Set.of(Role.LABEL)), GROUP.as(Role.LABEL));
    }
}
