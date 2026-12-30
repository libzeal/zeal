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

/**
 * Basic assertions that verify expressions. The static assertions use the
 * implicit configuration ({@link AssertionConfiguration#current()}), which is
 * read each time an assertion is called. See
 * {@link #using(AssertionConfiguration)} to use an explicit configuration.
 *
 * @author Justin Albano
 */
public final class Assertions {

    private Assertions() {
    }

    /**
     * Creates assertions that use the supplied configuration instead of the
     * implicit one. For example:
     * <pre>{@code
     * private static final ConfiguredAssertions ASSERTIONS = Assertions.using(
     *         AssertionConfiguration.defaults().withEvaluation(e -> e.withTimingOn())
     * );
     *
     * void enlist(String name) {
     *     ASSERTIONS.require(value(name).isNotBlank());
     * }
     * }</pre>
     * <p>
     * The configuration is used exactly as supplied. Standard Zeal environment
     * variables, JVM properties, and later updates to the implicit
     * configuration do not affect it.
     * <p>
     * To use the settings of the application with some exceptions, start from
     * {@link AssertionConfiguration#current()} instead. For example, the
     * following assertions are never timed, even if an environment variable
     * turns timing on, but otherwise use the settings that the application has
     * at that moment:
     * <pre>{@code
     * final ConfiguredAssertions untimed = Assertions.using(
     *         AssertionConfiguration.current().withEvaluation(e -> e.withTimingOff())
     * );
     * }</pre>
     *
     * @param configuration
     *         The configuration to use.
     *
     * @return The assertions that use the supplied configuration.
     *
     * @throws NullPointerException
     *         The supplied configuration is {@code null}.
     */
    public static ConfiguredAssertions using(final AssertionConfiguration configuration) {
        return new ConfiguredAssertions(configuration);
    }

    private static ConfiguredAssertions usingCurrent() {
        return using(AssertionConfiguration.current());
    }

    // -------------------------------------------------------------------------
    // Require
    // -------------------------------------------------------------------------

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
     * @see ConfiguredAssertions#require(UnaryExpression)
     */
    @NullUnmarked
    public static <T> T require(final @NonNull UnaryExpression<@NonNull T> expression) {
        return usingCurrent().require(expression);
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
     * @see ConfiguredAssertions#require(UnaryExpression, String)
     */
    @NullUnmarked
    public static <T> T require(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message
    ) {
        return usingCurrent().require(expression, message);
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
     * @see ConfiguredAssertions#require(UnaryExpression, Supplier)
     */
    @NullUnmarked
    public static <T> T require(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return usingCurrent().require(expression, message);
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
     * @see ConfiguredAssertions#require(Expression)
     */
    public static void require(final Expression expression) {
        usingCurrent().require(expression);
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
     * @see ConfiguredAssertions#require(Expression, String)
     */
    public static void require(
            final Expression expression,
            final @Nullable String message
    ) {
        usingCurrent().require(expression, message);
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
     * @see ConfiguredAssertions#require(Expression, Supplier)
     */
    public static void require(
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) {
        usingCurrent().require(expression, message);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true,
     * or throws a custom exception. If the expression evaluates to false, the
     * report starts with a default message.
     * <p>
     * The custom exception is also thrown if the subject of the expression is
     * {@code null}, unlike {@link #require(UnaryExpression)}.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PreconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PreconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#requireOrThrow(UnaryExpression,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T requireOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().requireOrThrow(expression, exception);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * The custom exception is also thrown if the subject of the expression is
     * {@code null}, unlike {@link #require(UnaryExpression)}.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PreconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PreconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in the report if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#requireOrThrow(UnaryExpression, String,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T requireOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().requireOrThrow(expression, message, exception);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * The custom exception is also thrown if the subject of the expression is
     * {@code null}, unlike {@link #require(UnaryExpression)}.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PreconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PreconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report if the
     *         evaluation fails. It is only called if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     * @see ConfiguredAssertions#requireOrThrow(UnaryExpression, Supplier,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T requireOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().requireOrThrow(expression, message, exception);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true,
     * or throws a custom exception. If the expression evaluates to false, the
     * report starts with a default message.
     * <p>
     * The custom exception is also thrown if the subject of the expression is
     * {@code null}, unlike {@link #require(Expression)}.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PreconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PreconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #requireOrThrow(UnaryExpression, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#requireOrThrow(Expression, ExceptionFactory)
     */
    public static <E extends Throwable> void requireOrThrow(
            final Expression expression,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().requireOrThrow(expression, exception);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * The custom exception is also thrown if the subject of the expression is
     * {@code null}, unlike {@link #require(Expression)}.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PreconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PreconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #requireOrThrow(UnaryExpression, String, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in the report if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#requireOrThrow(Expression, String,
     * ExceptionFactory)
     */
    public static <E extends Throwable> void requireOrThrow(
            final Expression expression,
            final @Nullable String message,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().requireOrThrow(expression, message, exception);
    }

    /**
     * Requires that the supplied expression (precondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * The custom exception is also thrown if the subject of the expression is
     * {@code null}, unlike {@link #require(Expression)}.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PreconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PreconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #requireOrThrow(UnaryExpression, Supplier, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report if the
     *         evaluation fails. It is only called if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PreconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     * @see ConfiguredAssertions#requireOrThrow(Expression, Supplier,
     * ExceptionFactory)
     */
    public static <E extends Throwable> void requireOrThrow(
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().requireOrThrow(expression, message, exception);
    }

    // -------------------------------------------------------------------------
    // Confirm
    // -------------------------------------------------------------------------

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
     * @see ConfiguredAssertions#confirm(UnaryExpression)
     */
    @NullUnmarked
    public static <T> T confirm(final @NonNull UnaryExpression<@NonNull T> expression) {
        return usingCurrent().confirm(expression);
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
     * @see ConfiguredAssertions#confirm(UnaryExpression, String)
     */
    @NullUnmarked
    public static <T> T confirm(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message
    ) {
        return usingCurrent().confirm(expression, message);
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
     * @see ConfiguredAssertions#confirm(UnaryExpression, Supplier)
     */
    @NullUnmarked
    public static <T> T confirm(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return usingCurrent().confirm(expression, message);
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
     * @see ConfiguredAssertions#confirm(Expression)
     */
    public static void confirm(final Expression expression) {
        usingCurrent().confirm(expression);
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
     * @see ConfiguredAssertions#confirm(Expression, String)
     */
    public static void confirm(
            final Expression expression,
            final @Nullable String message
    ) {
        usingCurrent().confirm(expression, message);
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
     * @see ConfiguredAssertions#confirm(Expression, Supplier)
     */
    public static void confirm(
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) {
        usingCurrent().confirm(expression, message);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true, or
     * throws a custom exception. If the expression evaluates to false, the
     * report starts with a default message.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, an
     * {@link AssertionFailedError} is thrown instead. If the supplied factory
     * throws an exception, the {@link AssertionFailedError} includes the thrown
     * exception as a suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#confirmOrThrow(UnaryExpression,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T confirmOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().confirmOrThrow(expression, exception);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true, or
     * throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, an
     * {@link AssertionFailedError} is thrown instead. If the supplied factory
     * throws an exception, the {@link AssertionFailedError} includes the thrown
     * exception as a suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in the report if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#confirmOrThrow(UnaryExpression, String,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T confirmOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().confirmOrThrow(expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true, or
     * throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, an
     * {@link AssertionFailedError} is thrown instead. If the supplied factory
     * throws an exception, the {@link AssertionFailedError} includes the thrown
     * exception as a suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report if the
     *         evaluation fails. It is only called if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     * @see ConfiguredAssertions#confirmOrThrow(UnaryExpression, Supplier,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T confirmOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().confirmOrThrow(expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true, or
     * throws a custom exception. If the expression evaluates to false, the
     * report starts with a default message.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, an
     * {@link AssertionFailedError} is thrown instead. If the supplied factory
     * throws an exception, the {@link AssertionFailedError} includes the thrown
     * exception as a suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #confirmOrThrow(UnaryExpression, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#confirmOrThrow(Expression, ExceptionFactory)
     */
    public static <E extends Throwable> void confirmOrThrow(
            final Expression expression,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().confirmOrThrow(expression, exception);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true, or
     * throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, an
     * {@link AssertionFailedError} is thrown instead. If the supplied factory
     * throws an exception, the {@link AssertionFailedError} includes the thrown
     * exception as a suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #confirmOrThrow(UnaryExpression, String, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in the report if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#confirmOrThrow(Expression, String,
     * ExceptionFactory)
     */
    public static <E extends Throwable> void confirmOrThrow(
            final Expression expression,
            final @Nullable String message,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().confirmOrThrow(expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (assertion) evaluates to true, or
     * throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, an
     * {@link AssertionFailedError} is thrown instead. If the supplied factory
     * throws an exception, the {@link AssertionFailedError} includes the thrown
     * exception as a suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #confirmOrThrow(UnaryExpression, Supplier, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report if the
     *         evaluation fails. It is only called if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws AssertionFailedError
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     * @see ConfiguredAssertions#confirmOrThrow(Expression, Supplier,
     * ExceptionFactory)
     */
    public static <E extends Throwable> void confirmOrThrow(
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().confirmOrThrow(expression, message, exception);
    }

    // -------------------------------------------------------------------------
    // Ensure
    // -------------------------------------------------------------------------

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
     * @see ConfiguredAssertions#ensure(UnaryExpression)
     */
    @NullUnmarked
    public static <T> T ensure(final @NonNull UnaryExpression<@NonNull T> expression) {
        return usingCurrent().ensure(expression);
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
     * @see ConfiguredAssertions#ensure(UnaryExpression, String)
     */
    @NullUnmarked
    public static <T> T ensure(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message
    ) {
        return usingCurrent().ensure(expression, message);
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
     * @see ConfiguredAssertions#ensure(UnaryExpression, Supplier)
     */
    @NullUnmarked
    public static <T> T ensure(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message
    ) {
        return usingCurrent().ensure(expression, message);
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
     * @see ConfiguredAssertions#ensure(Expression)
     */
    public static void ensure(final Expression expression) {
        usingCurrent().ensure(expression);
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
     * @see ConfiguredAssertions#ensure(Expression, String)
     */
    public static void ensure(
            final Expression expression,
            final @Nullable String message
    ) {
        usingCurrent().ensure(expression, message);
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
     * @see ConfiguredAssertions#ensure(Expression, Supplier)
     */
    public static void ensure(
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) {
        usingCurrent().ensure(expression, message);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true,
     * or throws a custom exception. If the expression evaluates to false, the
     * report starts with a default message.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PostconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PostconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#ensureOrThrow(UnaryExpression,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T ensureOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().ensureOrThrow(expression, exception);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PostconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PostconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in the report if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#ensureOrThrow(UnaryExpression, String,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T ensureOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @Nullable String message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().ensureOrThrow(expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PostconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PostconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report if the
     *         evaluation fails. It is only called if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <T>
     *         The type of the subject of the expression.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @return The subject of the expression if the expression evaluates to
     * true. This value may be {@code null} if the subject of the
     * {@link UnaryExpression} is {@code null}.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     * @see ConfiguredAssertions#ensureOrThrow(UnaryExpression, Supplier,
     * ExceptionFactory)
     */
    @NullUnmarked
    public static <T, E extends Throwable> T ensureOrThrow(
            final @NonNull UnaryExpression<@NonNull T> expression,
            final @NonNull Supplier<? extends @Nullable String> message,
            final @NonNull ExceptionFactory<E> exception
    ) throws E {
        return usingCurrent().ensureOrThrow(expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true,
     * or throws a custom exception. If the expression evaluates to false, the
     * report starts with a default message.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PostconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PostconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #ensureOrThrow(UnaryExpression, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#ensureOrThrow(Expression, ExceptionFactory)
     */
    public static <E extends Throwable> void ensureOrThrow(
            final Expression expression,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().ensureOrThrow(expression, exception);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PostconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PostconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #ensureOrThrow(UnaryExpression, String, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to include in the report if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression or factory is {@code null}.
     * @see ConfiguredAssertions#ensureOrThrow(Expression, String,
     * ExceptionFactory)
     */
    public static <E extends Throwable> void ensureOrThrow(
            final Expression expression,
            final @Nullable String message,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().ensureOrThrow(expression, message, exception);
    }

    /**
     * Ensures that the supplied expression (postcondition) evaluates to true,
     * or throws a custom exception.
     * <p>
     * If the supplied exception factory throws an exception (rather than
     * returning one) or if it returns {@code null}, a
     * {@link PostconditionFailedException} exception is thrown instead. If the
     * supplied factory throws an exception, the
     * {@link PostconditionFailedException} includes the thrown exception as a
     * suppressed exception.
     * <p>
     * If a {@link UnaryExpression} is passed to this method (even if declared
     * as an {@link Expression}), it is evaluated in the same way as
     * {@link #ensureOrThrow(UnaryExpression, Supplier, ExceptionFactory)}.
     *
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report if the
     *         evaluation fails. It is only called if the evaluation fails. If
     *         the supplied message is {@code null}, the report has no message.
     * @param exception
     *         Creates the exception to throw from the report. It is only called
     *         if the evaluation fails.
     * @param <E>
     *         The type of the exception to throw.
     *
     * @throws E
     *         The supplied expression evaluates to false.
     * @throws PostconditionFailedException
     *         The supplied expression evaluates to false, but the factory
     *         throws an exception or returns {@code null}.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     * @see ConfiguredAssertions#ensureOrThrow(Expression, Supplier,
     * ExceptionFactory)
     */
    public static <E extends Throwable> void ensureOrThrow(
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E {
        usingCurrent().ensureOrThrow(expression, message, exception);
    }
}
