package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * An assertion that failed, which contains everything that a {@link Formatter}
 * needs to create its report.
 *
 * @author Justin Albano
 * @see Formatter#formatFailure(FailedAssertion, FormatConfiguration)
 */
public final class FailedAssertion {

    private final Evaluation evaluation;
    private final @Nullable String message;

    private FailedAssertion(final Evaluation evaluation, final @Nullable String message) {
        this.evaluation = requireNonNull(evaluation);
        this.message = message;
    }

    /**
     * Creates a failed assertion. For example:
     * <pre>{@code
     * FailedAssertion.of(evaluation, "Speak friend and enter");
     * }</pre>
     *
     * @param evaluation
     *         The evaluation that failed.
     * @param message
     *         The message supplied to the assertion, or {@code null} if there
     *         is none.
     *
     * @return The failed assertion.
     *
     * @throws NullPointerException
     *         The supplied evaluation is {@code null}.
     */
    public static FailedAssertion of(final Evaluation evaluation, final @Nullable String message) {
        return new FailedAssertion(evaluation, message);
    }

    /**
     * Obtains the evaluation that failed.
     *
     * @return The evaluation.
     */
    public Evaluation evaluation() {
        return evaluation;
    }

    /**
     * Obtains the message supplied to the assertion.
     *
     * @return The message, or an empty optional if none was supplied.
     */
    public Optional<String> message() {
        return Optional.ofNullable(message);
    }
}
