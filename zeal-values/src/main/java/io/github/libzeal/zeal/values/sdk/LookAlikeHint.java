package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.LookAlike;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

final class LookAlikeHint {

    private static final int MAXIMUM_ELEMENTS = 1_000;

    private LookAlikeHint() {
    }

    static <T extends @Nullable Object, S> Optional<Statement> of(
            final Collection<? extends @Nullable T> missing,
            final @Nullable S subject,
            final SequenceOperations<T, S> ops
    ) {

        if (subject == null || canOnlyBeReadOnce(subject)) {
            return Optional.empty();
        }

        return LookAlike.find(missing, firstElementsOf(subject, ops))
                .map(lookAlike -> Statement.of("Subject does not include ")
                        .append(Statement.of(lookAlike.desired()))
                        .literal(", but it includes ")
                        .append(Statement.of(lookAlike.found())));
    }

    private static boolean canOnlyBeReadOnce(final Object subject) {
        // The condition already read the subject, and reading some iterables
        // again fails or changes them
        return subject instanceof Iterable<?> && !(subject instanceof Collection<?>);
    }

    private static <T extends @Nullable Object, S> List<T> firstElementsOf(
            final S subject,
            final SequenceOperations<T, S> ops
    ) {

        final List<T> elements = new ArrayList<>();

        ops.findFirstSatisfying(subject, element -> {
            elements.add(element);
            return elements.size() >= MAXIMUM_ELEMENTS;
        });

        return elements;
    }
}
