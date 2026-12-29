package io.github.libzeal.zeal.report;

import java.util.function.UnaryOperator;

import static java.util.Objects.requireNonNull;

/**
 * An immutable representation of the values of a {@link ReportConfiguration}.
 *
 * @author Justin Albano
 */
record ImmutableReportConfiguration(TextReportConfiguration text) implements ReportConfiguration {

    static final ReportConfiguration DEFAULTS = new ImmutableReportConfiguration(TextReportConfiguration.defaults());

    ImmutableReportConfiguration {
        requireNonNull(text);
    }

    @Override
    public ReportConfiguration withText(final UnaryOperator<TextReportConfiguration> change) {
        return new ImmutableReportConfiguration(change.apply(text));
    }
}
