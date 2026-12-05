package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * A layout element that formats the root cause of an
 * {@link EvaluationFormatter}.
 *
 * @param expression
 *         The expression that represents the root cause.
 * @param expected
 *         The expected value.
 * @param actual
 *         The actual value.
 * @param hint
 *         The hint corresponding to the evaluation.
 * @param trace
 *         The list of names representing the elements of the trace.
 *
 * @author Justin Albano
 */
record RootCause(
        String expression,
        String expected,
        String actual,
        @Nullable String hint,
        List<String> trace
) {

    private static final String FIELD_FORMAT = "%-11s : %s";
    private static final String TRACE_SEPARATOR = " -> ";

    /**
     * Creates a new root cause formatting element.
     *
     * @param expression
     *         The expression that represents the root cause.
     * @param expected
     *         The expected value.
     * @param actual
     *         The actual value.
     * @param hint
     *         The hint corresponding to the evaluation.
     * @param trace
     *         The list of names representing the elements of the trace.
     *
     * @throws NullPointerException
     *         The expression, expected value, or actual value is {@code null}.
     */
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

        lines.add(firstLinePrefix + field("Expression", TextLayout.fit(expression, FormatLimits.VALUE_COLUMN_WIDTH)));
        addWrapped(prefix, "Expected", expected, lines);
        addWrapped(prefix, "Actual", actual, lines);

        if (hint != null) {
            addWrapped(prefix, "Hint", hint, lines);
        }

        lines.add(prefix + field("Cause trace", TextLayout.fitTrace(trace, TRACE_SEPARATOR, FormatLimits.VALUE_COLUMN_WIDTH, FormatLimits.CAUSE_TRACE_ENDS)));

        return lines;
    }

    // Continuation lines (and the caption, if the value was truncated) start
    // under the value, rather than under the key
    private static void addWrapped(
            final String prefix, final String key, final String value,
            final List<String> lines
    ) {

        final TextLayout.Wrapped wrapped = TextLayout.wrap(value, FormatLimits.VALUE_COLUMN_WIDTH, FormatLimits.MAX_VALUE_LINES);
        final String continuation = prefix + " ".repeat(field(key, "").length());

        lines.add(prefix + field(key, wrapped.lines().getFirst()));

        for (final String line : wrapped.lines().subList(1, wrapped.lines().size())) {
            lines.add(continuation + line);
        }

        if (wrapped.isTruncated()) {

            final String caption = TextLayout.caption(wrapped.hiddenCharacters(), "character", "characters");

            lines.add(continuation + caption);
        }
    }

    private static String field(final String key, final String value) {
        return String.format(FIELD_FORMAT, key, value);
    }
}
