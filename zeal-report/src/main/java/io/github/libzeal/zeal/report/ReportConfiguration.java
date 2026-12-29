package io.github.libzeal.zeal.report;

public sealed interface ReportConfiguration permits ImmutableReportConfiguration {

    static ReportConfiguration defaults() {
        return ImmutableReportConfiguration.DEFAULTS;
    }

    Formatter formatter();

    FormatConfiguration formatConfiguration();

    ReportConfiguration withFormatter(Formatter formatter);

    ReportConfiguration withColorOn();

    ReportConfiguration withColorOff();
}
