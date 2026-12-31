package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ImmutableAssertionConfigurationTest {

    private static final EvaluationConfiguration EVALUATION = EvaluationConfiguration.defaults();
    private static final ReportConfiguration REPORT = ReportConfiguration.defaults();
    private static final FailureListener LISTENER = failure -> { };
    private static final AssertionConfiguration DEFAULTS = ImmutableAssertionConfiguration.DEFAULTS;

    // -------------------------------------------------------------------------
    // Constructor
    // -------------------------------------------------------------------------

    @Test
    void givenNullEvaluation_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new ImmutableAssertionConfiguration(null, REPORT, List.of())
        );
    }

    @Test
    void givenNullExceptionReport_whenConstruct_thenExceptionThrown() {
        assertThrows(
                NullPointerException.class,
                () -> new ImmutableAssertionConfiguration(EVALUATION, null, List.of())
        );
    }

    @Test
    void givenListenersChangedAfterwards_whenConstruct_thenCopyKept() {

        final List<FailureListenerConfiguration> listeners = new ArrayList<>();
        final AssertionConfiguration configuration =
                new ImmutableAssertionConfiguration(EVALUATION, REPORT, listeners);

        listeners.add(new FailureListenerConfiguration(LISTENER, REPORT));

        assertEquals(List.of(), configuration.failureListeners());
    }

    // -------------------------------------------------------------------------
    // withEvaluation
    // -------------------------------------------------------------------------

    @Test
    void givenChange_whenWithEvaluation_thenOnlyEvaluationChanged() {
        assertEquals(
                new ImmutableAssertionConfiguration(EVALUATION.withTimingOn(), REPORT, List.of()),
                DEFAULTS.withEvaluation(EvaluationConfiguration::withTimingOn)
        );
    }

    // -------------------------------------------------------------------------
    // withExceptionReport
    // -------------------------------------------------------------------------

    @Test
    void givenChange_whenWithExceptionReport_thenOnlyExceptionReportChanged() {
        assertEquals(
                new ImmutableAssertionConfiguration(EVALUATION, REPORT.withColorOn(), List.of()),
                DEFAULTS.withExceptionReport(ReportConfiguration::withColorOn)
        );
    }

    // -------------------------------------------------------------------------
    // withFailureListener
    // -------------------------------------------------------------------------

    @Test
    void givenListener_whenWithFailureListener_thenAddedWithDefaultReport() {
        assertEquals(
                List.of(new FailureListenerConfiguration(LISTENER, REPORT)),
                DEFAULTS.withFailureListener(LISTENER).failureListeners()
        );
    }

    @Test
    void givenChange_whenWithFailureListener_thenAddedWithChangedReport() {
        assertEquals(
                List.of(new FailureListenerConfiguration(LISTENER, REPORT.withColorOn())),
                DEFAULTS.withFailureListener(LISTENER, ReportConfiguration::withColorOn).failureListeners()
        );
    }

    @Test
    void givenSecondListener_whenWithFailureListener_thenAddedAfterFirst() {

        final FailureListener second = failure -> { };

        assertEquals(
                List.of(
                        new FailureListenerConfiguration(LISTENER, REPORT),
                        new FailureListenerConfiguration(second, REPORT)
                ),
                DEFAULTS.withFailureListener(LISTENER).withFailureListener(second).failureListeners()
        );
    }

    // -------------------------------------------------------------------------
    // withoutFailureListeners
    // -------------------------------------------------------------------------

    @Test
    void givenListener_whenWithoutFailureListeners_thenRemoved() {
        assertEquals(DEFAULTS, DEFAULTS.withFailureListener(LISTENER).withoutFailureListeners());
    }
}
