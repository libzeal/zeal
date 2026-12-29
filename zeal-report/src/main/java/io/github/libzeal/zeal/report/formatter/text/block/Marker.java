package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.block.SingleRun.FixedRun;
import io.github.libzeal.zeal.report.formatter.text.theme.Role;
import io.github.libzeal.zeal.report.formatter.text.theme.Symbols;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Adds {@link Symbols} around runs. Marking also replaces each {@link GroupRun}
 * with the runs that it holds, which receive the roles of the group.
 *
 * @param symbols
 *         The symbols to add.
 * @param inherited
 *         The roles of what encloses the runs, such as a group, which every run
 *         receives.
 *
 * @author Justin Albano
 */
record Marker(Symbols symbols, Set<Role> inherited) {

    /**
     * Creates a marker for runs that are not enclosed by anything.
     *
     * @param symbols
     *         The symbols to add.
     *
     * @return The marker.
     */
    static Marker of(final Symbols symbols) {
        return new Marker(symbols, Roles.of());
    }

    /**
     * Creates a marker for runs that are enclosed by something with the
     * supplied roles.
     *
     * @param roles
     *         The roles.
     *
     * @return The marker.
     */
    Marker within(final Set<Role> roles) {
        return roles.isEmpty() ? this : new Marker(symbols, Roles.join(inherited, roles));
    }

    /**
     * Checks if marking the supplied run changes it.
     *
     * @param run
     *         The run.
     *
     * @return True if the run changes; false otherwise.
     */
    private boolean changes(final Run run) {
        return run instanceof GroupRun || hasSymbols(run.roles());
    }

    /**
     * Checks if any of the supplied roles has a symbol.
     *
     * @param roles
     *         The roles.
     *
     * @return True if at least one role has a symbol; false otherwise.
     */
    boolean hasSymbols(final Set<Role> roles) {

        // Most text has no roles
        if (roles.isEmpty()) {
            return false;
        }

        for (final Role role : roles) {
            if (!symbols.around(role).equals(Symbols.Pair.NONE)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Marks the supplied run.
     *
     * @param run
     *         The run.
     * @param marked
     *         Receives the symbols and runs, in order.
     */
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

    /**
     * Adds the symbols that come before text with the supplied roles.
     *
     * @param roles
     *         The roles.
     * @param marked
     *         Receives the symbols, in order.
     */
    void open(final Set<Role> roles, final Consumer<SingleRun> marked) {
        for (final Role role : roles) {

            final String opening = symbols.around(role).opening();

            if (!opening.isEmpty()) {
                marked.accept(new FixedRun(opening, 0, false, true, symbolRoles(roles)));
            }
        }
    }

    /**
     * Adds the symbols that come after text with the supplied roles, in the
     * opposite order of the symbols before it, so that they are nested.
     *
     * @param roles
     *         The roles.
     * @param marked
     *         Receives the symbols, in order.
     */
    void close(final Set<Role> roles, final Consumer<SingleRun> marked) {
        for (final Role role : List.copyOf(roles).reversed()) {

            final String closing = symbols.around(role).closing();

            if (!closing.isEmpty()) {
                marked.accept(new FixedRun(closing, 0, false, false, symbolRoles(roles)));
            }
        }
    }

    private Set<Role> symbolRoles(final Set<Role> roles) {
        return Roles.join(Roles.join(inherited, roles), Roles.of(Role.SYMBOL));
    }

    /**
     * Marks each of the supplied runs.
     *
     * @param runs
     *         The runs.
     *
     * @return The symbols and runs, in order.
     */
    @SuppressWarnings("unchecked")
    List<SingleRun> marked(final List<? extends Run> runs) {

        // Most runs are not changed, so they are only copied if one is
        if (inherited.isEmpty() && !changesAny(runs)) {
            return (List<SingleRun>) runs;
        }

        final List<SingleRun> marked = new ArrayList<>(runs.size());

        for (final Run run : runs) {
            mark(run, marked::add);
        }

        return marked;
    }

    private boolean changesAny(final List<? extends Run> runs) {

        for (int i = 0; i < runs.size(); i++) {
            if (changes(runs.get(i))) {
                return true;
            }
        }

        return false;
    }
}
