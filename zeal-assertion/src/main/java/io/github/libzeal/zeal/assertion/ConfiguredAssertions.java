package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.assertion.error.AssertionFailedError;
import io.github.libzeal.zeal.assertion.error.ExceptionFactory;
import io.github.libzeal.zeal.assertion.error.PostconditionFailedException;
import io.github.libzeal.zeal.assertion.error.PreconditionFailedException;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullUnmarked;
import org.jspecify.annotations.Nullable;

import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * Assertions that use an explicit configuration, rather than the implicit one.
 * <p>
 * Each assertion has the same behavior as the static assertion with the same
 * name in {@link Assertions}. This object is immutable, so it can be stored in
 * a constant and used by several threads.
 *
 * @author Justin Albano
 */
public final class ConfiguredAssertions {

    private static final AssertionExpressionEvaluator<NullPointerException, PreconditionFailedException> REQUIREMENT =
            new AssertionExpressionEvaluator<>(NullPointerException::new, PreconditionFailedException::new);
    private static final AssertionExpressionEvaluator<AssertionFailedError, AssertionFailedError> CONFIRMATION =
            new AssertionExpressionEvaluator<>(AssertionFailedError::new, AssertionFailedError::new);
    private static final AssertionExpressionEvaluator<PostconditionFailedException, PostconditionFailedException> ASSURANCE =
            new AssertionExpressionEvaluator<>(PostconditionFailedException::new, PostconditionFailedException::new);

    private final AssertionConfiguration configuration;

    /**
     * Default messages used when an assertion fails without a supplied
     * message.
     */
    static final class Messages {

        static final String PRECONDITION_FAILED = "Precondition failed";
        static final String ASSERTION_FAILED = "Assertion failed";
        static final String POSTCONDITION_FAILED = "Postcondition failed";

        private Messages() {
        }
    }

    ConfiguredAssertions(final AssertionConfiguration configuration) {
        this.configuration = requireNonNull(configuration);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true.
     * If the expression evaluates to false, the exception message starts with a
     * default message.
     *
     * @param expression
     *         The expression to evaluate.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplied expression evaluates to false and the
     *             subject of the expression is {@code null}</li>
     *         </ol>
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false and the subject of the
     *         expression is not {@code null}.
     */
    @NullUnmarked
    public <T> T require(final @NonNull UnaryExpression<@NonNull T> expression) {
        return require(expression, Messages.PRECONDITION_FAILED);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in any exception thrown if the supplied
     *         evaluation fails. If the supplied message is {@code null}, no
     *         message is included before the formatted evaluation.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplied expression evaluates to false and the
     *             subject of the expression is {@code null}</li>
     *         </ol>
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false and the subject of the
     *         expression is not {@code null}.
     */
    @NullUnmarked
    public <T> T require(final @NonNull UnaryExpression<@NonNull T> expression, final @Nullable String message) {
        return REQUIREMENT.evaluate(configuration, expression, message);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in any exception thrown if
     *         the supplied evaluation fails. It is only called if the
     *         evaluation fails, which avoids creating a message that is not
     *         needed. If the supplied message is {@code null}, no message is
     *         included before the formatted evaluation.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplier of the message was {@code null}</li>
     *             <li>The supplied expression evaluates to false and the
     *             subject of the expression is {@code null}</li>
     *         </ol>
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false and the subject of the
     *         expression is not {@code null}.
     */
    @NullUnmarked
    public <T> T require(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return REQUIREMENT.evaluate(configuration, expression, message);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true.
     * If the expression evaluates to false, the exception message starts with a
     * default message.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #require(UnaryExpression)}.
     *
     * @param expression
     *         The expression to evaluate.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplied expression is a {@link UnaryExpression} that
     *             evaluates to false and the subject of the expression is
     *             {@code null}</li>
     *         </ol>
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false and is either:
     *         <ol>
     *             <li>Not a {@link UnaryExpression}</li>
     *             <li>A {@link UnaryExpression} with a subject that is not
     *             {@code null}</li>
     *         </ol>
     */
    public void require(final Expression expression) {
        REQUIREMENT.evaluate(configuration, expression, Messages.PRECONDITION_FAILED);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #require(UnaryExpression, String)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in any exception thrown if the supplied
     *         evaluation fails. If the supplied message is {@code null}, no
     *         message is included before the formatted evaluation.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplied expression is a {@link UnaryExpression} that
     *             evaluates to false and the subject of the expression is
     *             {@code null}</li>
     *         </ol>
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false and is either:
     *         <ol>
     *             <li>Not a {@link UnaryExpression}</li>
     *             <li>A {@link UnaryExpression} with a subject that is not
     *             {@code null}</li>
     *         </ol>
     */
    public void require(final Expression expression, final @Nullable String message) {
        REQUIREMENT.evaluate(configuration, expression, message);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #require(UnaryExpression, Supplier)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in any exception thrown if
     *         the supplied evaluation fails. It is only called if the
     *         evaluation fails, which avoids creating a message that is not
     *         needed. If the supplied message is {@code null}, no message is
     *         included before the formatted evaluation.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplier of the message was {@code null}</li>
     *             <li>The supplied expression is a {@link UnaryExpression} that
     *             evaluates to false and the subject of the expression is
     *             {@code null}</li>
     *         </ol>
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false and is either:
     *         <ol>
     *             <li>Not a {@link UnaryExpression}</li>
     *             <li>A {@link UnaryExpression} with a subject that is not
     *             {@code null}</li>
     *         </ol>
     */
    public void require(final Expression expression, final Supplier<? extends @Nullable String> message) {
        REQUIREMENT.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T, E extends Throwable> T requireOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return requireOrThrow(expression, Messages.PRECONDITION_FAILED, exception);
    }

    @NullUnmarked
    public <T, E extends Throwable> T requireOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return requireOrThrow(expression, () -> message, exception);
    }

    @NullUnmarked
    public <T, E extends Throwable> T requireOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return REQUIREMENT.evaluateOrThrow(configuration, expression, message, exception);
    }

    public <E extends Throwable> void requireOrThrow(
            final Expression expression,
            final ExceptionFactory<E> exception
    ) throws E {
        requireOrThrow(expression, Messages.PRECONDITION_FAILED, exception);
    }

    public <E extends Throwable> void requireOrThrow(
            final Expression expression,
            final @Nullable String message,
            final ExceptionFactory<E> exception
    ) throws E {
        requireOrThrow(expression, () -> message, exception);
    }

    public <E extends Throwable> void requireOrThrow(
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E {
        REQUIREMENT.evaluateOrThrow(configuration, expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true. If
     * the expression evaluates to false, the exception message starts with a
     * default message.
     *
     * @param expression
     *         The expression to evaluate.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false.
     */
    @NullUnmarked
    public <T> T confirm(final @NonNull UnaryExpression<@NonNull T> expression) {
        return confirm(expression, Messages.ASSERTION_FAILED);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in any exception thrown if the supplied
     *         evaluation fails. If the supplied message is {@code null}, no
     *         message is included before the formatted evaluation.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false.
     */
    @NullUnmarked
    public <T> T confirm(final @NonNull UnaryExpression<@NonNull T> expression, final @Nullable String message) {
        return CONFIRMATION.evaluate(configuration, expression, message);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in any exception thrown if
     *         the supplied evaluation fails. It is only called if the
     *         evaluation fails, which avoids creating a message that is not
     *         needed. If the supplied message is {@code null}, no message is
     *         included before the formatted evaluation.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplier of the message was {@code null}</li>
     *         </ol>
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false.
     */
    @NullUnmarked
    public <T> T confirm(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return CONFIRMATION.evaluate(configuration, expression, message);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true. If
     * the expression evaluates to false, the exception message starts with a
     * default message.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #confirm(UnaryExpression)}.
     *
     * @param expression
     *         The expression to evaluate.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false.
     */
    public void confirm(final Expression expression) {
        CONFIRMATION.evaluate(configuration, expression, Messages.ASSERTION_FAILED);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #confirm(UnaryExpression, String)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in any exception thrown if the supplied
     *         evaluation fails. If the supplied message is {@code null}, no
     *         message is included before the formatted evaluation.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false.
     */
    public void confirm(final Expression expression, final @Nullable String message) {
        CONFIRMATION.evaluate(configuration, expression, message);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #confirm(UnaryExpression, Supplier)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in any exception thrown if
     *         the supplied evaluation fails. It is only called if the
     *         evaluation fails, which avoids creating a message that is not
     *         needed. If the supplied message is {@code null}, no message is
     *         included before the formatted evaluation.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplier of the message was {@code null}</li>
     *         </ol>
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false.
     */
    public void confirm(final Expression expression, final Supplier<? extends @Nullable String> message) {
        CONFIRMATION.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T, E extends Throwable> T confirmOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return confirmOrThrow(expression, Messages.ASSERTION_FAILED, exception);
    }

    @NullUnmarked
    public <T, E extends Throwable> T confirmOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return confirmOrThrow(expression, () -> message, exception);
    }

    @NullUnmarked
    public <T, E extends Throwable> T confirmOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return CONFIRMATION.evaluateOrThrow(configuration, expression, message, exception);
    }

    public <E extends Throwable> void confirmOrThrow(
            final Expression expression,
            final ExceptionFactory<E> exception
    ) throws E {
        confirmOrThrow(expression, Messages.ASSERTION_FAILED, exception);
    }

    public <E extends Throwable> void confirmOrThrow(
            final Expression expression,
            final @Nullable String message,
            final ExceptionFactory<E> exception
    ) throws E {
        confirmOrThrow(expression, () -> message, exception);
    }

    public <E extends Throwable> void confirmOrThrow(
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E {
        CONFIRMATION.evaluateOrThrow(configuration, expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true.
     * If the expression evaluates to false, the exception message starts with a
     * default message.
     *
     * @param expression
     *         The expression to evaluate.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false.
     */
    @NullUnmarked
    public <T> T ensure(final @NonNull UnaryExpression<@NonNull T> expression) {
        return ensure(expression, Messages.POSTCONDITION_FAILED);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in any exception thrown if the supplied
     *         evaluation fails. If the supplied message is {@code null}, no
     *         message is included before the formatted evaluation.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false.
     */
    @NullUnmarked
    public <T> T ensure(final @NonNull UnaryExpression<@NonNull T> expression, final @Nullable String message) {
        return ASSURANCE.evaluate(configuration, expression, message);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in any exception thrown if
     *         the supplied evaluation fails. It is only called if the
     *         evaluation fails, which avoids creating a message that is not
     *         needed. If the supplied message is {@code null}, no message is
     *         included before the formatted evaluation.
     * @param <T>
     *         The type of the subject of the expression.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplier of the message was {@code null}</li>
     *         </ol>
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false.
     */
    @NullUnmarked
    public <T> T ensure(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return ASSURANCE.evaluate(configuration, expression, message);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true.
     * If the expression evaluates to false, the exception message starts with a
     * default message.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #ensure(UnaryExpression)}.
     *
     * @param expression
     *         The expression to evaluate.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false.
     */
    public void ensure(final Expression expression) {
        ASSURANCE.evaluate(configuration, expression, Messages.POSTCONDITION_FAILED);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #ensure(UnaryExpression, String)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in any exception thrown if the supplied
     *         evaluation fails. If the supplied message is {@code null}, no
     *         message is included before the formatted evaluation.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *         </ol>
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false.
     */
    public void ensure(final Expression expression, final @Nullable String message) {
        ASSURANCE.evaluate(configuration, expression, message);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #ensure(UnaryExpression, Supplier)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in any exception thrown if
     *         the supplied evaluation fails. It is only called if the
     *         evaluation fails, which avoids creating a message that is not
     *         needed. If the supplied message is {@code null}, no message is
     *         included before the formatted evaluation.
     *
     * @throws NullPointerException
     *         One of the following conditions occurred:
     *         <ol>
     *             <li>The supplied expression was {@code null}</li>
     *             <li>The supplier of the message was {@code null}</li>
     *         </ol>
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false.
     */
    public void ensure(final Expression expression, final Supplier<? extends @Nullable String> message) {
        ASSURANCE.evaluate(configuration, expression, message);
    }

    @NullUnmarked
    public <T, E extends Throwable> T ensureOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return ensureOrThrow(expression, Messages.POSTCONDITION_FAILED, exception);
    }

    @NullUnmarked
    public <T, E extends Throwable> T ensureOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return ensureOrThrow(expression, () -> message, exception);
    }

    @NullUnmarked
    public <T, E extends Throwable> T ensureOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return ASSURANCE.evaluateOrThrow(configuration, expression, message, exception);
    }

    public <E extends Throwable> void ensureOrThrow(
            final Expression expression,
            final ExceptionFactory<E> exception
    ) throws E {
        ensureOrThrow(expression, Messages.POSTCONDITION_FAILED, exception);
    }

    public <E extends Throwable> void ensureOrThrow(
            final Expression expression,
            final @Nullable String message,
            final ExceptionFactory<E> exception
    ) throws E {
        ensureOrThrow(expression, () -> message, exception);
    }

    public <E extends Throwable> void ensureOrThrow(
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E {
        ASSURANCE.evaluateOrThrow(configuration, expression, message, exception);
    }
}
