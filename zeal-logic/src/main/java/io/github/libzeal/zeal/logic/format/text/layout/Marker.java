package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

record Marker(Symbols symbols, Set<Role> inherited) {

    static final Marker NONE = new Marker(Symbols.none(), Roles.of());

    static Marker of(final Symbols symbols) {
        return new Marker(symbols, Roles.of());
    }

    Marker within(final Set<Role> roles) {
        return roles.isEmpty() ? this : new Marker(symbols, Roles.join(inherited, roles));
    }

    boolean changes(final Run run) {
        return run instanceof GroupRun || hasSymbols(run.roles());
    }

    boolean hasSymbols(final Set<Role> roles) {

        if (roles.isEmpty()) {
            return false;
        }

        final List<Role> ordered = ((Roles) roles).ordered();

        for (int i = 0; i < ordered.size(); i++) {
            if (!symbols.around(ordered.get(i)).equals(Symbols.Pair.NONE)) {
                return true;
            }
        }

        return false;
    }

    void mark(final Run run, final Consumer<SingleRun> marked) {

        final Set<Role> roles = run.roles();
        final boolean hasSymbols = hasSymbols(roles);

        if (hasSymbols) {
            open(roles, marked);
        }

        switch (run) {
            case final GroupRun group -> {

                final Marker within = within(roles);

                for (final Run child : group.runs()) {
                    within.mark(child, marked);
                }
            }
            case final SingleRun single -> {

                final Set<Role> all = Roles.join(inherited, roles);

                marked.accept(all == roles ? single : single.withRoles(all));
            }
        }

        if (hasSymbols) {
            close(roles, marked);
        }
    }

    void open(final Set<Role> roles, final Consumer<SingleRun> marked) {
        for (final Role role : roles) {

            final String opening = symbols.around(role).opening();

            if (!opening.isEmpty()) {
                marked.accept(new FixedRun(opening, 0, false, true, symbolRoles(roles)));
            }
        }
    }

    void close(final Set<Role> roles, final Consumer<SingleRun> marked) {
        for (final Role role : ((Roles) roles).ordered().reversed()) {

            final String closing = symbols.around(role).closing();

            if (!closing.isEmpty()) {
                marked.accept(new FixedRun(closing, 0, false, false, symbolRoles(roles)));
            }
        }
    }

    private Set<Role> symbolRoles(final Set<Role> roles) {
        return Roles.join(Roles.join(inherited, roles), Roles.of(Role.SYMBOL));
    }

    List<SingleRun> marked(final List<? extends Run> runs) {

        final List<SingleRun> marked = new ArrayList<>(runs.size());

        for (final Run run : runs) {
            mark(run, marked::add);
        }

        return marked;
    }
}
