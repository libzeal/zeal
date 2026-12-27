package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
