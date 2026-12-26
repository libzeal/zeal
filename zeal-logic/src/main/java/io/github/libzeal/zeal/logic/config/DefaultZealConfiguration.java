package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

record DefaultZealConfiguration(
        EvaluationConfiguration evaluation,
        EvaluationFormatter evaluationFormatter
) implements ZealConfiguration {

    static final ZealConfiguration DEFAULTS = new DefaultZealConfiguration(
            EvaluationConfiguration.defaults(),
            new DetailedTextEvaluationFormatter()
    );

    DefaultZealConfiguration {
        requireNonNull(evaluation);
        requireNonNull(evaluationFormatter);
    }

    @Override
    public ZealConfiguration withEvaluation(final UnaryOperator<EvaluationConfiguration> change) {
        return new DefaultZealConfiguration(change.apply(evaluation), evaluationFormatter);
    }

    @Override
    public ZealConfiguration withEvaluationFormatter(final EvaluationFormatter evaluationFormatter) {
        return new DefaultZealConfiguration(evaluation, evaluationFormatter);
    }
}
