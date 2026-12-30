package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_EXPRESSION;
import static io.github.libzeal.zeal.assertion.AssertionExpressionEvaluator.Messages.NULL_MESSAGE_SUPPLIER;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class MessageSupplierTest {

    private static final Object SUBJECT = "Frodo";
    private static final ConfiguredAssertions CONFIGURED = Assertions.using(AssertionConfiguration.defaults());

    static Stream<Arguments> actions() {
        return Stream.of(
                unary("ConfiguredAssertions.require", CONFIGURED::require),
                unary("ConfiguredAssertions.confirm", CONFIGURED::confirm),
                unary("ConfiguredAssertions.ensure", CONFIGURED::ensure),
                unary("Assertions.require", Assertions::require),
                unary("Assertions.confirm", Assertions::confirm),
                unary("Assertions.ensure", Assertions::ensure),
                any("ConfiguredAssertions.require", CONFIGURED::require),
                any("ConfiguredAssertions.confirm", CONFIGURED::confirm),
                any("ConfiguredAssertions.ensure", CONFIGURED::ensure),
                any("Assertions.require", Assertions::require),
                any("Assertions.confirm", Assertions::confirm),
                any("Assertions.ensure", Assertions::ensure),
                unary("ConfiguredAssertions.requireOrThrow", (e, m) -> CONFIGURED.requireOrThrow(e, m, IllegalStateException::new)),
                unary("ConfiguredAssertions.confirmOrThrow", (e, m) -> CONFIGURED.confirmOrThrow(e, m, IllegalStateException::new)),
                unary("ConfiguredAssertions.ensureOrThrow", (e, m) -> CONFIGURED.ensureOrThrow(e, m, IllegalStateException::new)),
                unary("Assertions.requireOrThrow", (e, m) -> Assertions.requireOrThrow(e, m, IllegalStateException::new)),
                unary("Assertions.confirmOrThrow", (e, m) -> Assertions.confirmOrThrow(e, m, IllegalStateException::new)),
                unary("Assertions.ensureOrThrow", (e, m) -> Assertions.ensureOrThrow(e, m, IllegalStateException::new)),
                any("ConfiguredAssertions.requireOrThrow", (e, m) -> CONFIGURED.requireOrThrow(e, m, IllegalStateException::new)),
                any("ConfiguredAssertions.confirmOrThrow", (e, m) -> CONFIGURED.confirmOrThrow(e, m, IllegalStateException::new)),
                any("ConfiguredAssertions.ensureOrThrow", (e, m) -> CONFIGURED.ensureOrThrow(e, m, IllegalStateException::new)),
                any("Assertions.requireOrThrow", (e, m) -> Assertions.requireOrThrow(e, m, IllegalStateException::new)),
                any("Assertions.confirmOrThrow", (e, m) -> Assertions.confirmOrThrow(e, m, IllegalStateException::new)),
                any("Assertions.ensureOrThrow", (e, m) -> Assertions.ensureOrThrow(e, m, IllegalStateException::new))
        );
    }

    private static Arguments unary(final String name, final UnaryAction action) {
        return arguments(name + " (unary expression)", action);
    }

    private static Arguments any(final String name, final ExpressionAction action) {

        final UnaryAction returningSubject = (expression, message) -> {
            action.perform(expression, message);
            return SUBJECT;
        };

        return arguments(name + " (expression)", returningSubject);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("actions")
    void givenFailingExpression_whenAssert_thenSuppliedMessageUsed(final String name, final UnaryAction action) {

        final AtomicInteger calls = new AtomicInteger();
        final Supplier<String> message = () -> "call " + calls.incrementAndGet();
        final Throwable thrown = assertThrows(
                Throwable.class,
                () -> action.perform(expression(false, SUBJECT), message)
        );

        assertTrue(thrown.getMessage().startsWith("call 1\n\n"), thrown.getMessage());
        assertEquals(1, calls.get());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("actions")
    void givenPassingExpression_whenAssert_thenSupplierNotCalled(final String name, final UnaryAction action) {

        final Supplier<String> message = () -> fail("The message was created");

        assertEquals(SUBJECT, action.perform(expression(true, SUBJECT), message));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("actions")
    void givenSupplierOfNull_whenAssert_thenNoMessageIncluded(final String name, final UnaryAction action) {

        final Throwable thrown = assertThrows(
                Throwable.class,
                () -> action.perform(expression(false, SUBJECT), () -> null)
        );

        assertTrue(thrown.getMessage().startsWith("\n\n"), thrown.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("actions")
    void givenNullExpressionOrSupplier_whenAssert_thenExceptionThrown(final String name, final UnaryAction action) {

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

    @FunctionalInterface
    interface UnaryAction {
        Object perform(UnaryExpression<Object> expression, Supplier<String> message);
    }

    @FunctionalInterface
    interface ExpressionAction {
        void perform(Expression expression, Supplier<String> message);
    }
}
