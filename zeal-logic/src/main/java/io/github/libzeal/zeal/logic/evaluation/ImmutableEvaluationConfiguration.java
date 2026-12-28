package io.github.libzeal.zeal.logic.evaluation;

/**
 * An immutable representation of the values of an
 * {@link EvaluationConfiguration}.
 *
 * @param isTimingOn
 *         True if the duration of evaluations should be recorded during
 *         evaluation; false otherwise. This value is toggled using the
 *         {@link #withTimingOn()} and {@link #withTimingOff()} methods.
 *
 * @author Justin Albano
 */
record ImmutableEvaluationConfiguration(
        boolean isTimingOn
) implements EvaluationConfiguration {

    static final EvaluationConfiguration DEFAULTS = new ImmutableEvaluationConfiguration(false);

    @Override
    public EvaluationConfiguration withTimingOn() {
        return new ImmutableEvaluationConfiguration(true);
    }

    @Override
    public EvaluationConfiguration withTimingOff() {
        return new ImmutableEvaluationConfiguration(false);
    }
}
