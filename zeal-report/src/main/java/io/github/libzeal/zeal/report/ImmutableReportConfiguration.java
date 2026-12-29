package io.github.libzeal.zeal.report;

import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.TextFormatter;
import org.jspecify.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of the values of a {@link ReportConfiguration}.
 *
 * @param customFormatter
 *         The formatter that creates the reports, or {@code null} to use the
 *         default formatter.
 * @param formatConfiguration
 *         The settings that the formatter receives.
 *
 * @author Justin Albano
 */
record ImmutableReportConfiguration(
        @Nullable Formatter customFormatter,
        FormatConfiguration formatConfiguration
) implements ReportConfiguration {

    static final ReportConfiguration DEFAULTS =
            new ImmutableReportConfiguration(null, FormatConfiguration.defaults());

    ImmutableReportConfiguration {
        requireNonNull(formatConfiguration);
    }

    @Override
    public Formatter formatter() {
        return customFormatter == null ? DefaultFormatter.INSTANCE : customFormatter;
    }

    @Override
    public ReportConfiguration withFormatter(final Formatter formatter) {
        return new ImmutableReportConfiguration(requireNonNull(formatter), formatConfiguration);
    }

    @Override
    public ReportConfiguration withColorOn() {
        return new ImmutableReportConfiguration(customFormatter, formatConfiguration.withColorOn());
    }

    @Override
    public ReportConfiguration withColorOff() {
        return new ImmutableReportConfiguration(customFormatter, formatConfiguration.withColorOff());
    }

    private static final class DefaultFormatter {

        // Only loaded when a report is needed, since the formatter uses many
        // classes that slow down the first assertion
        private static final Formatter INSTANCE = new TextFormatter();
    }
}
