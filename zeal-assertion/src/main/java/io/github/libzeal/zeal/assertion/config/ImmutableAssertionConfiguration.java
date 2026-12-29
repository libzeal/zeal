package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.ReportConfiguration;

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
        ReportConfiguration exceptionReport
) implements AssertionConfiguration {

    static final AssertionConfiguration DEFAULTS = new ImmutableAssertionConfiguration(
            EvaluationConfiguration.defaults(),
            ReportConfiguration.defaults()
    );

    ImmutableAssertionConfiguration {
        requireNonNull(evaluation);
        requireNonNull(exceptionReport);
    }

    @Override
    public AssertionConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {
        return new ImmutableAssertionConfiguration(change.apply(evaluation), exceptionReport);
    }

    @Override
    public AssertionConfiguration withExceptionReport(final UnaryOperator<ReportConfiguration> change) {
        return new ImmutableAssertionConfiguration(evaluation, change.apply(exceptionReport));
    }
}
