package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Cause;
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
public final class SimpleEvaluationFormatter implements EvaluationFormatter {

    private static final String LINE_SEPARATOR = "\n";
    private static final String SECTION_SEPARATOR = "\n\n";

    /**
     * Creates a new formatter.
     */
    public SimpleEvaluationFormatter() {
    }

    @Override
    public String format(final Evaluation evaluation) {

        requireNonNull(evaluation);

        final List<Cause.Trace> traces = evaluation.cause().traces();
        final DisplayNames names = DisplayNames.of(evaluation);
        final List<Section> sections = new ArrayList<>();

        sections.add(Summary.of(evaluation, traces, names));

        if (!evaluation.isTrue()) {
            sections.add(RootCauses.of(traces, names));
        }

        sections.add(Tree.of(evaluation, traces, names));

        return sections.stream()
                .map(section -> String.join(LINE_SEPARATOR, section.lines()))
                .collect(Collectors.joining(SECTION_SEPARATOR));
    }
}
