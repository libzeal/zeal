package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;

import java.util.function.UnaryOperator;

public sealed interface ZealConfiguration permits DefaultZealConfiguration {

    static ZealConfiguration defaults() {
        return DefaultZealConfiguration.DEFAULTS;
    }

    static ZealConfiguration current() {
        return SharedConfiguration.INSTANCE.current();
    }

    static void update(final UnaryOperator<ZealConfiguration> change) {
        SharedConfiguration.INSTANCE.update(change);
    }

    EvaluationConfiguration evaluation();

    EvaluationFormatter evaluationFormatter();

    ZealConfiguration withEvaluation(UnaryOperator<EvaluationConfiguration> change);

    ZealConfiguration withEvaluationFormatter(EvaluationFormatter evaluationFormatter);
}
