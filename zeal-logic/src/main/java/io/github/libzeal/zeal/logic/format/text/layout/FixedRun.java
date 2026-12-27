package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Escaper;

import java.util.Set;

import static java.util.Objects.requireNonNull;

// TODO - Updated documentation: Added the roles
/**
 * Text that is shown exactly as given, never escaped or broken. It counts all
 * of its count if it is not shown, and nothing if it is, unless it is always
 * counted.
 *
 * @param text
 *         The text, which must not hold a character that is escaped.
 * @param count
 *         How much of the value the run stands for.
 * @param isAlwaysCounted
 *         True if the run counts all of its count even if it is shown; false if
 *         it counts only if it is not shown.
 * @param isOpening
 *         True if the run is kept with the text after it; false if it is kept
 *         with the text before it.
 * @param roles
 *         The roles of the text.
 *
 * @author Justin Albano
 */
record FixedRun(
        String text,
        long count,
        boolean isAlwaysCounted,
        boolean isOpening,
        Set<Role> roles
) implements SingleRun {

    FixedRun {

        requireNonNull(text);

        if (count < 0) {
            throw new IllegalArgumentException("Count must not be negative. Was: " + count);
        }

        if (!Escaper.isEscaped(text)) {
            throw new IllegalArgumentException(
                    "Fixed text must not hold a character that is escaped: " + text);
        }
    }

    @Override
    public Run as(final Role... roles) {
        return withRoles(Roles.of(roles));
    }

    @Override
    public FixedRun withRoles(final Set<Role> roles) {
        return new FixedRun(text, count, isAlwaysCounted, isOpening, roles);
    }
}
