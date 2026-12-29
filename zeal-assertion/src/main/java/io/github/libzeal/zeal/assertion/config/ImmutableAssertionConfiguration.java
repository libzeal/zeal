package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;
import org.jspecify.annotations.Nullable;

import java.util.Optional;
import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of {@link AssertionConfiguration}.
 *
 * @param evaluation
 *         The configuration for evaluating expressions.
 *
 * @author Justin Albano
 */
record ImmutableAssertionConfiguration(
        EvaluationConfiguration evaluation,
        ReportConfiguration exceptionReport,
        @Nullable FailureListenerConfiguration listener
) implements AssertionConfiguration {

    static final AssertionConfiguration DEFAULTS = new ImmutableAssertionConfiguration(
            EvaluationConfiguration.defaults(),
            ReportConfiguration.defaults(),
            null
    );

    ImmutableAssertionConfiguration {
        requireNonNull(evaluation);
        requireNonNull(exceptionReport);
    }

    @Override
    public AssertionConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {
        return new ImmutableAssertionConfiguration(change.apply(evaluation), exceptionReport, listener);
    }

    @Override
    public AssertionConfiguration withExceptionReport(final UnaryOperator<ReportConfiguration> change) {
        return new ImmutableAssertionConfiguration(evaluation, change.apply(exceptionReport), listener);
    }

    @Override
    public Optional<FailureListenerConfiguration> failureListener() {
        return Optional.ofNullable(listener);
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

        return new ImmutableAssertionConfiguration(
                evaluation,
                exceptionReport,
                new FailureListenerConfiguration(listener, report)
        );
    }

    @Override
    public AssertionConfiguration withoutFailureListener() {
        return new ImmutableAssertionConfiguration(evaluation, exceptionReport, null);
    }
}
