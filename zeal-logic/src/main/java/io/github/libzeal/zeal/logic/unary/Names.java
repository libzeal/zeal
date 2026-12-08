package io.github.libzeal.zeal.logic.unary;

import io.github.libzeal.zeal.logic.describe.ValueDescriber;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.stream.Collectors;

import static java.util.Objects.requireNonNull;

/**
 * A utility class that creates the names of conditions. A name mirrors the
 * method that created the condition: the name of the method, followed by its
 * arguments in brackets, each described using
 * {@link ValueDescriber#inline(Object)}:
 * <pre>{@code
 * isNull
 * isEqualTo[5]
 * hasAtIndex[OPEN, 2]
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Names {

    private Names() {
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
    public static String of(final String method) {
        return requireNonNull(method);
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
    public static String of(final String method, final @Nullable Object argument) {
        return join(method, argument);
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
    public static String of(final String method, final @Nullable Object first, final @Nullable Object second) {
        return join(method, first, second);
    }

    private static String join(final String method, final @Nullable Object... arguments) {

        requireNonNull(method);

        return Arrays.stream(arguments)
                .map(ValueDescriber::inline)
                .collect(Collectors.joining(", ", method + "[", "]"));
    }
}
