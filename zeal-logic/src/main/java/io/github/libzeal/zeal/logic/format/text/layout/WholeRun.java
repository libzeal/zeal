package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

import static java.util.Objects.requireNonNull;

// TODO - Updated documentation: Added the roles
/**
 * Text that is kept whole, and broken only if it is wider than a line. Its text
 * is escaped.
 *
 * @param text
 *         The text.
 * @param keepsSpaces
 *         True if the spaces at a break start the next line; false if they are
 *         dropped.
 * @param count
 *         How much of the value the run stands for.
 * @param roles
 *         The roles of the text.
 *
 * @author Justin Albano
 */
record WholeRun(String text, boolean keepsSpaces, long count, Set<Role> roles) implements SingleRun {

    WholeRun {
        requireNonNull(text);
    }

    @Override
    public Run as(final Role... roles) {
        return withRoles(Roles.of(roles));
    }

    @Override
    public WholeRun withRoles(final Set<Role> roles) {
        return new WholeRun(text, keepsSpaces, count, roles);
    }
}
