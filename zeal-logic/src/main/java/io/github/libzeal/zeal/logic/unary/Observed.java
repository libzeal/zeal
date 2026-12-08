package io.github.libzeal.zeal.logic.unary;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * A helper class that wraps a value that was observed during an observation
 * created by a {@link ConditionBuilder#observing(Function)} call. This helper
 * class provides methods that clients can use to query whether the observed
 * value is missing (is {@code null}) and methods to handle when the observed
 * value is missing or present.
 *
 * @param <T>
 *         The type of the wrapped (observed) value.
 *
 * @author Justin Albano
 */
public final class Observed<T extends @Nullable Object> {

    private final @Nullable Present<T> present;

    /**
     * Creates a new empty observed value (an observed value with a missing
     * wrapped value).
     *
     * @param <T>
     *         The type of the observed value.
     *
     * @return An empty observed value.
     */
    public static <T extends @Nullable Object> Observed<T> missing() {
        return new Observed<>(null);
    }

    /**
     * Creates a new observed value populated with the supplied value.
     *
     * @param value
     *         The observed (wrapped) value.
     * @param <T>
     *         The type of the observed value.
     *
     * @return An observed value populated with the supplied value.
     */
    public static <T extends @Nullable Object> Observed<T> found(final T value) {
        return new Observed<>(new Present<>(value));
    }

    private Observed(final @Nullable Present<T> present) {
        this.present = present;
    }

    /**
     * Checks if the value is missing.
     *
     * @return True if the value is missing; false otherwise.
     */
    public boolean isMissing() {
        return present == null;
    }

    /**
     * Checks if the value is present (not missing).
     *
     * @return True if the value is present; false otherwise.
     */
    public boolean isPresent() {
        return !isMissing();
    }

    /**
     * Obtains the observed value.
     *
     * @return An {@link Optional} populated with the observed value if the
     * observed value is present and not {@code null}; empty {@link Optional}
     * otherwise.
     */
    public Optional<@NonNull T> value() {
        return present == null ? Optional.empty() : Optional.ofNullable(present.value());
    }

    /**
     * Checks if the observed value matches the supplied value. If the observed
     * value is missing, this method will always return false (a missing value
     * cannot match any supplied value, including {@code null}).
     *
     * @param other
     *         The value to compare the observed value to.
     *
     * @return True if the observed value matches the supplied value; false
     * otherwise.
     */
    public boolean matches(final @Nullable T other) {
        return present != null && Objects.equals(present.value(), other);
    }

    /**
     * Obtains the observed value if it is present, or the supplied alternative
     * if it is missing. This is useful for the actual value of a rationale,
     * such as the element found at an index, or a description of why no element
     * was found:
     * <pre>{@code
     * .actualValue(context -> context.observed().orElse("Value is empty"))
     * }</pre>
     *
     * @param other
     *         The alternative to return if the observed value is missing.
     *
     * @return The observed value (which may be {@code null}) if it is present;
     * the supplied alternative otherwise.
     */
    public @Nullable Object orElse(final @Nullable Object other) {
        return present != null ? present.value() : other;
    }

    /**
     * Returns a value based on whether the observed value is present.
     *
     * @param ifFound
     *         The value to return if the observed value is present.
     * @param orElse
     *         The value to return if the observed value is missing.
     * @param <A>
     *         The type of the returned value (which may differ from the type of
     *         the observed value).
     *
     * @return The desired value based on whether the observed value is present
     * or missing.
     */
    public <A> A isPresentOrElse(final A ifFound, final A orElse) {
        return isPresent() ? ifFound : orElse;
    }

    /**
     * Returns a value based on whether the observed value is present.
     *
     * @param ifFound
     *         The function to transform the observed value if the observed
     *         value is present.
     * @param orElse
     *         The supplier used to create a default value if the observed value
     *         is missing.
     * @param <A>
     *         The type of the returned value (which may differ from the type of
     *         the observed value).
     *
     * @return The desired value based on whether the observed value is present
     * or missing.
     */
    public <A> A ifPresentOrElseGet(final Function<? super T, ? extends A> ifFound, final Supplier<? extends A> orElse) {
        return present != null ? ifFound.apply(present.value()) : orElse.get();
    }

    // Distinguishes a value that was found (which may be null if T is nullable) from a missing value
    private record Present<T extends @Nullable Object>(T value) {
    }
}
