package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.report.Report;

import java.util.List;

import static java.util.Objects.requireNonNull;

public record ReportedFailure(Report report, String exceptionName, List<StackTraceElement> stackTrace) {

    public ReportedFailure {
        requireNonNull(report);
        requireNonNull(exceptionName);
        stackTrace = List.copyOf(stackTrace);
    }
}
