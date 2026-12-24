package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * A utility class that creates the names of conditions and values. The name of
 * a condition mirrors the method that created the condition: the name of the
 * method, followed by its arguments in brackets. The name of a value is a label
 * followed by the value:
 * <pre>{@code
 * isNull
 * isEqualTo[5]
 * hasAtIndex[OPEN, 2]
 * List value: [Frodo, Sam]
 * }</pre>
 * The arguments and values are kept as values (see {@link Phrase}), so that how
 * they are shown is decided by the formatter. Since a name is created even if
 * the evaluation passes, only the first few elements of each array, collection,
 * and map are described, and the rest are counted, so that creating a name
 * takes the same small amount of time and memory however large they are.
 *
 * @author Justin Albano
 */
public final class Names {

    private static final Description DEFAULT_NAME = Phrase.of("(unnamed)");

    private Names() {
    }

    /**
     * Obtains the default name.
     *
     * @return The default name.
     */
    public static Description defaultName() {
        return DEFAULT_NAME;
    }

    /**
     * Creates the name of a condition created by a method without arguments.
     *
     * @param method
     *         The name of the method that created the condition.
     *
     * @return The name of the condition (the name of the method).
     *
     * @throws NullPointerException
     *         The supplied method name is {@code null}.
     */
    public static Phrase of(final String method) {
        return Phrase.of(method);
    }

    /**
     * Creates the name of a condition created by a method with one argument,
     * such as {@code isEqualTo[5]}.
     *
     * @param method
     *         The name of the method that created the condition.
     * @param argument
     *         The argument supplied to the method.
     *
     * @return The name of the condition.
     *
     * @throws NullPointerException
     *         The supplied method name is {@code null}.
     */
    public static Phrase of(final String method, final @Nullable Object argument) {
        return call(method, argument);
    }

    /**
     * Creates the name of a condition created by a method with two arguments,
     * such as {@code hasAtIndex[OPEN, 2]}.
     *
     * @param method
     *         The name of the method that created the condition.
     * @param first
     *         The first argument supplied to the method.
     * @param second
     *         The second argument supplied to the method.
     *
     * @return The name of the condition.
     *
     * @throws NullPointerException
     *         The supplied method name is {@code null}.
     */
    public static Phrase of(final String method, final @Nullable Object first, final @Nullable Object second) {
        return call(method, first, second);
    }

    /**
     * Creates the name of a value, which is its label followed by the value,
     * such as {@code String value: Frodo}.
     *
     * @param label
     *         The label of the value, which commonly describes its type.
     * @param value
     *         The value.
     *
     * @return The name of the value.
     *
     * @throws NullPointerException
     *         The supplied label is {@code null}.
     */
    public static Phrase ofValue(final String label, final @Nullable Object value) {

        requireNonNull(label);

        return Phrase.of(label + ": ").append(captured(value));
    }

    /**
     * Creates the name of a call to a method, such as
     * {@code hasAtIndex[OPEN, 2]}.
     *
     * @param method
     *         The name of the method.
     * @param arguments
     *         The arguments supplied to the method.
     *
     * @return The name of the call.
     *
     * @throws NullPointerException
     *         The supplied method name is {@code null}.
     */
    private static Phrase call(final String method, final @Nullable Object... arguments) {

        requireNonNull(method);

        Phrase name = Phrase.of(method + "[");

        for (int i = 0; i < arguments.length; i++) {

            if (i > 0) {
                name = name.literal(", ");
            }

            name = name.append(captured(arguments[i]));
        }

        return name.literal("]");
    }

    /**
     * Describes a value within a name, describing only the first few elements
     * of an array, collection, or map.
     *
     * @param value
     *         The value.
     *
     * @return The description of the value.
     */
    private static Description captured(final @Nullable Object value) {
        return Description.of(value, CaptureLimits.MAX_NAME_ELEMENTS);
    }
}
