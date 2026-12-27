package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.DisplayNames;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.RootCausesConfiguration;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Blocks;
import io.github.libzeal.zeal.logic.format.text.layout.Divider;
import io.github.libzeal.zeal.logic.format.text.layout.Line;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.format.text.layout.Paragraph;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Run;
import io.github.libzeal.zeal.logic.format.text.layout.Section;
import io.github.libzeal.zeal.logic.format.text.layout.Symbols;
import io.github.libzeal.zeal.logic.format.text.layout.Table;
import io.github.libzeal.zeal.logic.util.Truncation;
import org.jspecify.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import static java.util.Objects.requireNonNull;

/**
 * A section representing the root causes of an evaluation. This section is
 * composed of the listed root causes and the total number of root causes, since
 * only up to a maximum number of root causes are listed. The root causes that
 * are not listed are counted in a caption.
 *
 * @author Justin Albano
 */
public final class RootCauses implements Block {

    private static final int SINGLE_INDENT = 2;
    private static final int NARROWEST_VALUE = 10;

    private final List<RootCause> listed;
    private final int total;
    private final RootCausesConfiguration configuration;

    private RootCauses(
            final List<RootCause> listed,
            final int total,
            final RootCausesConfiguration configuration
    ) {
        this.listed = List.copyOf(listed);
        this.total = total;
        this.configuration = configuration;
    }

    /**
     * Creates a section of the root causes of the supplied evaluation, with one
     * root cause for each of its cause traces (see {@link Cause#traces()}).
     *
     * @param evaluation
     *         The evaluation whose root causes are desired.
     * @param configuration
     *         The configuration of the root causes section.
     *
     * @return The root causes section of the supplied evaluation.
     *
     * @throws NullPointerException
     *         The supplied evaluation or configuration is {@code null}.
     */
    public static RootCauses of(
            final Evaluation evaluation,
            final RootCausesConfiguration configuration
    ) {
        return of(evaluation.cause().traces(), configuration);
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
     *
     * @return The root causes section corresponding to the supplied traces.
     *
     * @throws NullPointerException
     *         The supplied list of traces is {@code null} or contains a
     *         {@code null} trace.
     */
    static RootCauses of(
            final List<Cause.Trace> traces,
            final RootCausesConfiguration configuration
    ) {

        requireNonNull(configuration);

        final List<RootCause> listed = traces.stream()
                .limit(configuration.maximumListed())
                .map(RootCause::of)
                .toList();

        return new RootCauses(listed, traces.size(), configuration);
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

    @Override
    public Lines render(final int width) {
        return section().render(width);
    }

    @Override
    public Block mark(final Symbols symbols) {
        return section().mark(symbols);
    }

    private Section section() {

        // A single root cause is indented rather than numbered
        final Section section = total == 1 ?
                Section.of(single()).heading("Root Cause") :
                Section.of(numbered()).heading("Root Causes (" + total + ")");

        return section.spaceAbove(1);
    }

    private Block single() {

        return Blocks.indented(SINGLE_INDENT, listed.getFirst().block(configuration));
    }

    private Block numbered() {

        final Table table = Table.dividedBy(Divider.onlyFirstLine(" "));

        for (int i = 0; i < listed.size(); i++) {
            table.row((i + 1) + ".", listed.get(i).block(configuration));
        }

        final int hidden = total - listed.size();

        return Blocks.stacked()
                .add(table)
                .addIf(hidden > 0, () -> Line.of(
                        Run.text(Truncation.caption(hidden, "more root cause", "more root causes")).as(Role.CAPTION)
                ));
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

        private static final String DIVIDER_TEXT = " : ";
        private static final Divider DIVIDER = Divider.onlyFirstLine(DIVIDER_TEXT).as(Role.LABEL);
        private static final String TRACE_LABEL = "Cause trace";

        /**
         * The width of everything but the values. The label of the cause trace
         * is the widest label and is always shown.
         */
        private static final int LABEL_WIDTH = TRACE_LABEL.length() + DIVIDER_TEXT.length();
        private static final Run TRACE_SEPARATOR = Run.separator(" -> ");

        private final Description expression;
        private final Description expected;
        private final Description actual;
        private final @Nullable Description hint;
        private final List<Description> trace;

        private RootCause(
                final Description expression,
                final Description expected,
                final Description actual,
                final @Nullable Description hint,
                final List<Description> trace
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

            final List<Description> traceNames = DisplayNames.ofTrace(trace);

            return new RootCause(
                    traceNames.getLast(),
                    trace.expected(),
                    trace.actual(),
                    trace.hint().orElse(null),
                    traceNames
            );
        }

        /**
         * Obtains the display name of the expression that is the root cause.
         *
         * @return The display name of the expression that is the root cause.
         */
        Description expression() {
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
        Optional<Description> hint() {
            return Optional.ofNullable(hint);
        }

        /**
         * Creates a block that shows this root cause as a table of labels and
         * values.
         *
         * @param configuration
         *         The configuration of the root causes section.
         *
         * @return The block.
         */
        Block block(
                final RootCausesConfiguration configuration
        ) {

            final int valueWidth = Math.clamp(configuration.maximumValueWidth(), NARROWEST_VALUE, Block.MAXIMUM_WIDTH);

            return Blocks.bounded(
                    LABEL_WIDTH + NARROWEST_VALUE,
                    LABEL_WIDTH + valueWidth,
                    table(configuration, valueWidth)
            );
        }

        private Table table(
                final RootCausesConfiguration configuration,
                final int valueWidth
        ) {

            final int maximumLines = configuration.maximumValueLines();
            final Table table = Table.dividedBy(DIVIDER)
                    .row(row("Expression", DescribedValue.of(expression).as(Role.DECISIVE).maximumLines(maximumLines)));

            // A diff is only formatted as such if both of its sides are shown
            // and there is something to point out
            if (expected instanceof final Description.Diff expectedDiff
                    && actual instanceof final Description.Diff actualDiff
                    && Description.Diff.isPair(expectedDiff, actualDiff)
                    && (expectedDiff.hasChanges() || actualDiff.hasChanges())) {

                addDiff(table, configuration.diffFormatter().format(expectedDiff, actualDiff, valueWidth, maximumLines));
            }
            else {
                table.row(row("Expected", DescribedValue.of(expected).maximumLines(maximumLines)));
                table.row(row("Actual", DescribedValue.of(actual).maximumLines(maximumLines)));
            }

            if (hint != null) {
                table.row(row("Hint", DescribedValue.of(hint).maximumLines(maximumLines)));
            }

            // The trace is never cut short, since its names are already fitted
            // and its middle is left out if it is long
            return table.row(row(TRACE_LABEL, trace(configuration)));
        }

        private Paragraph trace(final RootCausesConfiguration configuration) {

            // Only abnormally long names are cut
            final Function<Description, Run> toRun = name -> Run.shortened(name.text());
            final Run rootCause = Run.shortened(trace.getLast().text()).as(Role.DECISIVE);

            final Paragraph.Builder names = Paragraph.builder();
            int start = 0;

            // The start of a long trace (where the evaluation began) and its
            // end (the root cause) are kept, and the names between them are
            // counted
            if (trace.size() > configuration.maximumTraceNames()) {

                final int perEnd = configuration.traceNamesPerEnd();

                start = trace.size() - perEnd;

                names.addAll(trace.subList(0, perEnd), toRun, TRACE_SEPARATOR)
                        .add(TRACE_SEPARATOR)
                        .add(Run.text(Truncation.ELLIPSIS + " " + Truncation.caption(start - perEnd)).as(Role.CAPTION))
                        .add(TRACE_SEPARATOR);
            }

            final List<Description> parents = trace.subList(start, trace.size() - 1);

            if (!parents.isEmpty()) {
                names.addAll(parents, toRun, TRACE_SEPARATOR).add(TRACE_SEPARATOR);
            }

            return names.add(rootCause).build();
        }

        private static Table.Row row(final String label, final Block value) {
            return Table.Row.of(Line.of(Run.text(label).as(Role.LABEL)), value);
        }

        private static void addDiff(final Table table, final List<DiffPart> parts) {

            final Set<String> labeled = new HashSet<>();

            for (final DiffPart part : parts) {

                final String label = switch (part) {
                    case DiffPart.Expected ignored -> "Expected";
                    case DiffPart.Actual ignored -> "Actual";
                    case DiffPart.Combined ignored -> "Difference";
                    case DiffPart.Changes ignored -> "Changes";
                };

                // Only the first part of each type is labeled
                table.row(labeled.add(label) ?
                        row(label, part.content()) :
                        Table.Row.unlabeled(part.content()));
            }
        }
    }
}
