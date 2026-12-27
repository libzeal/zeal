package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

// TODO Review generated documentation
/**
 * A run that is not a group. Only these runs are left once text is marked
 * (see {@link Marker}), so the rest of the layout never handles groups.
 *
 * @author Justin Albano
 */
sealed interface SingleRun extends Run permits FlowingRun, WholeRun, FixedRun {

    // TODO Review generated documentation
    /**
     * Creates a copy of this run with the supplied roles, which replace its
     * own.
     *
     * @param roles
     *         The roles.
     *
     * @return The copy.
     */
    SingleRun withRoles(Set<Role> roles);

    @Override
    default Run as(final Role... roles) {
        return withRoles(Roles.of(roles));
    }
}
