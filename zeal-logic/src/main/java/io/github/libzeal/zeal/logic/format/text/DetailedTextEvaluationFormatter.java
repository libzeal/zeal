package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.format.EvaluationFormatter;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;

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

    /**
     * Creates a new formatter.
     */
    public DetailedTextEvaluationFormatter() {
    }

    @Override
    public String format(final Evaluation evaluation) {

        requireNonNull(evaluation);

        final List<Cause.Trace> traces = evaluation.cause().traces();
        final List<Section> headers = headers(evaluation, traces);
        final List<Section> sections = new ArrayList<>(headers);

        sections.add(Tree.of(evaluation, traces));

        return sections.stream()
                .map(section -> String.join(LINE_SEPARATOR, section.lines()))
                .collect(Collectors.joining(SECTION_SEPARATOR));
    }

    private static List<Section> headers(
            final Evaluation evaluation, final List<Trace> traces) {

        if (evaluation.isTrue()) {
            return List.of(
                    Summary.passed(evaluation)
            );
        }
        else {
            // The root causes are built once and shared, since the summary
            // names the first of them
            final RootCauses rootCauses = RootCauses.of(traces);

            return List.of(
                    Summary.failed(evaluation, rootCauses),
                    rootCauses
            );
        }
    }
}
