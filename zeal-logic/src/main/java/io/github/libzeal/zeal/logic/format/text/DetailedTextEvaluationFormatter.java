package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.EvaluationFormatter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static java.util.Objects.requireNonNull;

/**
 * A simple formatter that provides information about the root cause of a failed
 * evaluation, as well as a tree-based view of the evaluation.
 *
 * @author Justin Albano
 */
public final class DetailedTextEvaluationFormatter implements EvaluationFormatter {

    private static final String LINE_SEPARATOR = "\n";
    private static final String SECTION_SEPARATOR = "\n\n";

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
        final List<TextSection> headers = headers(evaluation, traces);
        final List<TextSection> sections = new ArrayList<>(headers);

        sections.add(Tree.of(evaluation, traces, configuration));

        return sections.stream()
                .map(section -> String.join(LINE_SEPARATOR, section.lines()))
                .collect(Collectors.joining(SECTION_SEPARATOR));
    }

    private List<TextSection> headers(
            final Evaluation evaluation, final List<Trace> traces) {

        if (evaluation.isTrue()) {
            return List.of(
                    Summary.passed(evaluation, configuration)
            );
        }
        else {
            // The root causes are built once and shared, since the summary
            // names the first of them
            final RootCauses rootCauses = RootCauses.of(traces, configuration.rootCauses(), configuration.diffFormatter());

            return List.of(
                    Summary.failed(evaluation, rootCauses, configuration),
                    rootCauses
            );
        }
    }
}
