package io.github.libzeal.zeal.report;

import java.util.function.UnaryOperator;

/**
 * The settings for all reports, such as the report of a failed assertion. These
 * settings are not specific to a formatter: Every {@link EvaluationFormatter}
 * receives them and is expected to follow the ones that apply to its reports.
 * <p>
 * A report configuration is immutable. Each {@code with} method returns a
 * changed copy, so ignoring its result has no effect.
 *
 * @author Justin Albano
 */
public sealed interface ReportConfiguration permits ImmutableReportConfiguration {

    /**
     * Obtains the default settings.
     *
     * @return The default settings.
     */
    static ReportConfiguration defaults() {
        return ImmutableReportConfiguration.DEFAULTS;
    }

    TextReportConfiguration text();

    ReportConfiguration withText(UnaryOperator<TextReportConfiguration> change);
}
