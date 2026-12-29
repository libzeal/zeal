package io.github.libzeal.zeal.report.formatter;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.Report;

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
     *         The settings that every formatter receives, such as whether to
     *         use color. The formatter is expected to follow the ones that
     *         apply to its reports.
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
     *         The settings that every formatter receives, such as whether to
     *         use color. The formatter is expected to follow the ones that
     *         apply to its reports.
     *
     * @return The report.
     *
     * @throws NullPointerException
     *         Either of the supplied arguments is {@code null}.
     */
    Report formatFailure(FailedAssertion failure, FormatConfiguration configuration);
}
