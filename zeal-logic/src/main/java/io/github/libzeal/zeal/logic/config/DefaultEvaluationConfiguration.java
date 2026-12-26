package io.github.libzeal.zeal.logic.config;

record DefaultEvaluationConfiguration(boolean isTimingOn) implements EvaluationConfiguration {

    static final EvaluationConfiguration DEFAULTS = new DefaultEvaluationConfiguration(false);

    @Override
    public EvaluationConfiguration withTimingOn() {
        return new DefaultEvaluationConfiguration(true);
    }

    @Override
    public EvaluationConfiguration withTimingOff() {
        return new DefaultEvaluationConfiguration(false);
    }
}
