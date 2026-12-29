package io.github.libzeal.zeal.report.describe;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;

import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;

public enum Outcome {

    PASSED("passed"),
    FAILED("failed"),
    SKIPPED("skipped");

    private final String text;

    Outcome(final String text) {
        this.text = text;
    }

    public static Outcome of(final Evaluation evaluation) {
        return evaluation.isTrue() ? PASSED : FAILED;
    }

    public static Outcome of(final SkippableEvaluation evaluation) {
        return switch (evaluation) {
            case SkippableEvaluation.Evaluated(Evaluation evaluated) -> of(evaluated);
            case SkippableEvaluation.Skipped ignored -> SKIPPED;
        };
    }

    public static Map<Outcome, Integer> count(final Collection<? extends SkippableEvaluation> evaluations) {

        final Map<Outcome, Integer> counts = new EnumMap<>(Outcome.class);

        for (final SkippableEvaluation evaluation : evaluations) {
            counts.merge(of(evaluation), 1, Integer::sum);
        }

        return counts;
    }

    public String text() {
        return text;
    }
}
