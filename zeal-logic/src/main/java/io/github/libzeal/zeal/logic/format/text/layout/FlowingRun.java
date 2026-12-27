package io.github.libzeal.zeal.logic.format.text.layout;

import io.github.libzeal.zeal.logic.util.Escaper;
import io.github.libzeal.zeal.logic.util.TextBreaks;
import io.github.libzeal.zeal.logic.util.Truncation;

import java.util.Set;

import static java.util.Objects.requireNonNull;

// TODO - Updated documentation: Added isShortened and roles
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
 * @param isShortened
 *         True if the text is cut when it is wider than a line; false if it is
 *         wrapped.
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

    // TODO Review generated documentation
    /**
     * Creates a copy of this run that is cut to the supplied width, if its text
     * is wider.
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

        // The text is cut where its escaped form is cut, so that it is shown
        // the same way once it is escaped
        final String escaped = Escaper.escapeStart(text, available);
        final String kept = TextBreaks.cut(escaped, available - Truncation.ELLIPSIS.length()).stripTrailing();

        return text.substring(0, Escaper.unescapedLength(kept, 0, kept.length())) + Truncation.ELLIPSIS;
    }
}
