package io.github.libzeal.zeal.values;

/**
 * An exception thrown when a value is marked as secret after conditions were
 * added to it. The secret may already have been revealed by then, such as in
 * the message of an exception thrown while adding a condition.
 * <p>
 * For example, the following throws this exception:
 * <pre>{@code
 * secret(value(password).isNotBlank());
 * }</pre>
 * The value must be marked first instead:
 * <pre>{@code
 * secret(value(password)).isNotBlank();
 * }</pre>
 *
 * @author Justin Albano
 * @see Secrets#secret(ObjectValue)
 */
public final class PossibleSecretLeakException extends IllegalStateException {

    PossibleSecretLeakException() {
        super("Conditions were added to this value before it was marked as"
                + " secret, which could leak the secret, such as in the"
                + " message of an exception thrown while adding a condition."
                + " Mark the value first, such as secret(value(password)).isNotBlank()");
    }
}
