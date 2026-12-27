package io.github.libzeal.zeal.logic.format.text.layout;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

record Span(int start, int end, Set<Role> roles) {

    boolean continues(final Set<Role> previousRoles, final int previousEnd) {
        return start == previousEnd && roles.equals(previousRoles);
    }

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
