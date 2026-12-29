package io.github.libzeal.zeal.report.describe;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

/**
 * The outcome of an evaluation, as it is named in reports. For example,
 * {@code Outcome.of(evaluation).text()} is {@code "passed"} for an evaluation
 * that is true.
 *
 * @author Justin Albano
 */
public enum Outcome {

    /**
     * The evaluation is true.
     */
    PASSED("passed"),

    /**
     * The evaluation is false.
     */
    FAILED("failed"),

    /**
     * The expression was not evaluated, since the result was already decided
     * without it.
     */
    SKIPPED("skipped");

    private final String text;

    Outcome(final String text) {
        this.text = text;
    }

    /**
     * Obtains the outcome of the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation.
     *
     * @return {@link #PASSED} if the evaluation is true, or {@link #FAILED}
     * otherwise.
     *
     * @throws NullPointerException
     *         The supplied evaluation is {@code null}.
     */
    public static Outcome of(final Evaluation evaluation) {
        return evaluation.isTrue() ? PASSED : FAILED;
    }

    /**
     * Obtains the outcome of the supplied evaluation, which may have been
     * skipped.
     *
     * @param evaluation
     *         The evaluation.
     *
     * @return {@link #SKIPPED} if the evaluation was skipped, {@link #PASSED}
     * if it is true, or {@link #FAILED} otherwise.
     *
     * @throws NullPointerException
     *         The supplied evaluation is {@code null}.
     */
    public static Outcome of(final SkippableEvaluation evaluation) {
        return switch (evaluation) {
            case SkippableEvaluation.Evaluated(Evaluation evaluated) ->
                    of(evaluated);
            case SkippableEvaluation.Skipped ignored -> SKIPPED;
        };
    }

    /**
     * Counts the supplied evaluations by their outcome.
     *
     * @param evaluations
     *         The evaluations to count.
     *
     * @return The number of evaluations with each outcome, in the order of the
     * outcomes. An outcome that none of the evaluations have is not included.
     *
     * @throws NullPointerException
     *         The supplied collection is {@code null} or contains a
     *         {@code null} evaluation.
     */
    public static Map<Outcome, Integer> count(final Collection<? extends SkippableEvaluation> evaluations) {

        final Map<Outcome, Integer> counts = new EnumMap<>(Outcome.class);

        for (final SkippableEvaluation evaluation : evaluations) {
            counts.merge(of(evaluation), 1, Integer::sum);
        }

        return counts;
    }

    /**
     * Obtains the name of this outcome, such as {@code "passed"}.
     *
     * @return The name of this outcome.
     */
    public String text() {
        return text;
    }
}
