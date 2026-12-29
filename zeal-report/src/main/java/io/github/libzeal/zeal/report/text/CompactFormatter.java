package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.FormatConfiguration;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.text.block.Block;
import io.github.libzeal.zeal.report.text.block.Blocks;
import io.github.libzeal.zeal.report.text.block.Lines;
import io.github.libzeal.zeal.report.text.layout.Layout;
import io.github.libzeal.zeal.report.text.layout.Summary;

public final class CompactFormatter implements Formatter {

    private static final Formatter FORMATTER = new TextFormatter(new SummaryLayout());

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
