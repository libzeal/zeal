package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.assertion.config.FailureListenerConfiguration;
import io.github.libzeal.zeal.assertion.config.ReportedFailure;
import io.github.libzeal.zeal.assertion.error.ExceptionFactory;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.ReportConfiguration;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * An evaluator responsible for handling the core logic of asserting an
 * expression, such as when to throw an exception and how to handle error
 * cases.
 *
 * @param <N>
 *         The type of exception thrown when an evaluation fails and the subject
 *         of the evaluated {@link UnaryExpression} is {@code null}.
 * @param <F>
 *         The type of exception thrown when any other evaluation fails.
 *
 * @author Justin Albano
 */
final class AssertionExpressionEvaluator<N extends Throwable, F extends Throwable> {

    /**
     * Common messages used in the exceptions thrown by the evaluator.
     */
    static final class Messages {

        static final String NULL_EXPRESSION = "Cannot evaluate null expression";
        static final String NULL_REPORT = "Formatter returned a null report";
        static final String NULL_MESSAGE_SUPPLIER = "Cannot create message from null supplier";
        static final String NULL_EXCEPTION_FACTORY = "Cannot create exception from null factory";
        static final String NULL_EXCEPTION = "Exception factory returned a null exception";

        private Messages() {
        }
    }

    private final ExceptionFactory<N> onNullException;
    private final ExceptionFactory<F> onFailException;

    /**
     * Creates a new evaluator.
     *
     * @param onNullException
     *         A function that consumes a message and returns the appropriate
     *         exception to throw when an evaluation fails and the subject of
     *         the evaluated {@link UnaryExpression} is {@code null}. If the
     *         expression is not a {@link UnaryExpression}, this exception is
     *         unused.
     * @param onFailException
     *         A function that consumes a message and returns the appropriate
     *         exception to throw when an evaluation fails and the expression is
     *         either:
     *         <ol>
     *             <li>Not a {@link UnaryExpression}</li>
     *             <li>A {@link UnaryExpression} with a subject that is not
     *             {@code null}</li>
     *         </ol>
     *
     * @throws NullPointerException
     *         Any of the supplied arguments are {@code null}.
     */
    AssertionExpressionEvaluator(
            final ExceptionFactory<N> onNullException,
            final ExceptionFactory<F> onFailException
    ) {
        this.onNullException = requireNonNull(onNullException);
        this.onFailException = requireNonNull(onFailException);
    }

    /**
     * Evaluates the supplied expression and throws the configured exceptions if
     * the evaluation fails.
     *
     * @param configuration
     *         The configuration used to evaluate the expression and format the
     *         evaluation.
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to use for the exceptions thrown if the evaluation
     *         fails. The configured formatter includes this message in its
     *         report. If a {@code null} message is supplied, the report has no
     *         message.
     * @param <T>
     *         The type of the subject.
     *
     * @return The subject of the expression if the evaluation succeeds.
     *
     * @throws N
     *         The evaluation fails and the subject of the evaluated
     *         {@link UnaryExpression} is {@code null}.
     * @throws F
     *         The evaluation fails and the expression has a subject that is not
     *         {@code null}.
     * @throws NullPointerException
     *         The supplied expression is {@code null}.
     */
    public <T> @Nullable T evaluate(
            final AssertionConfiguration configuration,
            final UnaryExpression<T> expression,
            final @Nullable String message
    ) throws N, F {
        return evaluate(configuration, expression, () -> message);
    }

    /**
     * Evaluates the supplied expression and throws the configured exceptions if
     * the evaluation fails.
     *
     * @param configuration
     *         The configuration used to evaluate the expression and format the
     *         evaluation.
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to use for the exceptions thrown if
     *         the evaluation fails, which is only called if it fails. The
     *         configured formatter includes this message in its report. If a
     *         {@code null} message is supplied, the report has no message.
     * @param <T>
     *         The type of the subject.
     *
     * @return The subject of the expression if the evaluation succeeds.
     *
     * @throws N
     *         The evaluation fails and the subject of the evaluated
     *         {@link UnaryExpression} is {@code null}.
     * @throws F
     *         The evaluation fails and the expression has a subject that is not
     *         {@code null}.
     * @throws NullPointerException
     *         The supplied expression or supplier is {@code null}.
     */
    public <T> @Nullable T evaluate(
            final AssertionConfiguration configuration,
            final UnaryExpression<T> expression,
            final Supplier<? extends @Nullable String> message
    ) throws N, F {

        verify(configuration, expression, message);

        return expression.subject();
    }

    /**
     * Evaluates the supplied expression and throws the configured exceptions if
     * the evaluation fails. If the supplied expression is a
     * {@link UnaryExpression}, it is evaluated according to
     * {@link #evaluate(AssertionConfiguration, UnaryExpression, String)}.
     *
     * @param configuration
     *         The configuration used to evaluate the expression and format the
     *         evaluation.
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The message to use for the exceptions thrown if the evaluation
     *         fails. The configured formatter includes this message in its
     *         report. If a {@code null} message is supplied, the report has no
     *         message.
     *
     * @throws N
     *         The evaluation fails and the subject of the evaluated
     *         {@link UnaryExpression} is {@code null}.
     * @throws F
     *         The evaluation fails and the expression is either not a
     *         {@link UnaryExpression} or has a subject that is not
     *         {@code null}.
     * @throws NullPointerException
     *         The supplied expression is {@code null}.
     */
    public void evaluate(
            final AssertionConfiguration configuration,
            final Expression expression,
            final @Nullable String message
    ) throws N, F {
        evaluate(configuration, expression, () -> message);
    }

    /**
     * Evaluates the supplied expression and throws the configured exceptions if
     * the evaluation fails. If the supplied expression is a
     * {@link UnaryExpression}, it is evaluated according to
     * {@link #evaluate(AssertionConfiguration, UnaryExpression, Supplier)}.
     *
     * @param configuration
     *         The configuration used to evaluate the expression and format the
     *         evaluation.
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to use for the exceptions thrown if
     *         the evaluation fails. The configured formatter includes this
     *         message in its report. If a {@code null} message is supplied, the
     *         report has no message.
     *
     * @throws N
     *         The evaluation fails and the subject of the evaluated
     *         {@link UnaryExpression} is {@code null}.
     * @throws F
     *         The evaluation fails and the expression is either not a
     *         {@link UnaryExpression} or has a subject that is not
     *         {@code null}.
     * @throws NullPointerException
     *         The supplied expression or supplier is {@code null}.
     */
    public void evaluate(
            final AssertionConfiguration configuration,
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) throws N, F {
        verify(configuration, expression, message);
    }

    private void verify(
            final AssertionConfiguration configuration,
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) throws N, F {

        final Failure failure = findFailure(configuration, expression, message);

        if (failure != null) {
            if (expression instanceof UnaryExpression<?> unary && unary.subject() == null) {
                throw failure.reportedAs(onNullException.create(failure.report()));
            }
            else {
                throw failure.reportedAs(onFailException.create(failure.report()));
            }
        }
    }

    /**
     * Evaluates the supplied expression and throws an exception created by the
     * supplied factory if the evaluation fails, even if the subject is
     * {@code null}. If the factory fails, the exception for failed evaluations
     * of this evaluator is thrown instead, so that a broken factory cannot hide
     * the failed assertion.
     *
     * @param configuration
     *         The configuration used to evaluate the expression and format the
     *         evaluation.
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report, which is
     *         only called if the evaluation fails. If a {@code null} message is
     *         supplied, the report has no message.
     * @param exception
     *         The factory that creates the exception to throw.
     * @param <T>
     *         The type of the subject.
     * @param <E>
     *         The type of the exception.
     *
     * @return The subject of the expression if the evaluation succeeds.
     *
     * @throws E
     *         The evaluation fails.
     * @throws F
     *         The evaluation fails, but the supplied factory throws an
     *         exception or returns {@code null}. This exception originates from
     *         Zeal, rather than from the supplied exception factory.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     */
    <T, E extends Throwable> @Nullable T evaluateOrThrow(
            final AssertionConfiguration configuration,
            final UnaryExpression<T> expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E, F {

        verifyOrThrow(configuration, expression, message, exception);

        return expression.subject();
    }

    /**
     * Evaluates the supplied expression and throws an exception created by the
     * supplied factory if the evaluation fails. If the factory fails, the
     * exception for failed evaluations of this evaluator is thrown instead, so
     * that a broken factory cannot hide the failed assertion.
     *
     * @param configuration
     *         The configuration used to evaluate the expression and format the
     *         evaluation.
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report, which is
     *         only called if the evaluation fails. If a {@code null} message is
     *         supplied, the report has no message.
     * @param exception
     *         The factory that creates the exception to throw.
     * @param <E>
     *         The type of the exception.
     *
     * @throws E
     *         The evaluation fails.
     * @throws F
     *         The evaluation fails, but the supplied factory throws an
     *         exception or returns {@code null}. This exception originates from
     *         *         Zeal, rather than from the supplied exception factory.
     * @throws NullPointerException
     *         The supplied expression, supplier, or factory is {@code null}.
     */
    <E extends Throwable> void evaluateOrThrow(
            final AssertionConfiguration configuration,
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E, F {
        verifyOrThrow(configuration, expression, message, exception);
    }

    private <E extends Throwable> void verifyOrThrow(
            final AssertionConfiguration configuration,
            final Expression expression,
            final Supplier<? extends @Nullable String> message,
            final ExceptionFactory<E> exception
    ) throws E, F {

        requireNonNull(exception, Messages.NULL_EXCEPTION_FACTORY);

        final Failure failure = findFailure(configuration, expression, message);

        if (failure != null) {

            final E thrown;

            try {
                thrown = requireNonNull(exception.create(failure.report()), Messages.NULL_EXCEPTION);
            }
            catch (final Exception e) {
                // A broken factory must not hide the failed assertion
                final F fallback = onFailException.create(failure.report());

                fallback.addSuppressed(e);

                throw failure.reportedAs(fallback);
            }

            throw failure.reportedAs(thrown);
        }
    }

    /**
     * Evaluates the supplied expression and creates the report if the
     * evaluation fails.
     *
     * @param configuration
     *         The configuration used to evaluate the expression and format the
     *         evaluation.
     * @param expression
     *         The expression to evaluate.
     * @param message
     *         The supplier of the message to include in the report.
     *
     * @return The failure, or {@code null} if the evaluation succeeds.
     */
    private static @Nullable Failure findFailure(
            final AssertionConfiguration configuration,
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) {

        requireNonNull(expression, Messages.NULL_EXPRESSION);
        requireNonNull(message, Messages.NULL_MESSAGE_SUPPLIER);

        final Evaluation evaluation = expression.evaluate(configuration.evaluation());

        if (evaluation.isTrue()) {
            return null;
        }

        final FailedAssertion failure = FailedAssertion.of(evaluation, message.get());

        return new Failure(
                configuration,
                failure,
                FormattedFailure.of(failure, configuration.exceptionReport())
        );
    }

    /**
     * A failed assertion whose exception has not been thrown yet.
     *
     * @param configuration
     *         The configuration of the assertion.
     * @param assertion
     *         The failed assertion.
     * @param formatted
     *         The report for the exception.
     */
    private record Failure(
            AssertionConfiguration configuration,
            FailedAssertion assertion,
            FormattedFailure formatted
    ) {

        private String report() {
            return formatted.report().text();
        }

        /**
         * Attaches any failure of the formatter to the supplied exception and
         * calls the failure listeners.
         *
         * @param thrown
         *         The exception that is about to be thrown.
         * @param <E>
         *         The type of the exception.
         *
         * @return The supplied exception.
         */
        private <E extends Throwable> E reportedAs(final E thrown) {

            formatted.attachFormatterExceptionTo(thrown);

            notifyListeners(configuration, assertion, thrown);

            return thrown;
        }
    }

    /**
     * Calls each failure listener, in the order in which they were added, with
     * a report that is created using its own settings. If its formatter or the
     * listener itself fails, the exception is attached to the exception of the
     * assertion and the rest of the listeners are still called.
     *
     * @param configuration
     *         The configuration of the assertion.
     * @param failure
     *         The failed assertion.
     * @param thrown
     *         The exception that is about to be thrown.
     */
    private static void notifyListeners(
            final AssertionConfiguration configuration,
            final FailedAssertion failure,
            final Throwable thrown
    ) {
        for (final FailureListenerConfiguration listener : configuration.failureListeners()) {
            notifyListener(listener, failure, thrown);
        }
    }

    /**
     * Calls the supplied failure listener.
     *
     * @param configuration
     *         The listener and the settings for its report.
     * @param failure
     *         The failed assertion.
     * @param thrown
     *         The exception that is about to be thrown.
     */
    private static void notifyListener(
            final FailureListenerConfiguration configuration,
            final FailedAssertion failure,
            final Throwable thrown
    ) {
        try {
            final FormattedFailure formatted = FormattedFailure.of(failure, configuration.report());

            formatted.attachFormatterExceptionTo(thrown);

            // Only text is supplied, since a listener that keeps an evaluation
            // or exception could keep the values it refers to
            configuration.listener().onFailure(new ReportedFailure(
                    formatted.report(),
                    thrown.getClass().getName(),
                    List.of(thrown.getStackTrace())
            ));
        }
        catch (final Throwable e) {
            // A broken listener must not hide the failed assertion or prevent
            // the other listeners from being called
            thrown.addSuppressed(e);
        }
    }

    /**
     * The formatted failure. If the formatter fails, the default formatter is
     * used instead, so that a broken formatter cannot hide the failed
     * assertion.
     *
     * @param report
     *         The report of the failed assertion.
     * @param formatterException
     *         The exception thrown by the formatter, which is attached to the
     *         exception of the assertion, or {@code null} if it did not fail.
     */
    private record FormattedFailure(
            Report report, @Nullable Exception formatterException
    ) {

        private static FormattedFailure of(final FailedAssertion failure, final ReportConfiguration configuration) {
            try {
                final Report report = configuration.formatter()
                        .formatFailure(failure, configuration.formatConfiguration());

                return new FormattedFailure(requireNonNull(report, Messages.NULL_REPORT), null);
            }
            catch (final Exception e) {
                // A broken formatter must not hide the failed assertion
                final Report report = ReportConfiguration.defaults()
                        .formatter()
                        .formatFailure(failure, configuration.formatConfiguration());

                return new FormattedFailure(report, e);
            }
        }

        private void attachFormatterExceptionTo(final Throwable thrown) {

            if (formatterException != null) {
                thrown.addSuppressed(formatterException);
            }
        }
    }
}
