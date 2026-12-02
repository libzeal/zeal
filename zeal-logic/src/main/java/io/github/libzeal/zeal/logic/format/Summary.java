package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import org.jspecify.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

record Summary(
        String name,
        boolean passed,
        @Nullable RootCause firstRootCause,
        int rootCauseCount
) implements Section {

    Summary {
        requireNonNull(name);
    }

    static Summary of(final Evaluation evaluation, final List<Cause.Trace> traces, final DisplayNames names) {

        final String name = names.nameOf(evaluation);

        if (evaluation.isTrue()) {
            return new Summary(name, true, null, 0);
        }
        else if (traces.isEmpty()) {
            return new Summary(name, false, null, 0);
        }

        return new Summary(name, false, RootCause.of(traces.getFirst(), names), traces.size());
    }

    @Override
    public List<String> lines() {
        return List.of(line());
    }

    private String line() {

        if (passed) {
            return name + " passed";
        }
        else if (firstRootCause == null) {
            return name + " failed";
        }

        final String summary = firstRootCause.expression() +
                " failed: expected " + firstRootCause.expected() +
                ", actual " + firstRootCause.actual();

        if (rootCauseCount > 1) {
            return rootCauseCount + " root causes; first: " + summary;
        }

        return summary;
    }
}
