package io.github.libzeal.zeal.logic.describe;

import io.github.libzeal.zeal.logic.describe.Description.Phrase;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Literal;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Part;
import io.github.libzeal.zeal.logic.describe.Description.Phrase.Value;
import org.jspecify.annotations.Nullable;

import java.util.List;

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

        return new Phrase(List.of(new Literal(label + ": "), new Value(Description.summaryOf(value))));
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

        // All of the parts are created before the phrase, since adding them to
        // a phrase one at a time would copy the phrase each time. Each argument
        // has two parts: its value and the text that follows it.
        final Part[] parts = new Part[1 + 2 * arguments.length];

        parts[0] = new Literal(method + "[");

        for (int i = 0; i < arguments.length; i++) {

            final boolean isLast = i == arguments.length - 1;

            parts[2 * i + 1] = new Value(Description.summaryOf(arguments[i]));
            parts[2 * i + 2] = new Literal(isLast ? "]" : ", ");
        }

        return new Phrase(List.of(parts));
    }
}
