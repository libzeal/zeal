package io.github.libzeal.zeal.logic.operator;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;

/**
 * The names of the results of evaluations, which are used in the rationales of
 * the logical operators, such as {@code "2 passed, 1 failed"}.
 *
 * @author Justin Albano
 */
final class ResultText {

    private static final String PASSED = "passed";
    private static final String FAILED = "failed";
    private static final String SKIPPED = "skipped";

    private ResultText() {
    }

    /**
     * Obtains the name of the result of an evaluation that is true.
     *
     * @return The name of the result.
     */
    static String passed() {
        return PASSED;
    }

    /**
     * Obtains the name of the result of an evaluation that is false.
     *
     * @return The name of the result.
     */
    static String failed() {
        return FAILED;
    }

    /**
     * Obtains the name of the result of an evaluation that was skipped.
     *
     * @return The name of the result.
     */
    static String skipped() {
        return SKIPPED;
    }

    /**
     * Obtains the name of the result of the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation.
     *
     * @return The name of the result.
     */
    static String of(final Evaluation evaluation) {
        return evaluation.isTrue() ? PASSED : FAILED;
    }
}
