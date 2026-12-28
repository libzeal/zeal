package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Report;
import org.jspecify.annotations.Nullable;

import java.lang.StackWalker.StackFrame;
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

        private Messages() {
        }
    }

    private final ExceptionSupplier<N> onNullExceptionFunc;
    private final ExceptionSupplier<F> onFailExceptionFunc;

    /**
     * Creates a new evaluator.
     *
     * @param onNullExceptionFunc
     *         A function that consumes a message and returns the appropriate
     *         exception to throw when an evaluation fails and the subject of
     *         the evaluated {@link UnaryExpression} is {@code null}. If the
     *         expression is not a {@link UnaryExpression}, this exception is
     *         unused.
     * @param onFailExceptionFunc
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
            final ExceptionSupplier<N> onNullExceptionFunc,
            final ExceptionSupplier<F> onFailExceptionFunc
    ) {
        this.onNullExceptionFunc = requireNonNull(onNullExceptionFunc);
        this.onFailExceptionFunc = requireNonNull(onFailExceptionFunc);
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
            final ZealConfiguration configuration,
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
            final ZealConfiguration configuration,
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
     * {@link #evaluate(ZealConfiguration, UnaryExpression, String)}.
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
            final ZealConfiguration configuration,
            final Expression expression,
            final @Nullable String message
    ) throws N, F {
        evaluate(configuration, expression, () -> message);
    }

    /**
     * Evaluates the supplied expression and throws the configured exceptions if
     * the evaluation fails. If the supplied expression is a
     * {@link UnaryExpression}, it is evaluated according to
     * {@link #evaluate(ZealConfiguration, UnaryExpression, Supplier)}.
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
            final ZealConfiguration configuration,
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) throws N, F {
        verify(configuration, expression, message);
    }

    private void verify(
            final ZealConfiguration configuration,
            final Expression expression,
            final Supplier<? extends @Nullable String> message
    ) throws N, F {

        requireNonNull(expression, Messages.NULL_EXPRESSION);
        requireNonNull(message, Messages.NULL_MESSAGE_SUPPLIER);

        final Evaluation evaluation = expression.evaluate(configuration.evaluation());

        if (evaluation.isFalse()) {

            final FailedAssertion failure = FailedAssertion.of(
                    evaluation,
                    message.get(),
                    AssertionExpressionEvaluator::stackTrace
            );
            final FormattedFailure formatted = FormattedFailure.of(failure, configuration);

            if (expression instanceof UnaryExpression<?> unary && unary.subject() == null) {

                final N onNullException = onNullExceptionFunc.create(formatted.message());

                throw formatted.attachFormatterExceptionTo(onNullException);
            }
            else {
                final F onFailException = onFailExceptionFunc.create(formatted.message());

                throw formatted.attachFormatterExceptionTo(onFailException);
            }
        }
    }

    private static List<StackTraceElement> stackTrace() {
        // This is called while the report is created, so the methods that
        // create it come before the method that throws the exception. The
        // exception shows calls made by reflection, so they are included.
        return StackWalker.getInstance(StackWalker.Option.SHOW_REFLECT_FRAMES).walk(frames -> frames
                .dropWhile(frame -> !isThrowing(frame))
                .map(StackFrame::toStackTraceElement)
                .toList()
        );
    }

    private static boolean isThrowing(final StackFrame frame) {
        return frame.getMethodName().equals("verify")
                && frame.getClassName().equals(AssertionExpressionEvaluator.class.getName());
    }

    /**
     * The formatted failure. If the formatter fails, the default formatter is
     * used instead, so that a broken formatter cannot hide the failed
     * assertion.
     *
     * @param message
     *         The message of the exception, which is the text of the report.
     * @param formatterException
     *         The exception thrown by the formatter, which is attached to the
     *         exception of the assertion, or {@code null} if it did not fail.
     */
    private record FormattedFailure(
            String message, @Nullable Exception formatterException
    ) {

        private static FormattedFailure of(final FailedAssertion failure, final ZealConfiguration configuration) {
            try {
                final Report report = configuration.formatter()
                        .formatFailure(failure, configuration.report());

                return new FormattedFailure(
                        requireNonNull(report, Messages.NULL_REPORT).text(),
                        null
                );
            }
            catch (final Exception e) {
                // A broken formatter must not hide the failed assertion
                final Report report = ZealConfiguration.defaults()
                        .formatter()
                        .formatFailure(failure, configuration.report());

                return new FormattedFailure(report.text(), e);
            }
        }

        private <T extends Throwable> T attachFormatterExceptionTo(final T thrown) {

            if (formatterException != null) {
                thrown.addSuppressed(formatterException);
            }

            return thrown;
        }
    }

    @FunctionalInterface
    interface ExceptionSupplier<T extends Throwable> {

        /**
         * Creates a new {@link Throwable} from the supplied message.
         *
         * @param message
         *         The message to use for the exception.
         *
         * @return The created exception.
         */
        T create(String message);
    }
}
