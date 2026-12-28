package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;

/**
 * A service responsible for formatting an {@link Evaluation}.
 *
 * @author Justin Albano
 */
public interface EvaluationFormatter {

    /**
     * Formats the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation to format.
     * @param configuration
     *         The settings for all reports, such as whether to use color. The
     *         formatter is expected to follow the ones that apply to its
     *         reports.
     *
     * @return The formatted evaluation.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    String format(Evaluation evaluation, ReportConfiguration configuration);
}
