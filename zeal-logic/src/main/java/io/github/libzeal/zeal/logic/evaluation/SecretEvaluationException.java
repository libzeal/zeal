package io.github.libzeal.zeal.logic.evaluation;

import io.github.libzeal.zeal.logic.describe.Description;

public final class SecretEvaluationException extends RuntimeException {

    private SecretEvaluationException(final String message, final StackTraceElement[] stackTrace) {
        super(message);
        setStackTrace(stackTrace);
    }

    public static SecretEvaluationException of(final Description name, final Throwable thrown) {

        if (thrown instanceof final SecretEvaluationException secret) {
            return secret;
        }

        return new SecretEvaluationException(
                "Evaluating '" + name.masked().text() + "' failed with " + thrown.getClass().getName()
                        + " (its message is hidden because the value is secret)",
                thrown.getStackTrace()
        );
    }
}
