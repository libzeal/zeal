package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.ReportConfiguration;

import static java.util.Objects.requireNonNull;

public record FailureListenerConfiguration(FailureListener listener, ReportConfiguration report) {

    public FailureListenerConfiguration {
        requireNonNull(listener);
        requireNonNull(report);
    }
}
