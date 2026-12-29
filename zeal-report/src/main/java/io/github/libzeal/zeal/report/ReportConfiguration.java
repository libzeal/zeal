package io.github.libzeal.zeal.report;

import java.util.function.UnaryOperator;

/**
 * The settings for all reports, such as the report of a failed assertion. These
 * settings are not specific to a formatter: Every {@link Formatter} receives
 * them and is expected to follow the ones that apply to its reports.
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

    /**
     * Obtains the settings for text reports.
     *
     * @return The settings for text reports.
     */
    TextReportConfiguration text();

    /**
     * Creates a copy of these settings with changed settings for text reports.
     * For example:
     * <pre>{@code
     * ReportConfiguration.defaults().withText(t -> t.withMaximumLineWidth(80));
     * }</pre>
     *
     * @param change
     *         Creates the new settings from the current ones.
     *
     * @return The changed copy.
     *
     * @throws NullPointerException
     *         The supplied function or its result is {@code null}.
     */
    ReportConfiguration withText(UnaryOperator<TextReportConfiguration> change);
}
