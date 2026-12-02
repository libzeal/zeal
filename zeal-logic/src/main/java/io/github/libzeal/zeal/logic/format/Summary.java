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

    private static final int MAX_LINE_WIDTH = 120;
    private static final int MAX_NAME_WIDTH = 40;
    private static final int MIN_VALUE_WIDTH = 10;
    private static final String FAILED_EXPECTED = " failed: expected ";
    private static final String ACTUAL = ", actual ";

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
            return TextLayout.fit(name + " passed", MAX_LINE_WIDTH);
        }
        else if (firstRootCause == null) {
            return TextLayout.fit(name + " failed", MAX_LINE_WIDTH);
        }

        final String prefix = rootCauseCount > 1 ? rootCauseCount + " root causes; first: " : "";
        final String rootCauseName = TextLayout.fit(firstRootCause.expression(), MAX_NAME_WIDTH);

        // The expected and actual values share the width left over after the
        // rest of the line, so that the whole summary fits on one line
        final int remaining = MAX_LINE_WIDTH - prefix.length() - rootCauseName.length() -
                FAILED_EXPECTED.length() - ACTUAL.length();
        final int valueWidth = Math.max(MIN_VALUE_WIDTH, remaining / 2);

        final String line = prefix + rootCauseName +
                FAILED_EXPECTED + TextLayout.fitValue(firstRootCause.expected(), valueWidth) +
                ACTUAL + TextLayout.fitValue(firstRootCause.actual(), valueWidth);

        return TextLayout.fit(line, MAX_LINE_WIDTH);
    }
}
