package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Runs that have roles together, such as a change that includes an ellipsis.
 * Symbols are added once around the whole group.
 *
 * @param runs
 *         The runs.
 * @param roles
 *         The roles, which each run has in addition to its own.
 *
 * @author Justin Albano
 */
record GroupRun(List<Run> runs, Set<Role> roles) implements Run {

    GroupRun {
        runs = List.copyOf(runs);
    }

    @Override
    public String text() {
        return runs.stream().map(Run::text).collect(Collectors.joining());
    }

    @Override
    public long count() {
        return runs.stream().mapToLong(Run::count).sum();
    }

    @Override
    public Run as(final Role... roles) {
        return new GroupRun(runs, Roles.of(roles));
    }
}
