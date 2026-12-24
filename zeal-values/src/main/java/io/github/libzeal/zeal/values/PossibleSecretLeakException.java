package io.github.libzeal.zeal.values;

public final class PossibleSecretLeakException extends IllegalStateException {

    PossibleSecretLeakException() {
        super("Checks were added to this value before it was marked as secret, which could leak the "
                + "secret, such as in the message of an exception thrown while adding a check. Mark the "
                + "value first, such as secret(value(password)).isNotBlank()");
    }
}
