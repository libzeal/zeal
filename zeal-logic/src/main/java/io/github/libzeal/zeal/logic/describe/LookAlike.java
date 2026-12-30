package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * A value that was not found, and another value that looks the same but has a
 * different type. For example, if a list of {@code 1L} is expected to include
 * {@code 1}, a hint would otherwise state that the list {@code [1]} does not
 * include {@code 1}. A hint can use a look-alike to explain the difference:
 * <pre>{@code
 * LookAlike.find(List.of(1), List.of(1L, 2L))
 *         .map(lookAlike -> Phrase.of("Found ")
 *                 .append(lookAlike.found())
 *                 .literal(" instead of ")
 *                 .append(lookAlike.desired()));
 * }</pre>
 * The text of this phrase is:
 * <pre>{@code
 * Found 1 (Long) instead of 1 (Integer)
 * }</pre>
 *
 * @param desired
 *         The value that was not found, followed by its type.
 * @param found
 *         The value that looks the same, followed by its type.
 *
 * @author Justin Albano
 */
public record LookAlike(Phrase desired, Phrase found) {

    /**
     * Creates a look-alike.
     *
     * @param desired
     *         The value that was not found, followed by its type.
     * @param found
     *         The value that looks the same, followed by its type.
     *
     * @throws NullPointerException
     *         Any of the supplied phrases are {@code null}.
     */
    public LookAlike {
        requireNonNull(desired);
        requireNonNull(found);
    }

    /**
     * Finds the first desired value that looks the same as a candidate with a
     * different type. The full names of the types are used if their simple
     * names are the same. {@code null} values are ignored.
     * <p>
     * Every value is converted to text to compare it, so this should only be
     * called after a condition fails. Only the first 25 desired values and the
     * first 1,000 candidates are compared, which keeps this fast for large
     * collections. If the values cannot be read, such as when an iterator
     * throws an exception, nothing is found.
     *
     * @param desired
     *         The values that were not found.
     * @param candidates
     *         The values to compare them to.
     *
     * @return The look-alike, or an empty {@link Optional} if there is none.
     */
    public static Optional<LookAlike> find(
            final Iterable<? extends @Nullable Object> desired,
            final Iterable<? extends @Nullable Object> candidates
    ) {
        try {
            return find(
                    Typed.firstOf(desired, CaptureLimits.MAX_SUMMARY_ELEMENTS),
                    Typed.firstOf(candidates, CaptureLimits.MAX_SEQUENCE_ELEMENTS)
            );
        }
        catch (final RuntimeException | StackOverflowError e) {
            // Values that cannot be read must not hide why a condition failed
            return Optional.empty();
        }
    }

    private static Optional<LookAlike> find(final List<Typed> desired, final List<Typed> candidates) {

        for (final Typed value : desired) {
            for (final Typed candidate : candidates) {
                if (value.looksLike(candidate)) {
                    return Optional.of(new LookAlike(value.comparedTo(candidate), candidate.comparedTo(value)));
                }
            }
        }

        return Optional.empty();
    }

    /**
     * A value that is converted to text once, since it can be compared many
     * times.
     *
     * @param description
     *         The description of the value.
     * @param text
     *         The text of the value.
     * @param type
     *         The type of the value.
     */
    private record Typed(Description description, String text, Class<?> type) {

        private static List<Typed> firstOf(final Iterable<? extends @Nullable Object> values, final int maximum) {

            final List<Typed> typed = new ArrayList<>();
            int count = 0;

            for (final Object value : values) {

                if (count++ >= maximum) {
                    break;
                }

                if (value != null) {

                    final Description description = Description.summaryOf(value);

                    typed.add(new Typed(description, description.toString(), value.getClass()));
                }
            }

            return typed;
        }

        private boolean looksLike(final Typed other) {
            return type != other.type && text.equals(other.text) && !nameComparedTo(other).equals(other.nameComparedTo(this));
        }

        private Phrase comparedTo(final Typed other) {
            return new Phrase(List.of())
                    .append(description)
                    .literal(" (" + nameComparedTo(other) + ")");
        }

        private String nameComparedTo(final Typed other) {

            final String name = TypeNames.of(type);

            return name.equals(TypeNames.of(other.type)) && !isStructure() ? type.getName() : name;
        }

        private boolean isStructure() {
            // Lists, sets, and maps can be equal however they are implemented,
            // so their implementations do not explain a difference
            return description instanceof Description.Sequence || description instanceof Description.Map;
        }
    }
}
