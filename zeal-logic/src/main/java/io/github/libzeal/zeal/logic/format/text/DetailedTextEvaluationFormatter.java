package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.config.OutputConfiguration;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Blocks;
import io.github.libzeal.zeal.logic.format.text.layout.Section;

import static java.util.Objects.requireNonNull;

/**
 * A simple formatter that provides information about the root cause of a failed
 * evaluation, as well as a tree-based view of the evaluation.
 *
 * @param configuration
 *         The configuration of the output.
 *
 * @author Justin Albano
 */
public record DetailedTextEvaluationFormatter(
        TextConfiguration configuration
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
     * @param configuration
     *         The configuration of the output.
     *
     * @throws NullPointerException
     *         The supplied configuration is {@code null}.
     */
    public DetailedTextEvaluationFormatter {
        requireNonNull(configuration);
    }

    @Override
    public String format(final Evaluation evaluation, final OutputConfiguration output) {

        requireNonNull(evaluation);
        requireNonNull(output);

        final Theme theme = output.isColorOn() ?
                configuration.colorTheme() :
                new PlainTheme(configuration.plainSymbols());
        final Block report = Blocks.stacked()
                .add(Summary.of(evaluation))
                .addIf(!evaluation.isTrue(), () -> RootCauses.of(evaluation, configuration.rootCauses()))
                .add(Section.of(Tree.of(evaluation, configuration.tree())).heading("Evaluation").spaceAbove(1));

        return theme.display(report, configuration.maximumLineWidth());
    }
}
