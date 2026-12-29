package io.github.libzeal.zeal.report.formatter.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.formatter.FormatConfiguration;
import io.github.libzeal.zeal.report.formatter.Formatter;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Blocks;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.layout.Layout;
import io.github.libzeal.zeal.report.formatter.text.layout.Summary;
import io.github.libzeal.zeal.report.Report;

/**
 * A formatter that creates text with only a summary of an evaluation. The
 * report of a failed assertion is the message supplied to the assertion,
 * followed by the summary. For example:
 * <pre>{@code
 * Only Sam may carry it
 * isEqualTo[Sam] failed: expected Sam, actual Frodo
 * }</pre>
 * The summary is always a single line (see {@link Summary}). It is colored if
 * color is on, but its width and look cannot be changed. A
 * {@link TextFormatter} with its own layout can be used if more configuration
 * is needed.
 *
 * @author Justin Albano
 */
public final class CompactFormatter implements Formatter {

    private static final Formatter FORMATTER = new TextFormatter(new SummaryLayout());

    /**
     * Creates a compact formatter.
     */
    public CompactFormatter() {
    }

    @Override
    public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {
        return FORMATTER.format(evaluation, configuration);
    }

    @Override
    public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {
        return FORMATTER.formatFailure(failure, configuration);
    }

    /**
     * The layout of the report, which only contains the message (if there is
     * one) and the summary.
     */
    private static final class SummaryLayout implements Layout {

        @Override
        public Block arrange(final Evaluation evaluation) {
            return Summary.of(evaluation);
        }

        @Override
        public Block arrangeFailure(final FailedAssertion failure) {

            final Blocks.Stacked blocks = Blocks.stacked();

            failure.message().ifPresent(message -> blocks.add(Blocks.fixed(Lines.verbatim(message))));

            return blocks.add(arrange(failure.evaluation()));
        }
    }
}
