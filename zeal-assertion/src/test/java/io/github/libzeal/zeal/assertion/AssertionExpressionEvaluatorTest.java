package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.assertion.config.ReportedFailure;
import io.github.libzeal.zeal.assertion.error.ExceptionFactory;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.ArgumentsProvider;
import org.junit.jupiter.params.provider.ArgumentsSource;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.assertion.AssertionTestCases.*;
import static io.github.libzeal.zeal.assertion.config.AssertionConfiguration.defaults;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SuppressWarnings("java:S2699")
class AssertionExpressionEvaluatorTest {

    private AssertionExpressionEvaluator<Throwable, Throwable> evaluator;
    private AssertionExpressionEvaluator<NullSubjectException, FailedException> distinctExceptionsEvaluator;
    private AssertionTestCases helper;

    @BeforeEach
    void setUp() {

        final Formatter formatter = new TextFormatter();

        evaluator = new AssertionExpressionEvaluator<>(TestRuntimeException::new, TestRuntimeException::new);
        distinctExceptionsEvaluator = new AssertionExpressionEvaluator<>(NullSubjectException::new, FailedException::new);
        helper = new AssertionTestCases(formatter);
    }

    private static final class NullSubjectException extends RuntimeException {

        public NullSubjectException(final String message) {
            super(message);
        }
    }

    private static final class FailedException extends RuntimeException {

        public FailedException(final String message) {
            super(message);
        }
    }

    private static final class TestRuntimeException extends RuntimeException {

        public TestRuntimeException(final String message) {
            super(message);
        }
    }

    // -------------------------------------------------------------------------
    // evaluate
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExceptionThrownArgumentsProvider.class)
    void whenEvaluateWithMessage(final ExceptionTestCaseData testData) {
        helper.whenCallWithMessage_thenExceptionThrown(
                testData,
                (expression, message) -> evaluator.evaluate(defaults(), expression, message)
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExceptionThrownArgumentsProvider.class)
    void whenEvaluateWithMissingMessage(final ExceptionTestCaseData testData) {
        helper.whenCallWithMissingMessage_thenExceptionThrown(
                testData,
                (expression, message) -> evaluator.evaluate(defaults(), expression, message)
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(SubjectReturnedArgumentsProvider.class)
    void whenEvaluateWithMessage_thenSubjectReturned(final SubjectReturnedDataSet testData) throws Throwable {
        helper.whenCallWithMessage_thenSubjectReturned(
                testData,
                (expression, message) -> evaluator.evaluate(defaults(), expression, message)
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExpressionFailureArgumentsProvider.class)
    void whenEvaluateExpressionWithMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenExceptionThrown(
                testData,
                (expression, message) -> distinctExceptionsEvaluator.evaluate(defaults(), expression, message)
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(ExpressionFailureArgumentsProvider.class)
    void whenEvaluateExpressionWithMissingMessage(final ExpressionExceptionTestCaseData testData) {
        helper.whenCallExpressionWithMissingMessage_thenExceptionThrown(
                testData,
                (expression, message) -> distinctExceptionsEvaluator.evaluate(defaults(), expression, message)
        );
    }

    @ParameterizedTest(name = "{0}")
    @ArgumentsSource(PassingExpressionArgumentsProvider.class)
    void whenEvaluateExpressionWithMessage_thenNoExceptionThrown(final PassingExpressionTestCaseData testData) {
        helper.whenCallExpressionWithMessage_thenNoExceptionThrown(
                testData,
                (expression, message) -> distinctExceptionsEvaluator.evaluate(defaults(), expression, message)
        );
    }

    @Test
    void givenUnaryExpressionDeclaredAsExpression_whenEvaluate_thenEvaluatedOnce() {

        final AtomicInteger evaluations = new AtomicInteger();
        final Expression expression = ConditionBuilder.of(subject -> evaluations.incrementAndGet() > 0)
                .build()
                .bind(new Object());

        distinctExceptionsEvaluator.evaluate(defaults(), expression, "foo");

        assertEquals(1, evaluations.get());
    }

    @Test
    void givenListener_whenEvaluateFails_thenListenerReceivesReportAndException() {

        final List<ReportedFailure> failures = new ArrayList<>();
        final AssertionConfiguration configuration = defaults().withFailureListener(failures::add);

        final FailedException thrown = assertThrows(
                FailedException.class,
                () -> distinctExceptionsEvaluator.evaluate(configuration, expression(false, "Frodo"), "The Ring is lost")
        );

        assertEquals(1, failures.size());
        assertEquals(thrown.getMessage(), failures.getFirst().report().text());
        assertEquals(FailedException.class.getName(), failures.getFirst().exceptionName());
        assertEquals(List.of(thrown.getStackTrace()), failures.getFirst().stackTrace());
    }

    @Test
    void givenListenerThatThrows_whenEvaluateFails_thenListenerExceptionSuppressedAndOthersCalled() {

        final IllegalStateException broken = new IllegalStateException();
        final List<ReportedFailure> failures = new ArrayList<>();
        final AssertionConfiguration configuration = defaults()
                .withFailureListener(failure -> {
                    throw broken;
                })
                .withFailureListener(failures::add);

        final FailedException thrown = assertThrows(
                FailedException.class,
                () -> distinctExceptionsEvaluator.evaluate(configuration, expression(false, "Frodo"), "The Ring is lost")
        );

        assertArrayEquals(new Throwable[] { broken }, thrown.getSuppressed());
        assertEquals(1, failures.size());
    }

    @Test
    void givenFormatterThatThrows_whenEvaluateFails_thenDefaultReportUsedAndFormatterExceptionSuppressed() {

        final IllegalStateException broken = new IllegalStateException();
        final AssertionConfiguration configuration = defaults()
                .withExceptionReport(report -> report.withFormatter(new BrokenFormatter(broken)));

        final FailedException expected = assertThrows(
                FailedException.class,
                () -> distinctExceptionsEvaluator.evaluate(defaults(), expression(false, "Frodo"), "The Ring is lost")
        );
        final FailedException thrown = assertThrows(
                FailedException.class,
                () -> distinctExceptionsEvaluator.evaluate(configuration, expression(false, "Frodo"), "The Ring is lost")
        );

        assertEquals(expected.getMessage(), thrown.getMessage());
        assertArrayEquals(new Throwable[] { broken }, thrown.getSuppressed());
    }

    // -------------------------------------------------------------------------
    // evaluateOrThrow
    // -------------------------------------------------------------------------

    @Test
    void givenPassingExpression_whenEvaluateOrThrow_thenSubjectReturned() {
        assertEquals(
                "Frodo",
                distinctExceptionsEvaluator.evaluateOrThrow(
                        defaults(), expression(true, "Frodo"), () -> "The Ring is lost", IllegalStateException::new
                )
        );
    }

    @Test
    void givenFailingExpression_whenEvaluateOrThrow_thenExceptionOfFactoryThrown() {

        final IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> distinctExceptionsEvaluator.evaluateOrThrow(
                        defaults(), expression(false, "Frodo"), () -> "The Ring is lost", IllegalStateException::new
                )
        );

        assertTrue(thrown.getMessage().startsWith("The Ring is lost\n\n"), thrown.getMessage());
    }

    @Test
    void givenFactoryThatThrows_whenEvaluateOrThrow_thenStandardExceptionWithFactoryExceptionSuppressed() {

        final IllegalStateException broken = new IllegalStateException();
        final ExceptionFactory<IllegalStateException> factory = report -> {
            throw broken;
        };

        final FailedException thrown = assertThrows(
                FailedException.class,
                () -> distinctExceptionsEvaluator.evaluateOrThrow(
                        defaults(), expression(false, "Frodo"), () -> "The Ring is lost", factory
                )
        );

        assertTrue(thrown.getMessage().startsWith("The Ring is lost\n\n"), thrown.getMessage());
        assertArrayEquals(new Throwable[] { broken }, thrown.getSuppressed());
    }

    @Test
    void givenFactoryThatReturnsNull_whenEvaluateOrThrow_thenStandardExceptionThrown() {

        final FailedException thrown = assertThrows(
                FailedException.class,
                () -> distinctExceptionsEvaluator.evaluateOrThrow(
                        defaults(), expression(false, null), () -> "The Ring is lost", report -> null
                )
        );

        assertInstanceOf(NullPointerException.class, thrown.getSuppressed()[0]);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    static final class ExpressionFailureArgumentsProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(final ExtensionContext extensionContext) {
            return expressionFailureCases(NullSubjectException.class, FailedException.class);
        }
    }

    static final class ExceptionThrownArgumentsProvider implements ArgumentsProvider {

        @Override
        public Stream<? extends Arguments> provideArguments(final ExtensionContext extensionContext) {
            return exceptionThrownCases(TestRuntimeException.class, TestRuntimeException.class);
        }
    }

    private record BrokenFormatter(RuntimeException exception) implements Formatter {

        @Override
        public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
            throw exception;
        }

        @Override
        public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
            throw exception;
        }
    }
}
