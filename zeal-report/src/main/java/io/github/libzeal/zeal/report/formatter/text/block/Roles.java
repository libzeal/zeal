package io.github.libzeal.zeal.report.formatter.text.block;

import io.github.libzeal.zeal.report.formatter.text.theme.Role;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * Creates sets of roles. The sets cannot be modified, and hold their roles in
 * the order that the roles are declared, regardless of the order in which they
 * are supplied.
 *
 * @author Justin Albano
 */
final class Roles {

    private static final Set<Role> NONE = Set.of();

    private Roles() {
    }

    static Set<Role> of(final Role... roles) {

        if (roles.length == 0) {
            return NONE;
        }
        else {
            return Collections.unmodifiableSet(EnumSet.of(roles[0], roles));
        }
    }

    /**
     * Copies the supplied roles.
     *
     * @param roles
     *         The roles.
     *
     * @return The copy.
     */
    static Set<Role> copyOf(final Set<Role> roles) {
        return roles.isEmpty() ? NONE : Collections.unmodifiableSet(EnumSet.copyOf(roles));
    }

    /**
     * Combines two sets of roles.
     *
     * @param first
     *         The first set.
     * @param second
     *         The second set.
     *
     * @return A set with the roles of both. If either set is empty, this is the
     * other set, rather than a copy of it.
     */
    static Set<Role> join(final Set<Role> first, final Set<Role> second) {

        if (first.isEmpty()) {
            return second;
        }
        else if (second.isEmpty()) {
            return first;
        }

        final Set<Role> joined = EnumSet.copyOf(first);

        joined.addAll(second);

        return Collections.unmodifiableSet(joined);
    }
}
