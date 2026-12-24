package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.jspecify.annotations.Nullable;

import java.util.*;

/**
 * A utility class that describes values that look the same as another value
 * without being equal to it, such as {@code 1} as an {@link Integer} and as a
 * {@link Long}. The type of a value is added wherever it differs from the type
 * of the other value, such as {@code 1 (Integer)}.
 * <p>
 * Since both values look the same, their elements are compared by position. For
 * example, {@code [1, 2]} is described as {@code [1, 2 (Integer)]} if only its
 * second element has a different type.
 *
 * @author Justin Albano
 */
final class TypedDescription {

    private TypedDescription() {
    }

    /**
     * Describes a value in full, adding types wherever they differ from the
     * types of the other value.
     *
     * @param value
     *         The value to describe.
     * @param other
     *         The value that looks the same.
     *
     * @return The description of the value.
     */
    static Description of(final @Nullable Object value, final @Nullable Object other) {

        final Description description = Description.of(value);

        try {
            return withTypes(description, value, other);
        }
        catch (final RuntimeException e) {
            // The elements of a value may not be readable, which must not
            // prevent the evaluation from completing
            return description;
        }
    }

    private static Description withTypes(
            final Description description,
            final @Nullable Object value,
            final @Nullable Object other
    ) {

        if (value == null) {
            return description;
        }

        if (other == null) {
            return withType(description, typeNameOf(value));
        }

        final String name = typeNameOf(value);

        if (!name.equals(typeNameOf(other))) {
            return withType(description, name);
        }

        return switch (description) {
            case Description.Sequence(
                    final List<Description> elements, final int omitted
            ) ->
                    new Description.Sequence(elementsWithTypes(elements, elementsOf(value), elementsOf(other)), omitted);
            case Description.Map(
                    final List<Description.Map.Entry> entries, final int omitted
            ) ->
                    new Description.Map(entriesWithTypes(entries, entriesOf(value), entriesOf(other)), omitted);
            default -> value.getClass() == other.getClass() ?
                    description :
                    withType(description, value.getClass().getName());
        };
    }

    private static Phrase withType(final Description description, final String type) {
        // The type is a value, rather than literal text, since it is obtained
        // from the value it follows and must be masked with it
        return new Phrase(List.of(new Phrase.Value(description), new Phrase.Value(Description.of(" (" + type + ")"))));
    }

    /**
     * Obtains the name of the type of a value. Lists, sets, and maps are named
     * after their interface, since how they are implemented does not affect
     * whether they are equal.
     *
     * @param value
     *         The value.
     *
     * @return The name of the type of the value.
     */
    private static String typeNameOf(final Object value) {
        return switch (value) {
            case List<?> ignored -> "List";
            case Set<?> ignored -> "Set";
            case Map<?, ?> ignored -> "Map";
            default -> simpleNameOf(value.getClass());
        };
    }

    private static String simpleNameOf(final Class<?> type) {
        return type.isAnonymousClass() ? type.getName() : type.getSimpleName();
    }

    private static List<Description> elementsWithTypes(
            final List<Description> descriptions,
            final Iterator<?> elements,
            final Iterator<?> others
    ) {

        final List<Description> typed = new ArrayList<>(descriptions);

        for (int i = 0; i < typed.size() && others.hasNext(); i++) {
            typed.set(i, withTypes(typed.get(i), elements.next(), others.next()));
        }

        return typed;
    }

    private static List<Description.Map.Entry> entriesWithTypes(
            final List<Description.Map.Entry> descriptions,
            final Iterator<? extends Map.Entry<?, ?>> entries,
            final Iterator<? extends Map.Entry<?, ?>> others
    ) {

        final List<Description.Map.Entry> typed = new ArrayList<>(descriptions);

        for (int i = 0; i < typed.size() && others.hasNext(); i++) {

            final Description.Map.Entry description = typed.get(i);
            final Map.Entry<?, ?> entry = entries.next();
            final Map.Entry<?, ?> other = others.next();

            typed.set(
                    i, new Description.Map.Entry(
                            withTypes(description.key(), entry.getKey(), other.getKey()),
                            withTypes(description.value(), entry.getValue(), other.getValue())
                    )
            );
        }

        return typed;
    }

    private static Iterator<?> elementsOf(final Object value) {
        return switch (value) {
            case Collection<?> c -> c.iterator();
            case Object[] a -> Arrays.asList(a).iterator();
            // Arrays of primitives with the same type have elements of the same
            // type
            default -> Collections.emptyIterator();
        };
    }

    private static Iterator<? extends Map.Entry<?, ?>> entriesOf(final Object value) {
        return ((Map<?, ?>) value).entrySet().iterator();
    }
}
