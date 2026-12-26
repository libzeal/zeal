package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;

public sealed interface ZealConfiguration permits DefaultZealConfiguration {

    static ZealConfiguration defaults() {
        return DefaultZealConfiguration.DEFAULTS;
    }

    EvaluationFormatter evaluationFormatter();

    ZealConfiguration withEvaluationFormatter(EvaluationFormatter evaluationFormatter);
}
