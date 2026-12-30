package io.github.libzeal.zeal.assertion.error;

/**
 * Creates the exception that is thrown when an assertion fails. This is usually
 * the constructor of an exception, but a lambda can be used to include more
 * than the report:
 * <pre>{@code
 * requireOrThrow(value(name).isNotBlank(), RingLostException::new);
 *
 * requireOrThrow(
 *         value(name).isNotBlank(),
 *         report -> new RingLostException(report, ringId)
 * );
 * }</pre>
 * <p>
 * If this factory throws an exception or returns {@code null}, the failed
 * assertion is not hidden: Zeal throws its own exception with the same report
 * instead. The exception thrown by the failed factory is attached to it as a
 * suppressed exception.
 *
 * @param <E>
 *         The type of the exception (can be a checked exception).
 *
 * @author Justin Albano
 */
@FunctionalInterface
public interface ExceptionFactory<E extends Throwable> {

    /**
     * Creates an exception. It is only called if an assertion fails.
     *
     * @param report
     *         The finished report of the failed assertion. It is intended to be
     *         the message of the exception.
     *
     * @return The exception to throw, which must not be {@code null}.
     */
    E create(String report);
}
