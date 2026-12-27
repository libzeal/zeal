package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

// TODO Review generated documentation
/**
 * A part of a line that has roles.
 *
 * @param start
 *         Where the part starts in its line.
 * @param end
 *         Where the part ends in its line (exclusive).
 * @param roles
 *         The roles of the part.
 *
 * @author Justin Albano
 */
record Span(int start, int end, Set<Role> roles) {

    // TODO Review generated documentation
    /**
     * Checks if this span directly follows another one with the same roles, in
     * which case both are colored together.
     *
     * @param previousRoles
     *         The roles of the other span.
     * @param previousEnd
     *         Where the other span ends.
     *
     * @return True if this span continues the other one; false otherwise.
     */
    boolean continues(final Set<Role> previousRoles, final int previousEnd) {
        return start == previousEnd && roles.equals(previousRoles);
    }

    // TODO Review generated documentation
    /**
     * Moves spans to the right, which is needed when text is added before them.
     *
     * @param spans
     *         The spans.
     * @param characters
     *         The number of characters to move them by.
     *
     * @return The moved spans.
     */
    static List<Span> moved(final List<Span> spans, final int characters) {

        if (spans.isEmpty() || characters == 0) {
            return spans;
        }

        final List<Span> moved = new ArrayList<>(spans.size());

        for (final Span span : spans) {
            moved.add(new Span(span.start + characters, span.end + characters, span.roles));
        }

        return moved;
    }

    // TODO Review generated documentation
    /**
     * Joins the spans of two pieces of text that are placed side by side.
     *
     * @param left
     *         The spans of the left text.
     * @param right
     *         The spans of the right text.
     * @param characters
     *         Where the right text starts.
     *
     * @return The spans of the joined text.
     */
    static List<Span> join(final List<Span> left, final List<Span> right, final int characters) {

        if (right.isEmpty()) {
            return left;
        }
        else if (left.isEmpty()) {
            return moved(right, characters);
        }

        final List<Span> joined = new ArrayList<>(left.size() + right.size());

        joined.addAll(left);
        joined.addAll(moved(right, characters));

        return joined;
    }
}
