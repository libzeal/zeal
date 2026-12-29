package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of {@link AssertionConfiguration}.
 *
 * @param evaluation
 *         The configuration for evaluating expressions.
 * @param exceptionReport
 *         The configuration for the report in the message of an exception.
 * @param failureListeners
 *         The failure listeners and the configurations for their reports, in
 *         the order in which the listeners are called.
 *
 * @author Justin Albano
 */
record ImmutableAssertionConfiguration(
        EvaluationConfiguration evaluation,
        ReportConfiguration exceptionReport,
        List<FailureListenerConfiguration> failureListeners
) implements AssertionConfiguration {

    static final AssertionConfiguration DEFAULTS = new ImmutableAssertionConfiguration(
            EvaluationConfiguration.defaults(),
            ReportConfiguration.defaults(),
            List.of()
    );

    ImmutableAssertionConfiguration {
        requireNonNull(evaluation);
        requireNonNull(exceptionReport);
        failureListeners = List.copyOf(failureListeners);
    }

    @Override
    public AssertionConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {
        return new ImmutableAssertionConfiguration(change.apply(evaluation), exceptionReport, failureListeners);
    }

    @Override
    public AssertionConfiguration withExceptionReport(final UnaryOperator<ReportConfiguration> change) {
        return new ImmutableAssertionConfiguration(evaluation, change.apply(exceptionReport), failureListeners);
    }

    @Override
    public AssertionConfiguration withFailureListener(final FailureListener listener) {
        return withFailureListener(listener, UnaryOperator.identity());
    }

    @Override
    public AssertionConfiguration withFailureListener(
            final FailureListener listener,
            final UnaryOperator<ReportConfiguration> change
    ) {

        final ReportConfiguration report = change.apply(ReportConfiguration.defaults());
        final List<FailureListenerConfiguration> listeners = new ArrayList<>(failureListeners);

        listeners.add(new FailureListenerConfiguration(listener, report));

        return new ImmutableAssertionConfiguration(evaluation, exceptionReport, listeners);
    }

    @Override
    public AssertionConfiguration withoutFailureListeners() {
        return new ImmutableAssertionConfiguration(evaluation, exceptionReport, List.of());
    }
}
