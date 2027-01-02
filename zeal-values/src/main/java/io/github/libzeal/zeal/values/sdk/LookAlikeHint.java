package io.github.libzeal.zeal.values.sdk;

import io.github.libzeal.zeal.logic.describe.LookAlike;
import io.github.libzeal.zeal.logic.unary.Statement;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * A utility class that creates the hint for a sequence that does not include an
 * element, but does include one that looks the same (see {@link LookAlike}).
 *
 * @author Justin Albano
 */
final class LookAlikeHint {

    private static final int MAXIMUM_ELEMENTS = 1_000;

    private LookAlikeHint() {
    }

    /**
     * Creates a hint that names the types of a missing element and the element
     * that looks the same. This reads the elements of the subject, and should
     * only be called after a condition fails. An {@link Iterable} that is not a
     * {@link Collection} is not read, since it may only support being read
     * once.
     *
     * @param missing
     *         The elements that the subject does not include.
     * @param subject
     *         The sequence.
     * @param ops
     *         The sequence operations to use.
     * @param <T>
     *         The type of the elements in the sequence.
     * @param <S>
     *         The type of the sequence.
     *
     * @return An {@link Optional} populated with the hint, or an empty
     * {@link Optional} if no element looks the same.
     */
    static <T extends @Nullable Object, S> Optional<Statement> of(
            final Collection<? extends @Nullable T> missing,
            final @Nullable S subject,
            final SequenceOperations<T, S> ops
    ) {

        if (subject == null || canOnlyBeReadOnce(subject)) {
            return Optional.empty();
        }

        // The elements are read by the look-alike, which ignores any exceptions,
        // so that a subject that cannot be read does not hide the failure
        final Iterable<T> candidates = () -> firstElementsOf(subject, ops).iterator();

        return among(missing, candidates);
    }

    /**
     * Creates a hint if one of the missing elements looks the same as one of
     * the included elements, such as the numbers {@code 1} and {@code 1L}.
     *
     * @param missing
     *         The desired elements that were not found.
     * @param included
     *         The elements to compare them to.
     *
     * @return An {@link Optional} populated with the hint, or an empty
     * {@link Optional} if none of the elements look the same.
     */
    static Optional<Statement> among(
            final Collection<? extends @Nullable Object> missing,
            final Iterable<? extends @Nullable Object> included
    ) {
        return LookAlike.find(missing, included)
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

        ops.findFirstSatisfying(
                subject, element -> {
                    elements.add(element);
                    return elements.size() >= MAXIMUM_ELEMENTS;
                }
        );

        return elements;
    }
}
