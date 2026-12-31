package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.error.AssertionFailedError;
import io.github.libzeal.zeal.assertion.error.PostconditionFailedException;
import io.github.libzeal.zeal.assertion.error.PreconditionFailedException;
import io.github.libzeal.zeal.assertion.error.ExceptionFactory;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.Condition;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_EXPRESSION;
import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_MESSAGE_SUPPLIER;
import static io.github.libzeal.zeal.assertion.config.AssertionConfiguration.defaults;
import static io.github.libzeal.zeal.assertion.test.Expressions.compoundExpression;
import static io.github.libzeal.zeal.assertion.test.Expressions.compoundUnaryExpression;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static io.github.libzeal.zeal.assertion.test.Expressions.terminalExpression;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class AssertionTestCases {

    private static final Object SUBJECT = "Frodo";

    private final Formatter formatter;

    public AssertionTestCases(final Formatter formatter) {
        this.formatter = formatter;
    }

    private String expectedMessage(final String suppliedMessage, final Evaluation evaluation) {
        return expectedMessage(formatter, suppliedMessage, evaluation);
    }

    private static String expectedMessage(
            final Formatter formatter,
            final String suppliedMessage,
            final Evaluation evaluation
    ) {
        return suppliedMessage
                + "\n\n" + formatter.format(evaluation, FormatConfiguration.defaults()).text()
                + "\n\nStack trace:";
    }

    public void whenCall_thenExceptionThrown(
            final ExceptionTestCaseData testData,
            final Consumer<UnaryExpression<Object>> action,
            final String defaultMessage
    ) {

        final Throwable caught = assertThrows(
                testData.exception(),
                () -> action.accept(testData.expression())
        );

        final String expectedMessage = testData.message()
                .orElseGet(() -> expectedMessage(defaultMessage, testData.evaluation()));

        assertEquals(expectedMessage, caught.getMessage());
    }

    public void whenCallWithMessage_thenExceptionThrown(
            final ExceptionTestCaseData testData,
            final EvaluationWithMessageAction action
    ) {

        final String message = "foo";

        final Throwable caught = assertThrows(
                testData.exception(),
                () -> action.perform(testData.expression(), message)
        );

        final String expectedMessage = testData.message()
                .orElseGet(() -> expectedMessage(message, testData.evaluation()));

        assertEquals(expectedMessage, caught.getMessage());
    }

    public void whenCallWithMissingMessage_thenExceptionThrown(
            final ExceptionTestCaseData testData,
            final EvaluationWithMessageAction action
    ) {

        final Throwable caught = assertThrows(
                testData.exception(),
                () -> action.perform(testData.expression(), null)
        );

        final String expectedMessage = testData.message()
                .orElseGet(() -> expectedMessage("", testData.evaluation()));

        assertEquals(expectedMessage, caught.getMessage());
    }

    public void whenCall_thenSubjectReturned(
            final SubjectReturnedDataSet testData,
            final Function<UnaryExpression<Object>, Object> action
    ) {
        final boolean result = testData.result();
        final Object subject = testData.subject();
        final UnaryExpression<Object> expression = expression(result, subject);

        Object returnedSubject = action.apply(expression);

        assertEquals(subject, returnedSubject);
    }

    public void whenCallWithMessage_thenSubjectReturned(
            final SubjectReturnedDataSet testData,
            final EvaluationWithMessageAction action
    ) throws Throwable {
        final String message = "foo";
        final boolean result = testData.result();
        final Object subject = testData.subject();
        final UnaryExpression<Object> expression = expression(result, subject);

        Object returnedSubject = action.perform(expression, message);

        assertEquals(subject, returnedSubject);
    }

    public void whenCallExpression_thenExceptionThrown(
            final ExpressionExceptionTestCaseData testData,
            final Consumer<Expression> action,
            final String defaultMessage
    ) {

        final Throwable caught = assertThrows(
                testData.exception(),
                () -> action.accept(testData.expression())
        );

        assertEquals(testData.expectedMessage(formatter, defaultMessage), caught.getMessage());
    }

    public void whenCallExpressionWithMessage_thenExceptionThrown(
            final ExpressionExceptionTestCaseData testData,
            final ExpressionWithMessageAction action
    ) {

        final String message = "foo";

        final Throwable caught = assertThrows(
                testData.exception(),
                () -> action.perform(testData.expression(), message)
        );

        assertEquals(testData.expectedMessage(formatter, message), caught.getMessage());
    }

    public void whenCallExpressionWithMissingMessage_thenExceptionThrown(
            final ExpressionExceptionTestCaseData testData,
            final ExpressionWithMessageAction action
    ) {

        final Throwable caught = assertThrows(
                testData.exception(),
                () -> action.perform(testData.expression(), null)
        );

        assertEquals(testData.expectedMessage(formatter, ""), caught.getMessage());
    }

    public void whenCallExpression_thenNoExceptionThrown(
            final PassingExpressionTestCaseData testData,
            final Consumer<Expression> action
    ) {
        assertDoesNotThrow(() -> action.accept(testData.expression()));
    }

    public void whenCallExpressionWithMessage_thenNoExceptionThrown(
            final PassingExpressionTestCaseData testData,
            final ExpressionWithMessageAction action
    ) {
        assertDoesNotThrow(() -> action.perform(testData.expression(), "foo"));
    }

    public static Arguments supplierAction(final String name, final UnarySupplierAction action) {
        return Arguments.of(name + " (unary expression)", action);
    }

    public static Arguments expressionSupplierAction(final String name, final ExpressionSupplierAction action) {

        final UnarySupplierAction returningSubject = (expression, message) -> {
            action.perform(expression, message);
            return expression.subject();
        };

        return Arguments.of(name + " (expression)", returningSubject);
    }

    public static void whenFailsWithMessageSupplier_thenSuppliedMessageUsed(final UnarySupplierAction action) {

        final AtomicInteger calls = new AtomicInteger();
        final Supplier<String> message = () -> "call " + calls.incrementAndGet();
        final Throwable thrown = assertThrows(
                Throwable.class,
                () -> action.perform(expression(false, SUBJECT), message)
        );

        assertTrue(thrown.getMessage().startsWith("call 1\n\n"), thrown.getMessage());
        assertEquals(1, calls.get());
    }

    public static void whenPassesWithMessageSupplier_thenSupplierNotCalled(final UnarySupplierAction action) {

        final Supplier<String> message = () -> fail("The message was created");

        assertEquals(SUBJECT, action.perform(expression(true, SUBJECT), message));
    }

    public static void whenFailsWithSupplierOfNull_thenNoMessageIncluded(final UnarySupplierAction action) {

        final Throwable thrown = assertThrows(
                Throwable.class,
                () -> action.perform(expression(false, SUBJECT), () -> null)
        );

        assertTrue(thrown.getMessage().startsWith("\n\n"), thrown.getMessage());
    }

    public static Arguments throwingAction(final String name, final String message, final UnaryThrowingAction action) {
        return Arguments.of(name + " (unary expression)", message, action);
    }

    public static Arguments expressionThrowingAction(
            final String name,
            final String message,
            final ExpressionThrowingAction action
    ) {

        final UnaryThrowingAction returningSubject = (expression, exception) -> {
            action.perform(expression, exception);
            return expression.subject();
        };

        return Arguments.of(name + " (expression)", message, returningSubject);
    }

    public static void whenFails_thenCustomExceptionThrown(final String message, final UnaryThrowingAction action) {

        final IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> action.perform(expression(false, SUBJECT), IllegalStateException::new)
        );

        assertTrue(thrown.getMessage().startsWith(message + "\n\n"), thrown.getMessage());
    }

    public static void whenPasses_thenSubjectReturned(final UnaryThrowingAction action) {
        assertEquals(SUBJECT, action.perform(expression(true, SUBJECT), IllegalStateException::new));
    }

    public static void whenNullExpressionOrSupplier_thenExceptionThrown(final UnarySupplierAction action) {

        final NullPointerException nullExpression = assertThrows(
                NullPointerException.class,
                () -> action.perform(null, () -> "message")
        );
        final NullPointerException nullSupplier = assertThrows(
                NullPointerException.class,
                () -> action.perform(expression(true, SUBJECT), null)
        );

        assertEquals(NULL_EXPRESSION, nullExpression.getMessage());
        assertEquals(NULL_MESSAGE_SUPPLIER, nullSupplier.getMessage());
    }

    public static Stream<Arguments> expressionFailureCases(
            final Class<? extends Throwable> nullSubjectException,
            final Class<? extends Throwable> failedException
    ) {
        return Stream.of(
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Null expression",
                                null,
                                NullPointerException.class,
                                NULL_EXPRESSION
                        )
                ),
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Failed terminal expression",
                                terminalExpression(false),
                                failedException
                        )
                ),
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Failed compound expression",
                                compoundExpression(false),
                                failedException
                        )
                ),
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Failed compound expression with null-subject child",
                                compoundExpression(Condition.<Object>contradiction().bind(null)),
                                failedException
                        )
                ),
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Failed unary expression and null subject",
                                expression(false, null),
                                nullSubjectException
                        )
                ),
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Failed unary expression and non-null subject",
                                expression(false, new Object()),
                                failedException
                        )
                ),
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Failed compound unary expression and null subject",
                                compoundUnaryExpression(false, null),
                                nullSubjectException
                        )
                ),
                Arguments.of(
                        new ExpressionExceptionTestCaseData(
                                "Failed compound unary expression and non-null subject",
                                compoundUnaryExpression(false, new Object()),
                                failedException
                        )
                )
        );
    }

    public static Stream<Arguments> exceptionThrownCases(
            final Class<? extends Throwable> nullSubjectException,
            final Class<? extends Throwable> failedException
    ) {
        return Stream.of(
                Arguments.of(
                        new ExceptionTestCaseData(
                                "Null expression",
                                null,
                                NullPointerException.class,
                                NULL_EXPRESSION
                        )
                ),
                Arguments.of(
                        new ExceptionTestCaseData(
                                "Failed evaluation and null subject",
                                expression(false, null),
                                nullSubjectException
                        )
                ),
                Arguments.of(
                        new ExceptionTestCaseData(
                                "Failed evaluation and non-null subject",
                                expression(false, new Object()),
                                failedException
                        )
                )
        );
    }

    public static Stream<Arguments> requireCases() {
        return exceptionThrownCases(NullPointerException.class, PreconditionFailedException.class);
    }

    public static Stream<Arguments> requireExpressionCases() {
        return expressionFailureCases(NullPointerException.class, PreconditionFailedException.class);
    }

    public static Stream<Arguments> confirmCases() {
        return exceptionThrownCases(AssertionFailedError.class, AssertionFailedError.class);
    }

    public static Stream<Arguments> confirmExpressionCases() {
        return expressionFailureCases(AssertionFailedError.class, AssertionFailedError.class);
    }

    public static Stream<Arguments> ensureCases() {
        return exceptionThrownCases(PostconditionFailedException.class, PostconditionFailedException.class);
    }

    public static Stream<Arguments> ensureExpressionCases() {
        return expressionFailureCases(PostconditionFailedException.class, PostconditionFailedException.class);
    }

    public static final class PassingExpressionArgumentsProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(final ExtensionContext extensionContext) {
            return Stream.of(
                    Arguments.of(new PassingExpressionTestCaseData("Passing terminal expression", terminalExpression(true))),
                    Arguments.of(new PassingExpressionTestCaseData("Passing compound expression", compoundExpression(true))),
                    Arguments.of(new PassingExpressionTestCaseData("Passing unary expression and null subject", expression(true, null))),
                    Arguments.of(new PassingExpressionTestCaseData("Passing unary expression and non-null subject", expression(true, new Object()))),
                    Arguments.of(new PassingExpressionTestCaseData("Passing compound unary expression and null subject", compoundUnaryExpression(true, null))),
                    Arguments.of(new PassingExpressionTestCaseData("Passing compound unary expression and non-null subject", compoundUnaryExpression(true, new Object())))
            );
        }
    }

    public static final class SubjectReturnedArgumentsProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(final ExtensionContext extensionContext) {
            return Stream.of(
                    Arguments.of(new SubjectReturnedDataSet("Passing with null subject", true, null)),
                    Arguments.of(new SubjectReturnedDataSet("Passing with non-null subject", true, new Object()))
            );
        }
    }

    public static class ExceptionTestCaseData {

        private final String name;
        private final UnaryExpression<Object> expression;
        private final Class<? extends Throwable> exception;
        private final String message;

        public ExceptionTestCaseData(
                final String name, final UnaryExpression<Object> expression, final Class<?
                        extends Throwable> exception, String message
        ) {
            this.name = name;
            this.expression = expression;
            this.exception = exception;
            this.message = message;
        }

        public ExceptionTestCaseData(final String name, final UnaryExpression<Object> expression, final Class<? extends Throwable> exception) {
            this(name, expression, exception, null);
        }

        public String name() {
            return name;
        }

        public UnaryExpression<Object> expression() {
            return expression;
        }

        public Class<? extends Throwable> exception() {
            return exception;
        }

        public Optional<String> message() {
            return Optional.ofNullable(message);
        }

        public Evaluation evaluation() {
            return expression.evaluate(defaults().evaluation());
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static class SubjectReturnedDataSet {

        private final String name;
        private final boolean result;
        private final Object subject;

        public SubjectReturnedDataSet(final String name, final boolean result, final Object subject) {
            this.name = name;
            this.result = result;
            this.subject = subject;
        }

        public boolean result() {
            return result;
        }

        public Object subject() {
            return subject;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public record ExpressionExceptionTestCaseData(
            String name,
            Expression expression,
            Class<? extends Throwable> exception,
            String message
    ) {

        public ExpressionExceptionTestCaseData(
                final String name, final Expression expression, final Class<? extends Throwable> exception
        ) {
            this(name, expression, exception, null);
        }

        public String expectedMessage(final Formatter formatter, final String suppliedMessage) {
            return message != null
                    ? message
                    : AssertionTestCases.expectedMessage(formatter, suppliedMessage, expression.evaluate(defaults().evaluation()));
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public record PassingExpressionTestCaseData(String name, Expression expression) {

        @Override
        public String toString() {
            return name;
        }
    }

    @FunctionalInterface
    public interface ExpressionWithMessageAction {
        void perform(Expression expression, String message) throws Throwable;
    }

    @FunctionalInterface
    public interface EvaluationWithMessageAction {
        Object perform(UnaryExpression<Object> expression, String message) throws Throwable;
    }

    @FunctionalInterface
    public interface UnarySupplierAction {
        Object perform(UnaryExpression<Object> expression, Supplier<String> message);
    }

    @FunctionalInterface
    public interface ExpressionSupplierAction {
        void perform(Expression expression, Supplier<String> message);
    }

    @FunctionalInterface
    public interface UnaryThrowingAction {
        Object perform(UnaryExpression<Object> expression, ExceptionFactory<IllegalStateException> exception);
    }

    @FunctionalInterface
    public interface ExpressionThrowingAction {
        void perform(Expression expression, ExceptionFactory<IllegalStateException> exception);
    }
}
