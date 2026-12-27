package io.github.libzeal.zeal.logic.format.text.layout;

import org.jspecify.annotations.Nullable;

import java.util.AbstractSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

// TODO Review generated documentation
/**
 * An immutable set of roles, in the order that the roles are declared. Most
 * text has one of a few combinations of roles, so each combination is created
 * only once and then reused.
 *
 * @author Justin Albano
 */
final class Roles extends AbstractSet<Role> {

    private static final Role[] ALL = Role.values();
    private static final @Nullable Roles[] CREATED = new Roles[1 << ALL.length];

    private final int bits;
    private final List<Role> ordered;

    private Roles(final int bits) {
        this.bits = bits;
        this.ordered = Stream.of(ALL).filter(role -> (bits & bit(role)) != 0).toList();
    }

    static Roles of(final Role... roles) {

        int bits = 0;

        for (final Role role : roles) {
            bits |= bit(role);
        }

        return of(bits);
    }

    // TODO Review generated documentation
    /**
     * Obtains the supplied roles as this type of set.
     *
     * @param roles
     *         The roles.
     *
     * @return The set.
     */
    static Roles copyOf(final Set<Role> roles) {
        return roles instanceof final Roles same ? same : of(roles.toArray(Role[]::new));
    }

    private static Roles of(final int bits) {

        // Two threads may create the same set, which is harmless
        Roles roles = CREATED[bits];

        if (roles == null) {
            roles = new Roles(bits);
            CREATED[bits] = roles;
        }

        return roles;
    }

    private static int bit(final Role role) {
        return 1 << role.ordinal();
    }

    // TODO Review generated documentation
    /**
     * Combines two sets of roles.
     *
     * @param first
     *         The first set, which must have been created by this class.
     * @param second
     *         The second set, which must have been created by this class.
     *
     * @return A set with the roles of both.
     */
    static Set<Role> join(final Set<Role> first, final Set<Role> second) {
        return of(((Roles) first).bits | ((Roles) second).bits);
    }

    List<Role> ordered() {
        return ordered;
    }

    @Override
    public Iterator<Role> iterator() {
        return ordered.iterator();
    }

    @Override
    public int size() {
        return ordered.size();
    }
}
