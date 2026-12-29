package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.Report;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A failed assertion, as it is reported to a {@link FailureListener}. It only
 * contains text about the failure and never the evaluation, the exception, or
 * the values that were checked, so a listener that keeps it cannot keep any of
 * them from being removed from memory.
 *
 * @param report
 *         The finished report, which includes the message supplied to the
 *         assertion if the formatter shows it.
 * @param exceptionName
 *         The name of the class of the exception that is about to be thrown.
 * @param stackTrace
 *         The stack trace of that exception.
 *
 * @author Justin Albano
 */
public record ReportedFailure(
        Report report, String exceptionName, List<StackTraceElement> stackTrace
) {

    /**
     * Creates a failure. The supplied list is copied.
     *
     * @param report
     *         The finished report.
     * @param exceptionName
     *         The name of the class of the exception.
     * @param stackTrace
     *         The stack trace of the exception.
     *
     * @throws NullPointerException
     *         Any of the supplied arguments are {@code null}, or the stack
     *         trace contains a {@code null} element.
     */
    public ReportedFailure {
        requireNonNull(report);
        requireNonNull(exceptionName);
        stackTrace = List.copyOf(stackTrace);
    }
}
