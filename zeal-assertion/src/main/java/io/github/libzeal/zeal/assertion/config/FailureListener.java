package io.github.libzeal.zeal.assertion.config;

/**
 * A listener that is called each time an assertion fails, such as to log or
 * count the failure. For example:
 * <pre>{@code
 * AssertionConfiguration.update(c -> c.withFailureListener(
 *         failure -> LOGGER.error(failure.report().text())
 * ));
 * }</pre>
 * The listener is called after the exception is created and before it is
 * thrown, on the thread that made the assertion, so a slow listener delays that
 * thread. It can be called by several threads at once. The exception is always
 * thrown, no matter what the listener does.
 * <p>
 * <strong>Note</strong>: A listener must not use an assertion that can fail
 * with the same configuration, since each failure would call the listener
 * again. If more than one listener does this, the application can hang.
 * Therefore, it is best to avoid using Zeal assertions entirely in a failure
 * listener.
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface FailureListener {

    /**
     * Receives a failed assertion. If this method throws an exception, it is
     * attached to the exception of the assertion as a suppressed exception.
     *
     * @param failure
     *         The failed assertion.
     */
    void onFailure(ReportedFailure failure);
}
