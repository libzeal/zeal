package io.github.libzeal.zeal.report.formatter.text.layout;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.report.formatter.text.block.Block;
import io.github.libzeal.zeal.report.formatter.text.block.Blocks;
import io.github.libzeal.zeal.report.formatter.text.block.Lines;
import io.github.libzeal.zeal.report.formatter.text.layout.DetailedLayout.TreeConfiguration;
import io.github.libzeal.zeal.report.tree.TreeEntry;
import io.github.libzeal.zeal.report.tree.TreeEntry.*;
import io.github.libzeal.zeal.report.tree.TreeEntry.RootCause;
import io.github.libzeal.zeal.report.tree.TreePlanner;

import java.util.ArrayList;
import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * Displays an evaluation as a tree, with one line for each evaluation that is
 * shown. The tree decides which evaluations are shown: root causes (or the
 * evaluations that decided a passing result) and the path to them are shown
 * first, up to a maximum number of root causes, while the rest are shown only
 * within the other limits of its configuration. The evaluations that are not
 * shown are counted. How each line looks is decided by the {@link TreeStyle} of
 * the configuration.
 * <p>
 * For example, with the {@link DefaultTreeStyle}:
 * <pre>{@code
 * Tree.of(evaluation, DetailedLayout.defaults().tree())
 *         .render(Space.of(120));
 * }</pre>
 * This creates:
 * <pre>{@code
 * [F] AND (2ms)
 *     [T] isMember[Frodo] (1ms)
 *         (+8 more: 8 passed)
 *     [F] isMember[Gollum] (1ms)  <-- Root cause
 * }</pre>
 *
 * @author Justin Albano
 */
public final class Tree {

    private static final TreePlanner PLANNER = new TreePlanner();

    private Tree() {
    }

    /**
     * Creates a tree of the supplied evaluation.
     *
     * @param evaluation
     *         The evaluation at the root of the tree.
     * @param configuration
     *         The configuration of the tree, which decides which evaluations
     *         are shown and how they look.
     *
     * @return A tree of the supplied evaluation.
     *
     * @throws NullPointerException
     *         The supplied evaluation or configuration is {@code null}.
     */
    public static Block of(final Evaluation evaluation, final TreeConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        return of(PLANNER.plan(evaluation, evaluation.cause().traces(), configuration.limits()), configuration.style());
    }

    /**
     * Creates a tree of the supplied entries.
     *
     * @param entries
     *         The entries of the tree, in the order in which they are
     *         displayed.
     * @param style
     *         The style of the tree.
     *
     * @return A tree of the supplied entries.
     */
    static Block of(final List<TreeEntry> entries, final TreeStyle style) {

        final Blocks.Stacked lines = Blocks.stacked();
        final List<Lines> indents = new ArrayList<>();

        for (final TreeEntry entry : entries) {
            lines.add(Blocks.beside(indent(style, entry.depth(), indents), content(entry, style)));
        }

        return lines;
    }

    /**
     * Obtains the indentation of the supplied depth. The indentation of each
     * depth is obtained from the style once, and kept in the supplied list for
     * the other entries at the same depth.
     *
     * @param style
     *         The style that creates the indentation.
     * @param depth
     *         The depth.
     * @param indents
     *         The indentation of each depth obtained so far.
     *
     * @return The indentation of the depth.
     */
    private static Lines indent(
            final TreeStyle style,
            final int depth,
            final List<Lines> indents
    ) {
        while (indents.size() <= depth) {
            indents.add(null);
        }

        Lines indent = indents.get(depth);

        if (indent == null) {
            indent = Lines.of(style.indent(depth));
            indents.set(depth, indent);
        }

        return indent;
    }

    /**
     * Creates the content of the supplied entry, without its indentation.
     *
     * @param entry
     *         The entry.
     * @param style
     *         The style of the tree.
     *
     * @return The content of the entry.
     */
    private static Block content(final TreeEntry entry, final TreeStyle style) {
        return switch (entry) {
            case Completed(
                    int ignored, Description name, Evaluation evaluation,
                    boolean isContributor
            ) ->
                    isContributor ? style.evaluation(name, evaluation) : style.noncontributor(name, evaluation);
            case Deciding(
                    int ignored, Description name, Evaluation evaluation
            ) -> style.decidingEvaluation(name, evaluation);
            case RootCause(
                    int ignored, Description name, Evaluation evaluation,
                    int number, int total
            ) -> style.rootCause(name, evaluation, number, total);
            case Skipped(
                    int ignored, Description name,
                    SkippableEvaluation.Skipped skipped
            ) -> style.skipped(name, skipped);
            case Collapsed(
                    int ignored, List<SkippableEvaluation> evaluations
            ) -> style.collapsed(evaluations);
            case Elided(int ignored, List<Evaluation> evaluations) ->
                    style.elided(evaluations);
        };
    }
}
