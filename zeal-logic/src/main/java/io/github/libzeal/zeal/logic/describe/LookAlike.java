package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

public record LookAlike(Phrase desired, Phrase found) {

    public LookAlike {
        requireNonNull(desired);
        requireNonNull(found);
    }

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
