package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.text.TextFormatter;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of {@link AssertionConfiguration}.
 *
 * @param evaluation
 *         The configuration for evaluating expressions.
 * @param report
 *         The configuration for all reports.
 * @param customFormatter
 *         The formatter that creates the report of a failed assertion, or
 *         {@code null} to use the default formatter.
 *
 * @author Justin Albano
 */
record ImmutableAssertionConfiguration(
        EvaluationConfiguration evaluation,
        ReportConfiguration report,
        @Nullable Formatter customFormatter
) implements AssertionConfiguration {

    static final AssertionConfiguration DEFAULTS = new ImmutableAssertionConfiguration(
            EvaluationConfiguration.defaults(),
            ReportConfiguration.defaults(),
            null
    );

    ImmutableAssertionConfiguration {
        requireNonNull(evaluation);
        requireNonNull(report);
    }

    @Override
    public Formatter formatter() {
        return customFormatter == null ? DefaultFormatter.INSTANCE : customFormatter;
    }

    @Override
    public AssertionConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {

        final EvaluationConfiguration changed = change.apply(evaluation);

        return new ImmutableAssertionConfiguration(changed, report, customFormatter);
    }

    @Override
    public AssertionConfiguration withReport(final UnaryOperator<ReportConfiguration> change) {

        final ReportConfiguration changed = change.apply(report);

        return new ImmutableAssertionConfiguration(evaluation, changed, customFormatter);
    }

    @Override
    public AssertionConfiguration withFormatter(final Formatter formatter) {
        return new ImmutableAssertionConfiguration(evaluation, report, requireNonNull(formatter));
    }

    private static final class DefaultFormatter {

        // Only loaded when a report is needed, since the formatter uses many
        // classes that slow down the first assertion
        private static final Formatter INSTANCE = new TextFormatter();
    }
}
