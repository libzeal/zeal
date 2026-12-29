package io.github.libzeal.zeal.report.text.block;

import io.github.libzeal.zeal.report.text.theme.Role;
import io.github.libzeal.zeal.report.util.Escaper;
import io.github.libzeal.zeal.report.util.TextBreaks;
import io.github.libzeal.zeal.report.util.Truncation;

import java.util.Set;

import static java.util.Objects.requireNonNull;

/**
 * A run that is not a group. Only these runs are left once text is marked (see
 * {@link Marker}), so the rest of the layout never handles groups.
 *
 * @author Justin Albano
 */
sealed interface SingleRun extends Run {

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

    /**
     * Text that flows onto as many lines as it needs, breaking at its spaces
     * (or after a semicolon). Its text will be escaped when rendered.
     *
     * @param text
     *         The text.
     * @param keepsSpaces
     *         True if the spaces at a break start the next line; false if they
     *         are dropped.
     * @param count
     *         How much of the value the run stands for.
     * @param isShortened
     *         True if the text is cut when it is wider than a line; false if it
     *         is wrapped.
     * @param roles
     *         The roles of the text.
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

        public FlowingRun {
            requireNonNull(text);
        }

        @Override
        public FlowingRun withRoles(final Set<Role> roles) {
            return new FlowingRun(text, keepsSpaces, count, isShortened, roles);
        }

        /**
         * Creates a copy of this run that is cut to the supplied width, if its
         * text is wider.
         *
         * @param width
         *         The maximum width of the text.
         *
         * @return The copy.
         */
        FlowingRun shortenedTo(final int width) {

            final String fitted = fitted(width);

            return new FlowingRun(fitted, keepsSpaces, fitted.length(), false, roles);
        }

        private String fitted(final int width) {

            final int available = Block.width(width);

            if (Escaper.escapedLength(text, available) <= available) {
                return text;
            }

            // The text is cut where its escaped form is cut, so that it is
            // shown the same way once it is escaped
            final String escaped = Escaper.escapeStart(text, available);
            final String kept = TextBreaks.cut(escaped, available - Truncation.ELLIPSIS.length()).stripTrailing();

            return text.substring(0, Escaper.unescapedLength(kept, 0, kept.length())) + Truncation.ELLIPSIS;
        }
    }

    /**
     * Text that is kept whole, and broken only if it is wider than a line. Its
     * text is escaped.
     *
     * @param text
     *         The text.
     * @param keepsSpaces
     *         True if the spaces at a break start the next line; false if they
     *         are dropped.
     * @param count
     *         How much of the value the run stands for.
     * @param roles
     *         The roles of the text.
     *
     * @author Justin Albano
     */
    record WholeRun(
            String text, boolean keepsSpaces, long count, Set<Role> roles
    ) implements SingleRun {

        public WholeRun {
            requireNonNull(text);
        }

        @Override
        public WholeRun withRoles(final Set<Role> roles) {
            return new WholeRun(text, keepsSpaces, count, roles);
        }
    }

    /**
     * Text that is shown exactly as given, never escaped or broken. It counts
     * all of its count if it is not shown, and nothing if it is, unless it is
     * always counted.
     *
     * @param text
     *         The text, which must not hold a character that is escaped.
     * @param count
     *         How much of the value the run stands for.
     * @param isAlwaysCounted
     *         True if the run counts all of its count even if it is shown;
     *         false if it counts only if it is not shown.
     * @param isOpening
     *         True if the run is kept with the text after it; false if it is
     *         kept with the text before it.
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

        public FixedRun {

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
        public FixedRun withRoles(final Set<Role> roles) {
            return new FixedRun(text, count, isAlwaysCounted, isOpening, roles);
        }
    }
}
