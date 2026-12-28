package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;

/**
 * A service responsible for creating {@link Report}s.
 *
 * @author Justin Albano
 */
public interface Formatter {

    /**
     * Creates a report of the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation to format.
     * @param configuration
     *         The settings for all reports, such as whether to use color. The
     *         formatter is expected to follow the ones that apply to its
     *         reports.
     *
     * @return The report.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    Report format(Evaluation evaluation, ReportConfiguration configuration);

    Report formatFailure(FailedAssertion failure, ReportConfiguration configuration);
}
