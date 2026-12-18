package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.format.DisplayNames;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.RootCausesConfiguration;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.Objects.requireNonNull;

/**
 * A section representing the root causes of an evaluation. This section is
 * composed of the listed root causes and the total number of root causes, since
 * only up to a maximum number of root causes are listed. The root causes that
 * are not listed are counted in a caption.
 *
 * @author Justin Albano
 */
final class RootCauses implements Section {

    private static final String SINGLE_INDENT = "  ";

    private final List<RootCause> listed;
    private final int total;
    private final RootCausesConfiguration configuration;
    private final DiffFormatter diffFormatter;

    private RootCauses(
            final List<RootCause> listed,
            final int total,
            final RootCausesConfiguration configuration,
            final DiffFormatter diffFormatter
    ) {
        this.listed = List.copyOf(listed);
        this.total = total;
        this.configuration = configuration;
        this.diffFormatter = diffFormatter;
    }

    /**
     * Creates a section of root causes based on the supplied traces, with one
     * root cause for each trace. Root causes are truncated after the configured
     * maximum (the {@link #total()} denote the total, untruncated run of root
     * causes).
     *
     * @param traces
     *         The traces whose root causes are desired.
     * @param configuration
     *         The configuration of the root causes section.
     * @param diffFormatter
     *         The formatter of expected and actual values that are a
     *         difference.
     *
     * @return The root causes section corresponding to the supplied traces.
     *
     * @throws NullPointerException
     *         The supplied list of traces is {@code null} or contains a
     *         {@code null} trace.
     */
    static RootCauses of(
            final List<Cause.Trace> traces,
            final RootCausesConfiguration configuration,
            final DiffFormatter diffFormatter
    ) {

        final List<RootCause> listed = traces.stream()
                .limit(configuration.maximumListed())
                .map(RootCause::of)
                .toList();

        return new RootCauses(listed, traces.size(), configuration, diffFormatter);
    }

    /**
     * Obtains the root causes that are listed.
     *
     * @return The root causes that are listed.
     */
    List<RootCause> listed() {
        return listed;
    }

    /**
     * Obtains the total number of root causes. This number may be higher than
     * the listed root causes in {@link #listed()} if root causes were
     * truncated. listed.
     *
     * @return The total number of root causes.
     */
    int total() {
        return total;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A single root cause is shown under a "Root Cause:" heading without a
     * number. Multiple root causes are shown under a "Root Causes (N):"
     * heading, numbered, followed by a caption counting any root causes that
     * are not listed.
     */
    @Override
    public List<String> lines() {

        final List<String> lines = new ArrayList<>();

        if (total == 1) {
            // A single root cause is not numbered
            lines.add("Root Cause:");
            lines.addAll(listed.getFirst().lines(configuration, diffFormatter, SINGLE_INDENT, SINGLE_INDENT));
        }
        else {
            lines.addAll(numbered());
        }

        return lines;
    }

    private List<String> numbered() {

        // The numbers are padded to the width of the largest listed number so
        // that the fields of every root cause line up
        final int numberWidth = String.valueOf(listed.size()).length() + ". ".length();
        final String indent = " ".repeat(numberWidth);
        final String numberFormat = "%-" + numberWidth + "s";
        final List<String> lines = new ArrayList<>();

        lines.add("Root Causes (" + total + "):");

        for (int i = 0; i < listed.size(); i++) {

            final String number = String.format(numberFormat, (i + 1) + ".");

            lines.addAll(listed.get(i).lines(configuration, diffFormatter, number, indent));
        }

        if (total > listed.size()) {

            final String caption = TextLayout.caption(
                    total - listed.size(),
                    "more root cause",
                    "more root causes"
            );

            lines.add(caption);
        }

        return lines;
    }

    /**
     * A layout element that formats a single root cause of an evaluation. A
     * root cause holds the values that are displayed for it: the display name
     * of the expression that is the root cause, its expected and actual values,
     * its optional hint, and the display names along the name of the trace
     * components.
     *
     * @author Justin Albano
     */
    static final class RootCause {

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
         * {@link Cause.Trace#rootCause()}). If the trace is negated, the
         * negated expected value and hint of the root cause are used.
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
        static RootCause of(final Trace trace) {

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
         * @param configuration
         *         The configuration of the root causes section.
         * @param diffFormatter
         *         The formatter of the expected and actual values when they are
         *         a difference.
         * @param firstLinePrefix
         *         The prefix that should be prepended to the first line. This
         *         allows for indentation or numbering to be applied to the
         *         first line of the root cause. For example, if the root cause
         *         is numbered as 2, this argument can be {@code "2. "}.
         * @param prefix
         *         The prefix applied to the remaining lines of the root cause
         *         (the second line and all further lines). This argument can be
         *         used to ensure proper alignment with the first line prefix
         *         and indentation if the root cause is displayed within a
         *         nested structure.
         *
         * @return The textual lines corresponding to the root cause.
         */
        List<String> lines(
                final RootCausesConfiguration configuration,
                final DiffFormatter diffFormatter,
                final String firstLinePrefix,
                final String prefix
        ) {

            final List<String> lines = new ArrayList<>();
            final String joinedTrace = TextLayout.joinTrace(
                    trace,
                    TRACE_SEPARATOR,
                    configuration.maximumValueWidth(),
                    configuration.maximumTraceNames(),
                    configuration.traceNamesPerEnd()
            );

            lines.addAll(wrap(configuration, firstLinePrefix, "Expression", expression, configuration.maximumValueLines()));
            lines.addAll(values(configuration, diffFormatter, prefix));

            if (hint != null) {
                lines.addAll(wrap(configuration, prefix, "Hint", hint, configuration.maximumValueLines()));
            }

            // The trace is never cut short, since its names are already fitted and
            // its middle is left out if it is long
            lines.addAll(wrap(configuration, prefix, "Cause trace", joinedTrace, Integer.MAX_VALUE));

            return lines;
        }

        /**
         * Obtains the lines of the expected and actual values. Values that are
         * a pair of differences with changes are formatted together by the
         * supplied formatter; any other values are wrapped separately.
         */
        private List<String> values(
                final RootCausesConfiguration configuration,
                final DiffFormatter diffFormatter,
                final String prefix
        ) {

            if (expected instanceof Description.Diff expectedDiff
                    && actual instanceof Description.Diff actualDiff
                    && Description.Diff.isPair(expectedDiff, actualDiff)
                    && (expectedDiff.hasChanges() || actualDiff.hasChanges())) {

                return diffLines(
                        diffFormatter.format(
                                expectedDiff,
                                actualDiff,
                                configuration.maximumValueWidth(),
                                configuration.maximumValueLines()
                        ), prefix
                );
            }

            final List<String> lines = new ArrayList<>();

            lines.addAll(wrap(configuration, prefix, "Expected", expected));
            lines.addAll(wrap(configuration, prefix, "Actual", actual));

            return lines;
        }

        /**
         * Adds the field labels to the supplied lines of a diff: the first
         * expected line is labeled {@code Expected}, the first actual line is
         * labeled {@code Actual}, and every other line is indented under the
         * values.
         */
        private static List<String> diffLines(final List<DiffLine> diffLines, final String prefix) {

            final String expectedLead = prefix + field("Expected");
            final String actualLead = prefix + field("Actual");
            final String indent = " ".repeat(expectedLead.length());
            final List<String> lines = new ArrayList<>();
            boolean isExpectedLabeled = false;
            boolean isActualLabeled = false;

            for (final DiffLine line : diffLines) {

                final String lead;

                if (line instanceof DiffLine.Expected && !isExpectedLabeled) {
                    lead = expectedLead;
                    isExpectedLabeled = true;
                }
                else if (line instanceof DiffLine.Actual && !isActualLabeled) {
                    lead = actualLead;
                    isActualLabeled = true;
                }
                else {
                    lead = indent;
                }

                lines.add(lead + line.text());
            }

            return lines;
        }

        private static String field(final String key) {
            return String.format(FIELD_FORMAT, key, "");
        }

        /**
         * Wraps a described value under the supplied key. Any characters left
         * out of the value when it was captured are counted along with the
         * characters left out when it is wrapped, so that a single caption
         * reports everything that is not shown.
         *
         * @param configuration
         *         The configuration of the root causes section.
         * @param prefix
         *         The prefix that precedes the key.
         * @param key
         *         The key of the field, such as {@code Expected}.
         * @param value
         *         The described value.
         *
         * @return The wrapped lines of the field.
         */
        private static List<String> wrap(
                final RootCausesConfiguration configuration,
                final String prefix,
                final String key,
                final Description value
        ) {
            return switch (value) {
                case Description.Text text -> {

                    final TextLayout.Wrapped wrapped = TextLayout.wrap(
                            text.text(),
                            configuration.maximumValueWidth(),
                            configuration.maximumValueLines()
                    );
                    final TextLayout.Wrapped withOmitted = new TextLayout.Wrapped(
                            wrapped.lines(),
                            wrapped.hiddenCharacters() + text.omitted()
                    );

                    yield withOmitted.linesWithLead(prefix + field(key));
                }
                case Description.Sequence sequence -> wrapItems(
                        configuration,
                        prefix,
                        key,
                        sequence.elements().stream().map(Description::text).toList(),
                        "[",
                        "]",
                        sequence.omitted()
                );
                case Description.Map map -> wrapItems(
                        configuration,
                        prefix,
                        key,
                        map.entries().stream().map(Description.Map.Entry::text).toList(),
                        "{",
                        "}",
                        map.omitted()
                );
                case Description.Diff diff -> TextLayout.wrap(
                        diff.text(),
                        configuration.maximumValueWidth(),
                        configuration.maximumValueLines()
                ).linesWithLead(prefix + field(key));
            };
        }

        private static List<String> wrapItems(
                final RootCausesConfiguration configuration,
                final String prefix,
                final String key,
                final List<String> items,
                final String open,
                final String close,
                final int omitted
        ) {
            return TextLayout.wrapItems(
                    items,
                    open,
                    close,
                    omitted,
                    configuration.maximumValueWidth(),
                    configuration.maximumValueLines()
            ).linesWithLead(prefix + field(key));
        }

        private static List<String> wrap(
                final RootCausesConfiguration configuration,
                final String prefix,
                final String key,
                final String value,
                final int maxLines
        ) {
            return TextLayout.wrap(value, configuration.maximumValueWidth(), maxLines)
                    .linesWithLead(prefix + field(key));
        }
    }
}
