package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.error.PreconditionFailedException;
import io.github.libzeal.zeal.config.ZealConfiguration;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.ConditionBuilder;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.ReportConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.stream.Stream;

import static io.github.libzeal.zeal.assertion.Assertions.confirm;
import static io.github.libzeal.zeal.assertion.Assertions.ensure;
import static io.github.libzeal.zeal.assertion.Assertions.require;
import static io.github.libzeal.zeal.assertion.Assertions.using;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigurationTest {

    private static final UnaryExpression<Object> FAILING = expression(false, "Sauron");
    private static final ZealConfiguration CUSTOM = withFormatter((failure, configuration) -> new Report("Mellon"));

    private static ZealConfiguration withFormatter(final FailureFormatter formatter) {
        return ZealConfiguration.defaults().withFormatter(formatter);
    }

    @FunctionalInterface
    private interface FailureFormatter extends Formatter {

        @Override
        default Report format(final Evaluation evaluation, final ReportConfiguration configuration) {
            throw new UnsupportedOperationException("Only failures are formatted");
        }
    }

    @AfterEach
    void tearDown() {
        ZealConfiguration.update(configuration -> ZealConfiguration.defaults());
    }

    static Stream<Arguments> assertions() {
        return Stream.of(
                Arguments.of("require", action(ConfiguredAssertions::require), (Runnable) () -> require(FAILING)),
                Arguments.of("confirm", action(ConfiguredAssertions::confirm), (Runnable) () -> confirm(FAILING)),
                Arguments.of("ensure", action(ConfiguredAssertions::ensure), (Runnable) () -> ensure(FAILING))
        );
    }

    private static BiConsumer<ConfiguredAssertions, Expression> action(
            final BiConsumer<ConfiguredAssertions, Expression> action
    ) {
        return action;
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("assertions")
    void givenConfigurationUpdated_whenStaticAssertion_thenCurrentConfigurationUsed(
            final String name,
            final BiConsumer<ConfiguredAssertions, Expression> configured,
            final Runnable assertion
    ) {

        ZealConfiguration.update(configuration -> CUSTOM);

        assertTrue(assertThrows(Throwable.class, assertion::run).getMessage().equals("Mellon"));

        ZealConfiguration.update(configuration -> ZealConfiguration.defaults());

        assertFalse(assertThrows(Throwable.class, assertion::run).getMessage().contains("Mellon"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("assertions")
    void givenConfiguration_whenUsing_thenOnlyThatConfigurationUsed(
            final String name,
            final BiConsumer<ConfiguredAssertions, Expression> configured,
            final Runnable assertion
    ) {

        final ConfiguredAssertions assertions = using(CUSTOM);

        ZealConfiguration.update(current -> withFormatter((failure, configuration) -> new Report("Balrog")));

        final Throwable thrown = assertThrows(Throwable.class, () -> configured.accept(assertions, FAILING));

        assertEquals("Mellon", thrown.getMessage());
    }

    @Test
    void givenTiming_whenUsing_thenOnlyTimedWhenOn() {

        final ZealConfiguration timed = ZealConfiguration.defaults().withEvaluation(e -> e.withTimingOn());

        assertTrue(messageOf(timed).contains("(0ns)"));
        assertFalse(messageOf(ZealConfiguration.defaults()).contains("(0ns)"));
    }

    private static String messageOf(final ZealConfiguration configuration) {

        final ConfiguredAssertions assertions = using(configuration);

        return assertThrows(Throwable.class, () -> assertions.require(FAILING)).getMessage();
    }

    @Test
    void givenConfigurationUpdatedDuringEvaluation_whenRequire_thenFirstConfigurationUsed() {

        final Expression expression = ConditionBuilder.of(subject -> {

            ZealConfiguration.update(configuration -> CUSTOM);

            return false;
        }).build().bind("Frodo");

        assertFalse(assertThrows(Throwable.class, () -> require(expression)).getMessage().contains("Mellon"));
    }

    @Test
    void givenNullConfiguration_whenUsing_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> using(null));
    }

    @Test
    void givenFormatterThatThrows_whenRequire_thenDefaultReportWithFailureAttached() {

        final IllegalStateException failure = new IllegalStateException("The quill broke");
        final ConfiguredAssertions assertions = using(withFormatter((failed, configuration) -> {
            throw failure;
        }));

        final Throwable thrown = assertThrows(PreconditionFailedException.class, () -> assertions.require(FAILING));

        assertEquals(messageOf(ZealConfiguration.defaults()), thrown.getMessage());
        assertEquals(1, thrown.getSuppressed().length);
        assertSame(failure, thrown.getSuppressed()[0]);
    }

    @Test
    void givenFormatterThatReturnsNull_whenRequireNullSubject_thenDefaultReportWithFailureAttached() {

        final ConfiguredAssertions assertions = using(withFormatter((failure, configuration) -> null));
        final UnaryExpression<Object> expression = expression(false, null);

        final Throwable thrown = assertThrows(NullPointerException.class, () -> assertions.require(expression));

        assertTrue(thrown.getMessage().startsWith(ConfiguredAssertions.Messages.PRECONDITION_FAILED));
        assertEquals("Formatter returned a null report", thrown.getSuppressed()[0].getMessage());
    }

    @Test
    void givenColorOn_whenRequire_thenFormatterReceivesReportSettings() {

        final ConfiguredAssertions assertions = using(
                withFormatter((failure, configuration) -> new Report("color: " + configuration.text().isColorOn()))
                        .withReport(report -> report.withText(text -> text.withColorOn()))
        );

        final PreconditionFailedException thrown = assertThrows(
                PreconditionFailedException.class,
                () -> assertions.require(FAILING)
        );

        assertEquals("color: true", thrown.getMessage());
    }

    @Test
    void givenMessage_whenRequire_thenFormatterReceivesFailedAssertion() {

        final ConfiguredAssertions assertions = using(withFormatter(
                (failure, configuration) -> new Report(
                        failure.message().orElse("(none)") + ", " + failure.evaluation().isFalse()
                )
        ));

        assertEquals(
                "Speak friend, true",
                assertThrows(Throwable.class, () -> assertions.require(FAILING, "Speak friend")).getMessage()
        );
        assertEquals(
                "(none), true",
                assertThrows(Throwable.class, () -> assertions.require(FAILING, (String) null)).getMessage()
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("assertions")
    void givenFormatterThatUsesStackTrace_whenAssert_thenSameAsStackTraceOfException(
            final String name,
            final BiConsumer<ConfiguredAssertions, Expression> configured,
            final Runnable assertion
    ) {

        final AtomicReference<List<StackTraceElement>> captured = new AtomicReference<>();

        ZealConfiguration.update(current -> withFormatter((failure, configuration) -> {

            captured.set(failure.stackTrace());

            return new Report("Mellon");
        }));

        final List<StackTraceElement> thrown = List.of(assertThrows(Throwable.class, assertion::run).getStackTrace());
        final List<StackTraceElement> obtained = captured.get();

        // Both start in the same method, but on different lines of it
        assertEquals(thrown.getFirst().getClassName(), obtained.getFirst().getClassName());
        assertEquals(thrown.getFirst().getMethodName(), obtained.getFirst().getMethodName());
        assertEquals(thrown.subList(1, thrown.size()), obtained.subList(1, obtained.size()));
    }

    @Test
    void givenWorkingFormatter_whenRequire_thenNothingAttached() {

        final ConfiguredAssertions assertions = using(CUSTOM);

        assertEquals(0, assertThrows(Throwable.class, () -> assertions.require(FAILING)).getSuppressed().length);
    }
}
