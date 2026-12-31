package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.assertion.config.ReportedFailure;
import io.github.libzeal.zeal.assertion.error.AssertionFailedError;
import io.github.libzeal.zeal.assertion.error.ExceptionFactory;
import io.github.libzeal.zeal.assertion.error.PostconditionFailedException;
import io.github.libzeal.zeal.assertion.error.PreconditionFailedException;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_EXCEPTION;
import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_EXCEPTION_FACTORY;
import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_EXPRESSION;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class CustomExceptionIT {

    private static final Object SUBJECT = "Frodo";
    private static final String CUSTOM_MESSAGE = "The Ring needs a bearer";
    private static final ConfiguredAssertions CONFIGURED = Assertions.using(AssertionConfiguration.defaults());

    private static final class RingLostException extends Exception {

        private RingLostException(final String message) {
            super(message);
        }
    }

    private record Expected(String defaultMessage, Class<? extends Throwable> fallback) {
    }

    private static final Expected REQUIRE = new Expected("Precondition failed", PreconditionFailedException.class);
    private static final Expected CONFIRM = new Expected("Assertion failed", AssertionFailedError.class);
    private static final Expected ENSURE = new Expected("Postcondition failed", PostconditionFailedException.class);

    static Stream<Arguments> defaultMessageActions() {
        return Stream.of(
                unary("ConfiguredAssertions.requireOrThrow", REQUIRE, CONFIGURED::requireOrThrow),
                unary("ConfiguredAssertions.confirmOrThrow", CONFIRM, CONFIGURED::confirmOrThrow),
                unary("ConfiguredAssertions.ensureOrThrow", ENSURE, CONFIGURED::ensureOrThrow),
                unary("Assertions.requireOrThrow", REQUIRE, Assertions::requireOrThrow),
                unary("Assertions.confirmOrThrow", CONFIRM, Assertions::confirmOrThrow),
                unary("Assertions.ensureOrThrow", ENSURE, Assertions::ensureOrThrow),
                any("ConfiguredAssertions.requireOrThrow", REQUIRE, CONFIGURED::requireOrThrow),
                any("ConfiguredAssertions.confirmOrThrow", CONFIRM, CONFIGURED::confirmOrThrow),
                any("ConfiguredAssertions.ensureOrThrow", ENSURE, CONFIGURED::ensureOrThrow),
                any("Assertions.requireOrThrow", REQUIRE, Assertions::requireOrThrow),
                any("Assertions.confirmOrThrow", CONFIRM, Assertions::confirmOrThrow),
                any("Assertions.ensureOrThrow", ENSURE, Assertions::ensureOrThrow)
        );
    }

    static Stream<Arguments> messageActions() {
        return Stream.of(
                unary("ConfiguredAssertions.requireOrThrow", REQUIRE, (e, x) -> CONFIGURED.requireOrThrow(e, CUSTOM_MESSAGE, x)),
                unary("ConfiguredAssertions.confirmOrThrow", CONFIRM, (e, x) -> CONFIGURED.confirmOrThrow(e, CUSTOM_MESSAGE, x)),
                unary("ConfiguredAssertions.ensureOrThrow", ENSURE, (e, x) -> CONFIGURED.ensureOrThrow(e, CUSTOM_MESSAGE, x)),
                unary("Assertions.requireOrThrow", REQUIRE, (e, x) -> Assertions.requireOrThrow(e, CUSTOM_MESSAGE, x)),
                unary("Assertions.confirmOrThrow", CONFIRM, (e, x) -> Assertions.confirmOrThrow(e, CUSTOM_MESSAGE, x)),
                unary("Assertions.ensureOrThrow", ENSURE, (e, x) -> Assertions.ensureOrThrow(e, CUSTOM_MESSAGE, x)),
                any("ConfiguredAssertions.requireOrThrow", REQUIRE, (e, x) -> CONFIGURED.requireOrThrow(e, CUSTOM_MESSAGE, x)),
                any("ConfiguredAssertions.confirmOrThrow", CONFIRM, (e, x) -> CONFIGURED.confirmOrThrow(e, CUSTOM_MESSAGE, x)),
                any("ConfiguredAssertions.ensureOrThrow", ENSURE, (e, x) -> CONFIGURED.ensureOrThrow(e, CUSTOM_MESSAGE, x)),
                any("Assertions.requireOrThrow", REQUIRE, (e, x) -> Assertions.requireOrThrow(e, CUSTOM_MESSAGE, x)),
                any("Assertions.confirmOrThrow", CONFIRM, (e, x) -> Assertions.confirmOrThrow(e, CUSTOM_MESSAGE, x)),
                any("Assertions.ensureOrThrow", ENSURE, (e, x) -> Assertions.ensureOrThrow(e, CUSTOM_MESSAGE, x))
        );
    }

    private static Arguments unary(final String name, final Expected expected, final UnaryAction action) {
        return arguments(name + " (unary expression)", expected, action);
    }

    private static Arguments any(final String name, final Expected expected, final ExpressionAction action) {

        final UnaryAction returningSubject = (expression, exception) -> {
            action.perform(expression, exception);
            return SUBJECT;
        };

        return arguments(name + " (expression)", expected, returningSubject);
    }

    // -------------------------------------------------------------------------
    // Every assertion
    // -------------------------------------------------------------------------

    @ParameterizedTest(name = "{0}")
    @MethodSource("defaultMessageActions")
    void givenNoMessage_whenFails_thenDefaultMessageUsed(
            final String name,
            final Expected expected,
            final UnaryAction action
    ) {

        final RingLostException thrown = assertThrows(
                RingLostException.class,
                () -> action.perform(expression(false, SUBJECT), RingLostException::new)
        );

        assertTrue(thrown.getMessage().startsWith(expected.defaultMessage() + "\n\n"), thrown.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("messageActions")
    void givenMessage_whenFails_thenMessageUsed(
            final String name,
            final Expected expected,
            final UnaryAction action
    ) {

        final RingLostException thrown = assertThrows(
                RingLostException.class,
                () -> action.perform(expression(false, SUBJECT), RingLostException::new)
        );

        assertTrue(thrown.getMessage().startsWith(CUSTOM_MESSAGE + "\n\n"), thrown.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource({ "defaultMessageActions", "messageActions" })
    void givenPassingExpression_whenAssert_thenSubjectReturnedAndFactoryNotCalled(
            final String name,
            final Expected expected,
            final UnaryAction action
    ) throws Throwable {

        final ExceptionFactory<RingLostException> neverCalled = report -> {
            throw new AssertionError("The exception was created");
        };

        assertEquals(SUBJECT, action.perform(expression(true, SUBJECT), neverCalled));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("defaultMessageActions")
    void givenNullSubject_whenFails_thenCustomExceptionThrown(
            final String name,
            final Expected expected,
            final UnaryAction action
    ) {
        assertThrows(
                RingLostException.class,
                () -> action.perform(expression(false, null), RingLostException::new)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("defaultMessageActions")
    void givenFactoryThatThrows_whenFails_thenStandardExceptionWithFailureAttached(
            final String name,
            final Expected expected,
            final UnaryAction action
    ) {

        final IllegalStateException failure = new IllegalStateException();
        final Throwable thrown = assertThrows(
                expected.fallback(),
                () -> action.perform(expression(false, SUBJECT), report -> {
                    throw failure;
                })
        );

        assertTrue(thrown.getMessage().startsWith(expected.defaultMessage() + "\n\n"), thrown.getMessage());
        assertSame(failure, thrown.getSuppressed()[0]);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("defaultMessageActions")
    void givenFactoryThatReturnsNull_whenFails_thenStandardExceptionWithFailureAttached(
            final String name,
            final Expected expected,
            final UnaryAction action
    ) {

        final Throwable thrown = assertThrows(
                expected.fallback(),
                () -> action.perform(expression(false, null), report -> null)
        );

        assertEquals(NULL_EXCEPTION, thrown.getSuppressed()[0].getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource({ "defaultMessageActions", "messageActions" })
    void givenNullArguments_whenAssert_thenExceptionThrown(
            final String name,
            final Expected expected,
            final UnaryAction action
    ) {

        final NullPointerException nullExpression = assertThrows(
                NullPointerException.class,
                () -> action.perform(null, RingLostException::new)
        );
        final NullPointerException nullFactory = assertThrows(
                NullPointerException.class,
                () -> action.perform(expression(true, SUBJECT), null)
        );

        assertEquals(NULL_EXPRESSION, nullExpression.getMessage());
        assertEquals(NULL_EXCEPTION_FACTORY, nullFactory.getMessage());
    }

    // -------------------------------------------------------------------------
    // Configuration
    // -------------------------------------------------------------------------

    @Test
    void givenFailureListener_whenFails_thenListenerReceivesNameOfCustomException() {

        final List<ReportedFailure> failures = new ArrayList<>();
        final ConfiguredAssertions assertions = Assertions.using(
                AssertionConfiguration.defaults().withFailureListener(failures::add)
        );

        assertThrows(
                RingLostException.class,
                () -> assertions.requireOrThrow(expression(false, SUBJECT), RingLostException::new)
        );
        assertThrows(
                PreconditionFailedException.class,
                () -> assertions.requireOrThrow(expression(false, SUBJECT), report -> null)
        );

        assertEquals(
                List.of(RingLostException.class.getName(), PreconditionFailedException.class.getName()),
                failures.stream().map(ReportedFailure::exceptionName).toList()
        );
    }

    @Test
    void givenFormatterThatFails_whenFails_thenFailureAttachedToCustomException() {

        final ConfiguredAssertions assertions = Assertions.using(
                AssertionConfiguration.defaults().withExceptionReport(
                        report -> report.withFormatter(new FailingFormatter())
                )
        );

        final RingLostException thrown = assertThrows(
                RingLostException.class,
                () -> assertions.requireOrThrow(expression(false, SUBJECT), RingLostException::new)
        );

        assertTrue(thrown.getMessage().startsWith("Precondition failed\n\n"), thrown.getMessage());
        assertInstanceOf(UnsupportedOperationException.class, thrown.getSuppressed()[0]);
    }

    private static final class FailingFormatter implements Formatter {

        @Override
        public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
            throw new UnsupportedOperationException();
        }
    }

    @FunctionalInterface
    interface UnaryAction {
        Object perform(UnaryExpression<Object> expression, ExceptionFactory<RingLostException> exception) throws Throwable;
    }

    @FunctionalInterface
    interface ExpressionAction {
        void perform(Expression expression, ExceptionFactory<RingLostException> exception) throws Throwable;
    }
}
