package io.github.libzeal.zeal.report.text;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.EvaluationFormatter;
import io.github.libzeal.zeal.report.ReportConfiguration;
import io.github.libzeal.zeal.report.text.block.Block;
import io.github.libzeal.zeal.report.text.block.Blocks;
import io.github.libzeal.zeal.report.text.block.Section;

import static java.util.Objects.requireNonNull;

/**
 * A simple formatter that provides information about the root cause of a failed
 * evaluation, as well as a tree-based view of the evaluation.
 *
 * @param text
 *         The configuration of the layout and theme.
 *
 * @author Justin Albano
 */
public record DetailedTextEvaluationFormatter(
        TextConfiguration text
) implements EvaluationFormatter {

    /**
     * Creates a new formatter.
     */
    public DetailedTextEvaluationFormatter() {
        this(TextConfiguration.defaults());
    }

    /**
     * Creates a formatter that uses the supplied configuration.
     *
     * @param text
     *         The configuration of the layout and theme.
     *
     * @throws NullPointerException
     *         The supplied configuration is {@code null}.
     */
    public DetailedTextEvaluationFormatter {
        requireNonNull(text);
    }

    @Override
    public String format(final Evaluation evaluation, final ReportConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        final Block report = Blocks.stacked()
                .add(Summary.of(evaluation))
                .addIf(!evaluation.isTrue(), () -> RootCauses.of(evaluation, text.rootCauses()))
                .add(Section.of(Tree.of(evaluation, text.tree())).heading("Evaluation").spaceAbove(1));

        return text.theme().display(report, configuration.text());
    }
}
