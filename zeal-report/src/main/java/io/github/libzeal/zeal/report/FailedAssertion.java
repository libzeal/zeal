package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.util.LazyConstant;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * An assertion that failed, which contains everything that a {@link Formatter}
 * needs to create its report.
 *
 * @author Justin Albano
 * @see Formatter#formatFailure(FailedAssertion, ReportConfiguration)
 */
public final class FailedAssertion {

    private final Evaluation evaluation;
    private final @Nullable String message;
    private final LazyConstant<List<StackTraceElement>> stackTrace;

    private FailedAssertion(
            final Evaluation evaluation,
            final @Nullable String message,
            final LazyConstant<List<StackTraceElement>> stackTrace
    ) {
        this.evaluation = requireNonNull(evaluation);
        this.message = message;
        this.stackTrace = stackTrace;
    }

    /**
     * Creates a failed assertion. For example:
     * <pre>{@code
     * FailedAssertion.of(evaluation, "Speak friend and enter", List::of);
     * }</pre>
     *
     * @param evaluation
     *         The evaluation that failed.
     * @param message
     *         The message supplied to the assertion, or {@code null} if there
     *         is none.
     * @param stackTrace
     *         Creates the stack trace of the assertion. Since this can be slow,
     *         it is only called if the stack trace is requested, and at most
     *         once.
     *
     * @return The failed assertion.
     *
     * @throws NullPointerException
     *         The supplied evaluation or stack trace supplier is {@code null}.
     */
    public static FailedAssertion of(
            final Evaluation evaluation,
            final @Nullable String message,
            final Supplier<List<StackTraceElement>> stackTrace
    ) {

        requireNonNull(stackTrace);

        return new FailedAssertion(evaluation, message, LazyConstant.of(() -> List.copyOf(stackTrace.get())));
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

    /**
     * Obtains the stack trace of the assertion, starting with the method that
     * throws the exception.
     * <p>
     * Java already prints the stack trace of an exception after its message.
     * This is for reports that are read without it, such as a report written to
     * a file.
     *
     * @return An unmodifiable list of the elements of the stack trace.
     */
    public List<StackTraceElement> stackTrace() {
        return stackTrace.get();
    }
}
