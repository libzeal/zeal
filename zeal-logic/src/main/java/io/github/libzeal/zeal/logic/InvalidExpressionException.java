package io.github.libzeal.zeal.logic;

/**
 * An exception thrown when an {@link Expression} is constructed with an invalid
 * structure.
 *
 * @author Justin Albano
 */
public class InvalidExpressionException extends IllegalArgumentException {

    /**
     * Creates a new exception.
     *
     * @param message
     *         The message for the exception, describing why the expression is
     *         invalid.
     */
    public InvalidExpressionException(final String message) {
        super(message);
    }
}
