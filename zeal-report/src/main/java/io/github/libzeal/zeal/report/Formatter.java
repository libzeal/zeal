package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;

/**
 * A component responsible for creating {@link Report}s.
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
     *         formatter is expected to follow the settings that apply to its
     *         reports (for example, the text settings for text formatters).
     *
     * @return The report.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    Report format(Evaluation evaluation, FormatConfiguration configuration);

    /**
     * Creates a report of the supplied failed assertion. The text of the report
     * is used as the whole message of the exception, so the report should
     * include the message supplied to the assertion, if there is one.
     *
     * @param failure
     *         The failed assertion.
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
    Report formatFailure(FailedAssertion failure, FormatConfiguration configuration);
}
