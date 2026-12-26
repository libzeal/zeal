package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of {@link ZealConfiguration}.
 *
 * @param evaluation
 *         The configuration for evaluating expressions.
 * @param evaluationFormatter
 *         The formatter that creates the report of a failed assertion.
 *
 * @author Justin Albano
 */
record ImmutableZealConfiguration(
        EvaluationConfiguration evaluation,
        EvaluationFormatter evaluationFormatter
) implements ZealConfiguration {

    static final ZealConfiguration DEFAULTS = new ImmutableZealConfiguration(
            EvaluationConfiguration.defaults(),
            new DetailedTextEvaluationFormatter()
    );

    ImmutableZealConfiguration {
        requireNonNull(evaluation);
        requireNonNull(evaluationFormatter);
    }

    @Override
    public ZealConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {

        final EvaluationConfiguration changed = change.apply(evaluation);

        return new ImmutableZealConfiguration(changed, evaluationFormatter);
    }

    @Override
    public ZealConfiguration withEvaluationFormatter(final EvaluationFormatter evaluationFormatter) {
        return new ImmutableZealConfiguration(evaluation, evaluationFormatter);
    }
}
