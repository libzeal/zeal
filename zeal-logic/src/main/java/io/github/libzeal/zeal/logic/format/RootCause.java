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
    private static final int VALUE_WIDTH = 100;
    private static final int MAX_VALUE_LINES = 5;
    private static final int TRACE_ENDS = 2;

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

        lines.add(firstLinePrefix + field("Expression", TextLayout.fit(expression, VALUE_WIDTH)));
        addWrapped(prefix, "Expected", expected, lines);
        addWrapped(prefix, "Actual", actual, lines);

        if (hint != null) {
            addWrapped(prefix, "Hint", hint, lines);
        }

        lines.add(prefix + field("Cause trace", TextLayout.fitTrace(trace, TRACE_SEPARATOR, VALUE_WIDTH, TRACE_ENDS)));

        return lines;
    }

    // Continuation lines (and the caption, if the value was truncated) start
    // under the value, rather than under the key
    private static void addWrapped(
            final String prefix, final String key, final String value,
            final List<String> lines
    ) {

        final TextLayout.Wrapped wrapped = TextLayout.wrap(value, VALUE_WIDTH, MAX_VALUE_LINES);
        final String continuation = prefix + " ".repeat(field(key, "").length());

        lines.add(prefix + field(key, wrapped.lines().getFirst()));

        for (final String line : wrapped.lines().subList(1, wrapped.lines().size())) {
            lines.add(continuation + line);
        }

        if (wrapped.isTruncated()) {
            lines.add(continuation + TextLayout.caption(
                    TextLayout.count(wrapped.hiddenCharacters(), "character", "characters")
            ));
        }
    }

    private static String field(final String key, final String value) {
        return String.format(FIELD_FORMAT, key, value);
    }
}
