package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;

import java.util.function.UnaryOperator;

public sealed interface ZealConfiguration permits DefaultZealConfiguration {

    static ZealConfiguration defaults() {
        return DefaultZealConfiguration.DEFAULTS;
    }

    EvaluationConfiguration evaluation();

    EvaluationFormatter evaluationFormatter();

    ZealConfiguration withEvaluation(UnaryOperator<EvaluationConfiguration> change);

    ZealConfiguration withEvaluationFormatter(EvaluationFormatter evaluationFormatter);
}
