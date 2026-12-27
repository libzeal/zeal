package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.Set;

import static java.util.Objects.requireNonNull;

/**
 * Text that flows onto as many lines as it needs, breaking at its spaces (or
 * after a semicolon). Its text will be escaped when rendered.
 *
 * @param text
 *         The text.
 * @param keepsSpaces
 *         True if the spaces at a break start the next line; false if they are
 *         dropped.
 * @param count
 *         How much of the value the run stands for.
 *
 * @author Justin Albano
 */
record FlowingRun(
        String text,
        boolean keepsSpaces,
        long count,
        boolean isShortened,
        Set<Role> roles
) implements SingleRun {

    FlowingRun {
        requireNonNull(text);
    }

    @Override
    public Run as(final Role... roles) {
        return withRoles(Roles.of(roles));
    }

    @Override
    public FlowingRun withRoles(final Set<Role> roles) {
        return new FlowingRun(text, keepsSpaces, count, isShortened, roles);
    }

    FlowingRun shortenedTo(final int width) {

        final String fitted = TextLayout.fitUnescaped(text, width);

        return new FlowingRun(fitted, keepsSpaces, fitted.length(), false, roles);
    }
}
