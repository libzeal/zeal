package io.github.libzeal.zeal.logic.evaluation;

/**
 * An exception thrown when an {@link Evaluation} is constructed with an invalid
 * structure.
 *
 * @author Justin Albano
 */
public class InvalidEvaluationException extends IllegalArgumentException {

    /**
     * Creates a new exception.
     *
     * @param message
     *         The message for the exception, describing why the evaluation is
     *         invalid.
     */
    public InvalidEvaluationException(final String message) {
        super(message);
    }
}
