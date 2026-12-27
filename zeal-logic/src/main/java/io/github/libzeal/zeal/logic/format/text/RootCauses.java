package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.evaluation.Cause.Trace;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.RootCausesConfiguration;
import io.github.libzeal.zeal.logic.format.text.layout.Block;
import io.github.libzeal.zeal.logic.format.text.layout.Blocks;
import io.github.libzeal.zeal.logic.format.text.layout.Divider;
import io.github.libzeal.zeal.logic.format.text.layout.Line;
import io.github.libzeal.zeal.logic.format.text.layout.Lines;
import io.github.libzeal.zeal.logic.format.text.layout.Role;
import io.github.libzeal.zeal.logic.format.text.layout.Run;
import io.github.libzeal.zeal.logic.format.text.layout.Section;
import io.github.libzeal.zeal.logic.format.text.layout.Space;
import io.github.libzeal.zeal.logic.format.text.layout.Table;
import io.github.libzeal.zeal.logic.util.Truncation;

import java.util.List;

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

    // TODO - Updated documentation: Corrected the wording
    /**
     * Obtains the total number of root causes. This number is higher than the
     * number of root causes in {@link #listed()} if some are not listed.
     *
     * @return The total number of root causes.
     */
    int total() {
        return total;
    }

    @Override
    public Lines render(final Space space) {
        return section().render(space);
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
}
