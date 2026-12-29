package io.github.libzeal.zeal.assertion;

import io.github.libzeal.zeal.assertion.config.AssertionConfiguration;
import io.github.libzeal.zeal.assertion.config.FailureListener;
import io.github.libzeal.zeal.assertion.config.FailureListenerConfiguration;
import io.github.libzeal.zeal.assertion.config.ReportedFailure;
import io.github.libzeal.zeal.assertion.error.PreconditionFailedException;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.unary.UnaryExpression;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.formatter.json.JsonFormatter;
import io.github.libzeal.zeal.report.formatter.text.MessageFormatter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static io.github.libzeal.zeal.assertion.Assertions.require;
import static io.github.libzeal.zeal.assertion.Assertions.using;
import static io.github.libzeal.zeal.assertion.test.Expressions.expression;
import static org.junit.jupiter.api.Assertions.*;

class FailureListenerTest {

    private static final AssertionConfiguration DEFAULTS = AssertionConfiguration.defaults();
    private static final UnaryExpression<Object> FAILING = expression(false, "Sauron");

    private final List<ReportedFailure> failures = new ArrayList<>();

    @AfterEach
    void tearDown() {
        AssertionConfiguration.update(configuration -> DEFAULTS);
    }

    private static Throwable failWith(final AssertionConfiguration configuration) {
        return assertThrows(Throwable.class, () -> using(configuration).require(FAILING, "Mellon"));
    }

    @Test
    void givenListener_whenFailed_thenReceivesReportAndExceptionDetails() {

        final Throwable thrown = failWith(DEFAULTS.withFailureListener(failures::add));

        assertEquals(1, failures.size());

        final ReportedFailure failure = failures.getFirst();

        assertEquals(thrown.getMessage(), failure.report().text());
        assertEquals(PreconditionFailedException.class.getName(), failure.exceptionName());
        assertEquals(List.of(thrown.getStackTrace()), failure.stackTrace());
        assertEquals(0, thrown.getSuppressed().length);
    }

    @Test
    void givenListener_whenNullSubjectFailed_thenReceivesNullPointerException() {

        final AssertionConfiguration configuration = DEFAULTS.withFailureListener(failures::add);

        assertThrows(NullPointerException.class, () -> using(configuration).require(expression(false, null)));

        assertEquals("java.lang.NullPointerException", failures.getFirst().exceptionName());
    }

    @Test
    void givenListener_whenPassed_thenNotCalled() {

        using(DEFAULTS.withFailureListener(failures::add)).require(expression(true, "Frodo"));

        assertEquals(List.of(), failures);
    }

    @Test
    void givenUpdatedConfiguration_whenStaticAssertionFails_thenListenerCalled() {

        AssertionConfiguration.update(c -> c.withFailureListener(failures::add));

        assertThrows(PreconditionFailedException.class, () -> require(FAILING));
        assertEquals(1, failures.size());
    }

    @Test
    void givenDifferentReports_whenFailed_thenEachOneUsesItsOwnSettings() {

        final Throwable thrown = failWith(DEFAULTS
                .withExceptionReport(report -> report.withColorOn())
                .withFailureListener(failures::add, report -> report.withFormatter(new JsonFormatter())));

        assertTrue(thrown.getMessage().contains("\u001B["));
        assertTrue(failures.getFirst().report().text().startsWith("{\"version\":1,\"message\":\"Mellon\","));
    }

    @Test
    void givenColorOnForListener_whenFailed_thenOnlyListenerReportIsColored() {

        final Throwable thrown = failWith(DEFAULTS.withFailureListener(failures::add, report -> report.withColorOn()));

        assertFalse(thrown.getMessage().contains("\u001B["));
        assertTrue(failures.getFirst().report().text().contains("\u001B["));
    }

    @Test
    void givenListenerThatThrows_whenFailed_thenAttachedToAssertionException() {

        final Error error = new AssertionError("The palantir is broken");
        final Throwable thrown = failWith(DEFAULTS.withFailureListener(failure -> {
            throw error;
        }));

        assertInstanceOf(PreconditionFailedException.class, thrown);
        assertArrayEquals(new Throwable[] { error }, thrown.getSuppressed());
    }

    @Test
    void givenListenerFormatterThatThrows_whenFailed_thenDefaultReportWithFailureAttached() {

        final IllegalStateException exception = new IllegalStateException("The quill broke");
        final Formatter broken = new Formatter() {

            @Override
            public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
                throw exception;
            }

            @Override
            public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
                throw exception;
            }
        };
        final Throwable thrown = failWith(
                DEFAULTS.withFailureListener(failures::add, report -> report.withFormatter(broken))
        );

        assertEquals(thrown.getMessage(), failures.getFirst().report().text());
        assertArrayEquals(new Throwable[] { exception }, thrown.getSuppressed());
    }

    @Test
    void givenSeveralListeners_whenFailed_thenCalledInOrderWithTheirOwnReports() {

        final List<String> calls = new ArrayList<>();
        final Throwable thrown = failWith(DEFAULTS
                .withFailureListener(failure -> calls.add("Frodo: " + failure.report().text()))
                .withFailureListener(
                        failure -> calls.add("Sam: " + failure.report().text()),
                        report -> report.withFormatter(new MessageFormatter())
                ));

        assertEquals(List.of("Frodo: " + thrown.getMessage(), "Sam: Mellon"), calls);
    }

    @Test
    void givenSameListenerTwice_whenFailed_thenCalledTwice() {

        final FailureListener listener = failures::add;

        failWith(DEFAULTS.withFailureListener(listener).withFailureListener(listener));

        assertEquals(2, failures.size());
    }

    @Test
    void givenSeveralListenersThatThrow_whenFailed_thenOthersCalledAndAllAttachedInOrder() {

        final RuntimeException first = new IllegalStateException("The palantir is broken");
        final Error second = new AssertionError("The beacons are not lit");
        final Throwable thrown = failWith(DEFAULTS
                .withFailureListener(failure -> {
                    throw first;
                })
                .withFailureListener(failure -> {
                    throw second;
                })
                .withFailureListener(failures::add));

        assertInstanceOf(PreconditionFailedException.class, thrown);
        assertArrayEquals(new Throwable[] { first, second }, thrown.getSuppressed());
        assertEquals(1, failures.size());
    }

    @Test
    void givenListenerFormatterThatThrowsError_whenFailed_thenAttachedAndOthersCalled() {

        final Error error = new StackOverflowError("The road goes ever on");
        final Formatter broken = new Formatter() {

            @Override
            public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
                throw error;
            }

            @Override
            public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
                throw error;
            }
        };
        final Throwable thrown = failWith(DEFAULTS
                .withFailureListener(failure -> fail(), report -> report.withFormatter(broken))
                .withFailureListener(failures::add));

        assertInstanceOf(PreconditionFailedException.class, thrown);
        assertArrayEquals(new Throwable[] { error }, thrown.getSuppressed());
        assertEquals(1, failures.size());
    }

    @Test
    void givenListeners_whenListModified_thenExceptionThrown() {

        final List<FailureListenerConfiguration> listeners = DEFAULTS.withFailureListener(failures::add)
                .failureListeners();

        assertThrows(UnsupportedOperationException.class, listeners::clear);
    }

    @Test
    void whenReportedFailure_thenOnlyHoldsText() {
        assertEquals(
                List.of(Report.class, String.class, List.class),
                Arrays.stream(ReportedFailure.class.getRecordComponents()).map(RecordComponent::getType).toList()
        );
        assertEquals(
                List.of(String.class),
                Arrays.stream(Report.class.getRecordComponents()).map(RecordComponent::getType).toList()
        );
    }

    @Test
    void givenListener_whenOtherSettingsChanged_thenListenerKeptUntilRemoved() {

        final FailureListener listener = failures::add;
        final AssertionConfiguration configuration = DEFAULTS.withFailureListener(listener)
                .withEvaluation(evaluation -> evaluation.withTimingOn())
                .withExceptionReport(report -> report.withColorOn());

        assertEquals(
                List.of(new FailureListenerConfiguration(listener, ReportConfiguration.defaults())),
                configuration.failureListeners()
        );
        assertEquals(List.of(), configuration.withoutFailureListeners().failureListeners());
        assertTrue(configuration.withoutFailureListeners().exceptionReport().formatConfiguration().isColorOn());
        assertEquals(List.of(), DEFAULTS.failureListeners());
    }

    @Test
    void givenNull_whenWithFailureListener_thenExceptionThrown() {
        assertThrows(NullPointerException.class, () -> DEFAULTS.withFailureListener(null));
        assertThrows(NullPointerException.class, () -> DEFAULTS.withFailureListener(failures::add, null));
        assertThrows(NullPointerException.class, () -> DEFAULTS.withFailureListener(failures::add, report -> null));
    }
}
