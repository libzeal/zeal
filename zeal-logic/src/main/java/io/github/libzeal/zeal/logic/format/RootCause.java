package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

record RootCause(
        String expression,
        String expected,
        String actual,
        @Nullable String hint,
        List<String> trace
) {

    private static final String FIELD_FORMAT = "%-11s : %s";
    private static final String TRACE_SEPARATOR = " -> ";

    RootCause {
        requireNonNull(expression);
        requireNonNull(expected);
        requireNonNull(actual);
        trace = List.copyOf(trace);
    }

    static RootCause of(final Cause.Trace trace, final DisplayNames names) {

        final Rationale rationale = trace.rootCause().rationale();
        final List<String> traceNames = trace.evaluations()
                .stream()
                .map(names::nameOf)
                .toList();

        final String expected = trace.isNegated() ?
                rationale.negatedExpected() :
                rationale.expected();

        final String hint = trace.isNegated() ?
                rationale.negatedHint().orElse(null) :
                rationale.hint().orElse(null);

        return new RootCause(
                traceNames.getLast(),
                expected,
                rationale.actual(),
                hint,
                traceNames
        );
    }

    List<String> lines(final String firstLinePrefix, final String prefix) {

        final List<String> lines = new ArrayList<>();

        lines.add(firstLinePrefix + field("Expression", expression));
        lines.add(prefix + field("Expected", expected));
        lines.add(prefix + field("Actual", actual));

        if (hint != null) {
            lines.add(prefix + field("Hint", hint));
        }

        lines.add(prefix + field("Cause trace", String.join(TRACE_SEPARATOR, trace)));

        return lines;
    }

    private static String field(final String key, final String value) {
        return String.format(FIELD_FORMAT, key, value);
    }
}
