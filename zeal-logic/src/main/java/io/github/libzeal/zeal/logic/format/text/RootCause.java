package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.format.DisplayNames;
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
    private final Description expected;
    private final Description actual;
    private final @Nullable String hint;
    private final List<String> trace;

    private RootCause(
            final String expression,
            final Description expected,
            final Description actual,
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

        final Description expected = trace.isNegated() ?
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
    Description expected() {
        return expected;
    }

    /**
     * Obtains the actual value of the root cause.
     *
     * @return The actual value of the root cause.
     */
    Description actual() {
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
        final String joinedTrace = TextLayout.joinTrace(
                trace,
                TRACE_SEPARATOR,
                TextLimits.VALUE_COLUMN_WIDTH,
                TextLimits.MAX_TRACE_NAMES,
                TextLimits.CAUSE_TRACE_ENDS
        );

        lines.addAll(wrap(firstLinePrefix, "Expression", expression, TextLimits.MAX_VALUE_LINES));
        lines.addAll(wrap(prefix, "Expected", expected));
        lines.addAll(wrap(prefix, "Actual", actual));

        if (hint != null) {
            lines.addAll(wrap(prefix, "Hint", hint, TextLimits.MAX_VALUE_LINES));
        }

        // The trace is never cut short, since its names are already fitted and
        // its middle is left out if it is long
        lines.addAll(wrap(prefix, "Cause trace", joinedTrace, Integer.MAX_VALUE));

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
    // TODO Review generated documentation
    /**
     * Wraps a described value under the supplied key. Any characters left out
     * of the value when it was captured are counted along with the characters
     * left out when it is wrapped, so that a single caption reports everything
     * that is not shown.
     *
     * @param prefix
     *         The prefix that precedes the key.
     * @param key
     *         The key of the field, such as {@code Expected}.
     * @param value
     *         The described value.
     *
     * @return The wrapped lines of the field.
     */
    private static List<String> wrap(final String prefix, final String key, final Description value) {
        return switch (value) {
            case Description.Text text -> {

                final TextLayout.Wrapped wrapped = TextLayout.wrap(
                        text.text(),
                        TextLimits.VALUE_COLUMN_WIDTH,
                        TextLimits.MAX_VALUE_LINES
                );
                final TextLayout.Wrapped withOmitted = new TextLayout.Wrapped(
                        wrapped.lines(),
                        wrapped.hiddenCharacters() + text.omitted()
                );

                yield withOmitted.linesWithLead(prefix + field(key, ""));
            }
        };
    }

    private static List<String> wrap(
            final String prefix, final String key, final String value, final int maxLines
    ) {
        return TextLayout.wrap(value, TextLimits.VALUE_COLUMN_WIDTH, maxLines)
                .linesWithLead(prefix + field(key, ""));
    }
}
