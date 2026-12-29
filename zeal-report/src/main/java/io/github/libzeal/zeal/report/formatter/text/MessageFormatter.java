package io.github.libzeal.zeal.report.formatter.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.Report;

import static java.util.Objects.requireNonNull;

/**
 * A formatter that creates no report. The text for a failed assertion is only
 * the message supplied to the assertion, exactly as it is written, or empty if
 * there is none. This is useful when nothing about the evaluation should be
 * shown in an exception, such as when a failure listener already logs the full
 * report.
 *
 * @author Justin Albano
 */
public final class MessageFormatter implements Formatter {

    /**
     * Creates a message formatter.
     */
    public MessageFormatter() {
    }

    /**
     * {@inheritDoc}
     * <p>
     * An evaluation has no message, so the text is always empty.
     */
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
