package io.github.libzeal.zeal.logic.config;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;

/**
 * The settings for evaluating expressions.
 * <p>
 * An evaluation configuration is immutable. Each {@code with} method returns a
 * changed copy, so ignoring its result has no effect.
 *
 * @author Justin Albano
 * @since 0.5.0
 */
public sealed interface EvaluationConfiguration permits ImmutableEvaluationConfiguration {

    /**
     * Obtains the default settings, which do not time evaluations.
     *
     * @return The default settings.
     */
    static EvaluationConfiguration defaults() {
        return ImmutableEvaluationConfiguration.DEFAULTS;
    }

    /**
     * Checks if evaluations are timed. If so, each evaluation records its
     * duration (see {@link Evaluation#duration()}), except for evaluations of
     * secrets, which are never timed.
     *
     * @return True if evaluations are timed; false otherwise.
     */
    boolean isTimingOn();

    /**
     * Creates a copy of these settings that times evaluations. Reading the
     * clock makes evaluations slower, so timing is off by default. This setting
     * is intended for debugging or maximum information, at the cost of longer
     * execution times for each evaluation.
     *
     * @return The changed copy.
     */
    EvaluationConfiguration withTimingOn();

    /**
     * Creates a copy of these settings that does not time evaluations
     * (evaluation timing is off by default).
     *
     * @return The changed copy.
     */
    EvaluationConfiguration withTimingOff();
}
