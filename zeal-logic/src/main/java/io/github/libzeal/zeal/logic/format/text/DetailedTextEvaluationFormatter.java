package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.EvaluationFormatter;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A simple formatter that provides information about the root cause of a failed
 * evaluation, as well as a tree-based view of the evaluation.
 *
 * @author Justin Albano
 */
public final class DetailedTextEvaluationFormatter implements EvaluationFormatter {

    private final TextConfiguration configuration;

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
    DetailedTextEvaluationFormatter(final TextConfiguration configuration) {
        this.configuration = requireNonNull(configuration);
    }

    @Override
    public String format(final Evaluation evaluation) {

        requireNonNull(evaluation);

        final List<Cause.Trace> traces = evaluation.cause().traces();
        final Blocks.Stacked blocks = Blocks.stacked();

        if (evaluation.isTrue()) {
            blocks.add(blockOf(Summary.passed(evaluation, configuration)));
        }
        else {

            // The root causes are built once and shared, since the summary
            // names the first of them
            final RootCauses rootCauses = RootCauses.of(traces, configuration.rootCauses(), configuration.diffFormatter());

            blocks.add(blockOf(Summary.failed(evaluation, rootCauses, configuration)));
            blocks.add(rootCauses);
        }

        return blocks.add(Section.of(blockOf(Tree.of(evaluation, traces, configuration))).spaceAbove(1))
                .render(configuration.maximumLineWidth())
                .toString();
    }

    private static Block blockOf(final TextSection section) {
        return width -> Lines.of(section.lines());
    }
}
