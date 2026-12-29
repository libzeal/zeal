package io.github.libzeal.zeal.report.describe;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;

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

    public String text() {
        return text;
    }
}
