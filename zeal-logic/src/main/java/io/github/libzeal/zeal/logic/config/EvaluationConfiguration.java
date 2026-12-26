package io.github.libzeal.zeal.logic.config;

public sealed interface EvaluationConfiguration permits DefaultEvaluationConfiguration {

    static EvaluationConfiguration defaults() {
        return DefaultEvaluationConfiguration.DEFAULTS;
    }

    boolean isTimingOn();

    EvaluationConfiguration withTimingOn();

    EvaluationConfiguration withTimingOff();
}
