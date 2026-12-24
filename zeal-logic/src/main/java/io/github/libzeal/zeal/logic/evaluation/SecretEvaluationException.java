package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description;

/**
 * An exception thrown when a condition on a secret, such as a password, throws
 * an exception. The goal of this exception is to wrap an underlying exception
 * because the message of the original exception may include the secret.
 * <p>
 * For example, parsing {@code "mellon"} as a number fails with the message
 * {@code For input string: "mellon"}.
 * <p>
 * This exception therefore replaces the original exception, without maintaining
 * the underlying exception. Only the name of its type and its stack trace are
 * kept, so that the root cause of the failure (the specific line) can still be
 * found.
 * <p>
 * A {@link VirtualMachineError}, such as an {@link OutOfMemoryError}, is not
 * replaced, since it is thrown by the virtual machine, rather than by a
 * condition. Any other error, such as an {@link AssertionError}, is also
 * replaced, even though this exception is not an {@link Error}.
 *
 * @author Justin Albano
 */
public final class SecretEvaluationException extends RuntimeException {

    private SecretEvaluationException(final String message, final StackTraceElement[] stackTrace) {
        super(message);
        setStackTrace(stackTrace);
    }

    /**
     * Creates an exception that replaces the supplied exception.
     * <p>
     * <strong>Note</strong>: The stack trace of the supplied (wrapped)
     * exception is maintained in returned exception (to maintain a stack trace
     * to the original line that caused the supplied exception).
     *
     * @param name
     *         The name of the condition that failed. The values in the name are
     *         masked (see {@link Description#masked()}).
     * @param thrown
     *         The exception to replace.
     *
     * @return An exception without the message, cause, or suppressed exceptions
     * of the supplied exception. If the supplied exception is already a
     * {@link SecretEvaluationException}, it is returned unchanged.
     *
     * @throws NullPointerException
     *         The supplied name or exception is {@code null}.
     */
    public static SecretEvaluationException of(final Description name, final Throwable thrown) {

        if (thrown instanceof final SecretEvaluationException secret) {
            return secret;
        }

        return new SecretEvaluationException(
                "Evaluating '" + name.masked().text() + "' failed with "
                        + thrown.getClass().getName()
                        + " (its message is hidden because the value is secret)",
                thrown.getStackTrace()
        );
    }
}
