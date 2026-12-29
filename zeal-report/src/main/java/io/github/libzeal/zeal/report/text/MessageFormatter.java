package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.FormatConfiguration;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.Report;

import static java.util.Objects.requireNonNull;

public final class MessageFormatter implements Formatter {

    public MessageFormatter() {
    }

    @Override
    public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        return new Report("");
    }

    @Override
    public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {

        requireNonNull(configuration);

        return new Report(failure.message().orElse(""));
    }
}
