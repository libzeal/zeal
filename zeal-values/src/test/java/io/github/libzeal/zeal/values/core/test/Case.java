package io.github.libzeal.zeal.values.core.test;

import org.jspecify.annotations.Nullable;

import static io.github.libzeal.zeal.values.core.test.Described.described;

/**
 * One case of a parameterized test: the subject to check and the outcome that is
 * expected.
 */
public record Case<S>(@Nullable S subject, boolean result, String actual, @Nullable String hint) {

    public static <S> Case<S> passes(final @Nullable S subject, final String actual) {
        return passes(subject, actual, null);
    }

    public static <S> Case<S> passes(final @Nullable S subject, final String actual, final @Nullable String hint) {
        return new Case<>(subject, true, actual, hint);
    }

    public static <S> Case<S> fails(final @Nullable S subject, final String actual) {
        return fails(subject, actual, null);
    }

    public static <S> Case<S> fails(final @Nullable S subject, final String actual, final @Nullable String hint) {
        return new Case<>(subject, false, actual, hint);
    }

    @Override
    public String toString() {
        return "'" + described(subject) + "' " + (result ? "passes" : "fails");
    }
}
