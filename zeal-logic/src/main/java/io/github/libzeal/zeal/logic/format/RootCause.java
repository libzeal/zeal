package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * A layout element that formats a single root cause of an evaluation. A root
 * cause holds the values that are displayed for it: the display name of the
 * expression that is the root cause, its expected and actual values, its
 * optional hint, and the display names along the name of the trace components.
 *
 * @author Justin Albano
 */
final class RootCause {

    private static final String FIELD_FORMAT = "%-11s : %s";
    private static final String TRACE_SEPARATOR = " -> ";

    private final String expression;
    private final String expected;
    private final String actual;
    private final @Nullable String hint;
    private final List<String> trace;

    private RootCause(
            final String expression,
            final String expected,
            final String actual,
            final @Nullable String hint,
            final List<String> trace
    ) {
        this.expression = requireNonNull(expression);
        this.expected = requireNonNull(expected);
        this.actual = requireNonNull(actual);
        this.hint = hint;
        this.trace = List.copyOf(trace);
    }

    /**
     * Creates a root cause from the root cause of the supplied trace (see
     * {@link Cause.Trace#rootCause()}). If the trace is negated, the negated
     * expected value and hint of the root cause are used.
     *
     * @param trace
     *         The trace that the root cause is derived from.
     *
     * @return A root cause reflecting the root cause of the supplied trace.
     *
     * @throws NullPointerException
     *         The supplied trace is {@code null}, or the expression name,
     *         expected, or actual values of the root cause of the supplied
     *         trace are {@code null}.
     * @see Trace#rootCause()
     * @see Trace#isNegated()
     */
    static RootCause of(final Cause.Trace trace) {

        final Rationale rationale = trace.rootCause().rationale();
        final List<String> traceNames = DisplayNames.ofTrace(trace);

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

    /**
     * Obtains the display name of the expression that is the root cause.
     *
     * @return The display name of the expression that is the root cause.
     */
    String expression() {
        return expression;
    }

    /**
     * Obtains the expected value of the root cause.
     *
     * @return The expected value of the root cause.
     */
    String expected() {
        return expected;
    }

    /**
     * Obtains the actual value of the root cause.
     *
     * @return The actual value of the root cause.
     */
    String actual() {
        return actual;
    }

    /**
     * Obtains the hint of the root cause.
     *
     * @return An {@link Optional} populated with the hint if it exists; an
     * empty {@link Optional} otherwise.
     */
    Optional<String> hint() {
        return Optional.ofNullable(hint);
    }

    /**
     * Obtains the textual lines of the root cause.
     *
     * @param firstLinePrefix
     *         The prefix that should be prepended to the first line. This
     *         allows for indentation or numbering to be applied to the first
     *         line of the root cause. For example, if the root cause is
     *         numbered as 2, this argument can be {@code "2. "}.
     * @param prefix
     *         The prefix applied to the remaining lines of the root cause (the
     *         second line and all further lines). This argument can be used to
     *         ensure proper alignment with the first line prefix and
     *         indentation if the root cause is displayed within a nested
     *         structure.
     *
     * @return The textual lines corresponding to the root cause.
     */
    List<String> lines(final String firstLinePrefix, final String prefix) {

        final List<String> lines = new ArrayList<>();
        final String fittedExpression = TextLayout.fit(expression, FormatLimits.VALUE_COLUMN_WIDTH);
        final String fittedTrace = TextLayout.fitTrace(
                trace,
                TRACE_SEPARATOR,
                FormatLimits.VALUE_COLUMN_WIDTH,
                FormatLimits.CAUSE_TRACE_ENDS
        );

        lines.add(firstLinePrefix + field("Expression", fittedExpression));
        lines.addAll(wrap(prefix, "Expected", expected));
        lines.addAll(wrap(prefix, "Actual", actual));

        if (hint != null) {
            lines.addAll(wrap(prefix, "Hint", hint));
        }

        lines.add(prefix + field("Cause trace", fittedTrace));

        return lines;
    }

    private static String field(final String key, final String value) {
        return String.format(FIELD_FORMAT, key, value);
    }

    /**
     * Creates a set of line that represent the wrapped output for each section
     * of a root cause.
     *
     * @param prefix
     *         The prefix to prepend to each line of the output.
     * @param key
     *         The key for each section of the output. For example,
     *         {@code "Expected"}. This key will be prepended to the first line
     *         of the section.
     * @param value
     *         The value, which will be appended to the end of the section and
     *         wrapped if necessary.
     *
     * @return The lines corresponding to the wrapped output.
     */
    private static List<String> wrap(
            final String prefix, final String key, final String value
    ) {
        return TextLayout.wrap(value, FormatLimits.VALUE_COLUMN_WIDTH, FormatLimits.MAX_VALUE_LINES)
                .linesWithLead(prefix + field(key, ""));
    }
}
