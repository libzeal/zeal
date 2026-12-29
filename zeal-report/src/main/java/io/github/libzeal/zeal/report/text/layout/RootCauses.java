package io.github.libzeal.zeal.report.text.layout;

import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.text.block.*;
import io.github.libzeal.zeal.report.text.layout.DetailedLayout.RootCausesConfiguration;
import io.github.libzeal.zeal.report.text.theme.Role;
import io.github.libzeal.zeal.report.util.Truncation;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * The section of a report that shows the root causes of an evaluation. Only up
 * to a maximum number of root causes are listed, and the ones that are not
 * listed are counted in a caption.
 *
 * @author Justin Albano
 */
public final class RootCauses {

    private static final int SINGLE_INDENT = 2;

    private RootCauses() {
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
    public static Block of(final Evaluation evaluation, final RootCausesConfiguration configuration) {
        return of(evaluation.cause().traces(), configuration);
    }

    /**
     * Creates a section of root causes based on the supplied traces, with one
     * root cause for each trace. Root causes are left out after the configured
     * maximum root cause count.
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
    static Block of(final List<Cause.Trace> traces, final RootCausesConfiguration configuration) {

        requireNonNull(configuration);

        final int total = traces.size();
        final List<Block> listed = traces.stream()
                .limit(configuration.maximumListed())
                .map(trace -> RootCause.of(trace).block(configuration))
                .toList();

        // A single root cause is indented rather than numbered
        final Section section = total == 1 ?
                Section.of(Blocks.indented(SINGLE_INDENT, listed.getFirst())).heading("Root Cause") :
                Section.of(numbered(listed, total)).heading("Root Causes (" + total + ")");

        return section.spaceAbove(1);
    }

    private static Block numbered(final List<Block> listed, final int total) {

        final Table table = Table.dividedBy(Divider.onlyFirstLine(" "));

        for (int i = 0; i < listed.size(); i++) {
            table.row((i + 1) + ".", listed.get(i));
        }

        final int hidden = total - listed.size();

        return Blocks.stacked()
                .add(table)
                .addIf(
                        hidden > 0, () -> Line.of(
                                Run.text(Truncation.caption(hidden, "more root cause", "more root causes")).as(Role.CAPTION)
                        )
                );
    }
}
