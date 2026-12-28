package io.github.libzeal.zeal.config;

import io.github.libzeal.zeal.logic.evaluation.EvaluationConfiguration;
import io.github.libzeal.zeal.report.EvaluationFormatter;
import io.github.libzeal.zeal.report.OutputConfiguration;
import io.github.libzeal.zeal.report.text.DetailedTextEvaluationFormatter;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of {@link ZealConfiguration}.
 *
 * @param evaluation
 *         The configuration for evaluating expressions.
 * @param output
 *         The configuration for all output (such as logs and console output).
 * @param customFormatter
 *         The formatter that creates the report of a failed assertion, or
 *         {@code null} to use the default formatter.
 *
 * @author Justin Albano
 */
record ImmutableZealConfiguration(
        EvaluationConfiguration evaluation,
        OutputConfiguration output,
        @Nullable EvaluationFormatter customFormatter
) implements ZealConfiguration {

    static final ZealConfiguration DEFAULTS = new ImmutableZealConfiguration(
            EvaluationConfiguration.defaults(),
            OutputConfiguration.defaults(),
            null
    );

    ImmutableZealConfiguration {
        requireNonNull(evaluation);
        requireNonNull(output);
    }

    @Override
    public EvaluationFormatter evaluationFormatter() {
        return customFormatter == null ? DefaultFormatter.INSTANCE : customFormatter;
    }

    @Override
    public ZealConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {

        final EvaluationConfiguration changed = change.apply(evaluation);

        return new ImmutableZealConfiguration(changed, output, customFormatter);
    }

    @Override
    public ZealConfiguration withOutput(final UnaryOperator<OutputConfiguration> change) {

        final OutputConfiguration changed = change.apply(output);

        return new ImmutableZealConfiguration(evaluation, changed, customFormatter);
    }

    @Override
    public ZealConfiguration withEvaluationFormatter(final EvaluationFormatter evaluationFormatter) {
        return new ImmutableZealConfiguration(evaluation, output, requireNonNull(evaluationFormatter));
    }

    private static final class DefaultFormatter {

        // Only loaded when a report is needed, since the formatter uses many
        // classes that slow down the first assertion
        private static final EvaluationFormatter INSTANCE = new DetailedTextEvaluationFormatter();
    }
}
