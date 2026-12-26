package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.DetailedTextEvaluationFormatter;

import static java.util.Objects.requireNonNull;

record DefaultZealConfiguration(EvaluationFormatter evaluationFormatter) implements ZealConfiguration {

    static final ZealConfiguration DEFAULTS = new DefaultZealConfiguration(new DetailedTextEvaluationFormatter());

    DefaultZealConfiguration {
        requireNonNull(evaluationFormatter);
    }

    @Override
    public ZealConfiguration withEvaluationFormatter(final EvaluationFormatter evaluationFormatter) {
        return new DefaultZealConfiguration(evaluationFormatter);
    }
}
