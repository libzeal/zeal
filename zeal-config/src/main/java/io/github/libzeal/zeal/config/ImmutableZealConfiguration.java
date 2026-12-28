package io.github.libzeal.zeal.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.EvaluationFormatter;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.text.DetailedTextEvaluationFormatter;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of {@link ZealConfiguration}.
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
record ImmutableZealConfiguration(
        EvaluationConfiguration evaluation,
        ReportConfiguration report,
        @Nullable EvaluationFormatter customFormatter
) implements ZealConfiguration {

    static final ZealConfiguration DEFAULTS = new ImmutableZealConfiguration(
            EvaluationConfiguration.defaults(),
            ReportConfiguration.defaults(),
            null
    );

    ImmutableZealConfiguration {
        requireNonNull(evaluation);
        requireNonNull(report);
    }

    @Override
    public EvaluationFormatter evaluationFormatter() {
        return customFormatter == null ? DefaultFormatter.INSTANCE : customFormatter;
    }

    @Override
    public ZealConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {

        final EvaluationConfiguration changed = change.apply(evaluation);

        return new ImmutableZealConfiguration(changed, report, customFormatter);
    }

    @Override
    public ZealConfiguration withReport(final UnaryOperator<ReportConfiguration> change) {

        final ReportConfiguration changed = change.apply(report);

        return new ImmutableZealConfiguration(evaluation, changed, customFormatter);
    }

    @Override
    public ZealConfiguration withEvaluationFormatter(final EvaluationFormatter evaluationFormatter) {
        return new ImmutableZealConfiguration(evaluation, report, requireNonNull(evaluationFormatter));
    }

    private static final class DefaultFormatter {

        // Only loaded when a report is needed, since the formatter uses many
        // classes that slow down the first assertion
        private static final EvaluationFormatter INSTANCE = new DetailedTextEvaluationFormatter();
    }
}
