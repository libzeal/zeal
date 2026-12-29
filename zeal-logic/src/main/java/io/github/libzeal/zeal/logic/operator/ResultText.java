package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;

final class ResultText {

    private static final String PASSED = "passed";
    private static final String FAILED = "failed";
    private static final String SKIPPED = "skipped";

    private ResultText() {
    }

    static String passed() {
        return PASSED;
    }

    static String failed() {
        return FAILED;
    }

    static String skipped() {
        return SKIPPED;
    }

    static String of(final Evaluation evaluation) {
        return evaluation.isTrue() ? PASSED : FAILED;
    }
}
