package io.github.libzeal.zeal.assertion.config;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;

record FixedFormatter(String text) implements Formatter {

    @Override
    public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
        return new Report(text);
    }

    @Override
    public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
        return new Report(text);
    }
}
