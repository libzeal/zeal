package io.github.libzeal.zeal.values;

import io.github.libzeal.zeal.logic.evaluation.SecretEvaluationException;

import java.util.function.Predicate;

/**
 * A class containing the static method that marks a value as secret, such as a
 * password, so that the value is not included in reports, exceptions, or logs.
 * For example:
 * <pre>{@code
 * String password = "mellon";
 *
 * require(secret(value(password)).isNotBlank().isLongerThan(8));
 * }</pre>
 * This assertion fails with a report that only shows which conditions were
 * evaluated and whether each one passed:
 * <pre>{@code
 * [F] String value: (secret)
 *     [T] isNotBlank
 *     [F] isLongerThan[(secret)]  <-- Root cause
 * }</pre>
 * The following is hidden:
 * <ul>
 *     <li>The value, which is shown as {@code (secret)}, or {@code (null)} if
 *     it is {@code null}</li>
 *     <li>The parameters of each condition, both in its name and its expected
 *     value, since the secret can be a parameter as well (for example,
 *     {@code isEqualTo(password)}).</li>
 *     <li>Hints and the differences between strings, which can include parts of
 *     the secret or its length</li>
 *     <li>How long the conditions took to evaluate, including the duration of
 *     any group that contains the value</li>
 *     <li>The messages of exceptions thrown by the conditions (see
 *     {@link SecretEvaluationException})</li>
 * </ul>
 * <p>
 * The following cannot be hidden:
 * <ul>
 *     <li>Text that is written by the caller, such as the message supplied to
 *     an assertion, the name of a condition, or the name supplied to
 *     {@link ObjectValue#satisfies(String, Predicate)}</li>
 *     <li>A secret that is supplied to a condition of a value that is not
 *     marked, such as {@code value(username).isNotEqualTo(password)}. Mark the
 *     value being checked instead, such as
 *     {@code secret(value(username)).isNotEqualTo(password)}.</li>
 *     <li>What a result implies. For example, if a condition that the password
 *     is equal to the username passes, the password is known.</li>
 * </ul>
 *
 * @author Justin Albano
 */
public final class Secrets {

    private Secrets() {
    }

    /**
     * Marks a value as secret, so that neither the value nor the parameters of
     * its conditions are shown (see {@link Secrets}).
     * <p>
     * A value must be marked before any conditions are added to it, since
     * adding a condition can already reveal the secret, such as in the message
     * of an exception. For example, the following is correct:
     * <pre>{@code
     * secret(value(password)).matches(regex);
     * }</pre>
     * The following is incorrect and throws an exception:
     * <pre>{@code
     * secret(value(password).matches(regex));
     * }</pre>
     * Marking a value that is already secret has no effect.
     *
     * @param value
     *         The value to mark.
     * @param <V>
     *         The type of the value.
     *
     * @return The supplied value, which is now secret.
     *
     * @throws NullPointerException
     *         The supplied value is {@code null}.
     * @throws PossibleSecretLeakException
     *         Conditions were added to the value before it was marked.
     */
    public static <V extends ObjectValue<?, V>> V secret(final V value) {

        value.markSecret();

        return value;
    }
}
