package io.github.libzeal.zeal.logic.format.text;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.DirectCause;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.logic.format.DisplayNames;
import io.github.libzeal.zeal.logic.format.text.TextConfiguration.TreeConfiguration;
import io.github.libzeal.zeal.logic.format.text.Tree.Collapsed;
import io.github.libzeal.zeal.logic.format.text.Tree.Completed;
import io.github.libzeal.zeal.logic.format.text.Tree.Deciding;
import io.github.libzeal.zeal.logic.format.text.Tree.Elided;
import io.github.libzeal.zeal.logic.format.text.Tree.Entry;
import io.github.libzeal.zeal.logic.format.text.Tree.RootCause;
import io.github.libzeal.zeal.logic.format.text.Tree.Skipped;

import java.util.*;

/**
 * Planning utility that decides which evaluations in a tree are shown. Marked
 * evaluations (root causes, the evaluations that decided a passing result, and
 * the path to them) are always shown. Every other evaluation is shown only if
 * it fits within the budgets: the number of children shown per parent, the
 * total number of lines, and the depth below which only marked evaluations are
 * expanded. Each run of collapsed siblings is replaced by a single line
 * counting them.
 * <p>
 * The tree is never walked below its maximum depth. A path to a root cause that
 * goes deeper has its middle left out, replaced by a single line counting the
 * levels left out, followed by the root cause itself.
 * <p>
 * This class is stateless and designed to be reused if desired.
 *
 * @author Justin Albano
 */
final class TreePlanner {

    /**
     * Plans the entries of a tree of the supplied evaluation. The evaluations
     * along the supplied traces are marked, and so always shown, and the root
     * cause of each trace has its own type of entry (see {@link RootCause} and
     * {@link Deciding}).
     *
     * @param root
     *         The evaluation at the root of the tree.
     * @param traces
     *         The cause traces of the supplied evaluation.
     * @param configuration
     *         The configuration of the tree.
     *
     * @return The entries of the tree, in the order in which they are
     * displayed.
     */
    List<Entry> plan(
            final Evaluation root,
            final List<Cause.Trace> traces,
            final TreeConfiguration configuration
    ) {

        final Context context = new Context(configuration, traces, root.isTrue());

        mark(context, root, traces);
        addEvaluation(context, root, root.name(), 0, true);

        return context.entries;
    }

    private static void mark(
            final Context context,
            final Evaluation root,
            final List<Cause.Trace> traces
    ) {

        for (int i = 0; i < traces.size(); i++) {

            final Cause.Trace trace = traces.get(i);
            final Evaluation rootCause = trace.rootCause();

            context.marked.addAll(trace.evaluations());

            // The root is never labeled, since its result is already shown on
            // its own line and, when it fails, it is explained under the root
            // cause heading
            if (rootCause != root) {
                context.rootCauseNumbers.putIfAbsent(rootCause, i + 1);
            }
        }
    }

    private static Entry completed(
            final Context context,
            final Evaluation evaluation,
            final Description name,
            final int depth,
            final boolean isRelated
    ) {

        final Integer number = context.rootCauseNumbers.get(evaluation);

        if (number == null) {
            return new Completed(depth, name, evaluation, isRelated);
        }
        else if (context.isDecided) {
            return new Deciding(depth, name, evaluation);
        }
        else {
            return new RootCause(depth, name, evaluation, number, context.traces.size());
        }
    }

    private static void addEvaluation(
            final Context context,
            final Evaluation evaluation,
            final Description name,
            final int depth,
            final boolean isRelated
    ) {

        context.add(completed(context, evaluation, name, depth, isRelated));

        if (evaluation instanceof final CompoundEvaluation compound) {
            if (depth < context.configuration.maximumDepth()) {
                addChildren(context, compound, depth, isRelated);
            }
            else {
                addBelowMaximumDepth(context, compound, depth);
            }
        }
    }

    /**
     * Adds what is below a compound evaluation at the maximum depth, without
     * walking any deeper. Each root cause below the compound is shown at its
     * own depth, preceded by a count of the levels left out between the
     * compound and the root cause, so that root causes are never hidden. If no
     * root cause is below the compound, its children are only counted.
     */
    private static void addBelowMaximumDepth(
            final Context context,
            final CompoundEvaluation compound,
            final int depth
    ) {

        final Set<Evaluation> shown = Collections.newSetFromMap(new IdentityHashMap<>());

        for (final Cause.Trace trace : context.traces) {

            final int index = indexOf(trace.evaluations(), compound);
            final Evaluation rootCause = trace.rootCause();

            if (index < 0 || rootCause == compound || !shown.add(rootCause)) {
                continue;
            }

            final List<Evaluation> elided = trace.evaluations().subList(index + 1, trace.evaluations().size() - 1);

            if (!elided.isEmpty()) {
                context.add(new Elided(depth + 1, elided));
            }

            context.add(completed(context, rootCause, rootCause.name(), depth + 1 + elided.size(), true));
        }

        if (shown.isEmpty()) {
            context.addCollapsed(depth + 1, compound.children());
        }
    }

    /**
     * Finds the index of the supplied evaluation by identity, rather than
     * {@code equals()}, for the same reason that the markers are keyed by
     * identity (see {@code Context}).
     *
     * @param evaluations
     *         The evaluations to search.
     * @param evaluation
     *         The evaluation to find.
     *
     * @return The index of the evaluation, or {@code -1} if it is not found.
     */
    private static int indexOf(final List<Evaluation> evaluations, final Evaluation evaluation) {

        for (int i = 0; i < evaluations.size(); i++) {
            if (evaluations.get(i) == evaluation) {
                return i;
            }
        }

        return -1;
    }

    private static void addChildren(
            final Context context,
            final CompoundEvaluation compound,
            final int depth,
            final boolean isRelated
    ) {

        final Set<Evaluation> contributors = isRelated ? contributorsOf(compound) : Set.of();
        final List<SkippableEvaluation> children = compound.children();
        final List<Description> childNames = DisplayNames.ofChildren(compound);
        final boolean expandsUnmarked = context.marked.contains(compound) || depth < context.configuration.maximumExpandedDepth();
        List<SkippableEvaluation> collapsed = new ArrayList<>();
        int shown = 0;

        for (int i = 0; i < children.size(); i++) {

            final SkippableEvaluation child = children.get(i);
            final boolean isMarked = context.isMarked(child);

            if (!isMarked && !context.canShow(expandsUnmarked, shown)) {
                collapsed.add(child);
                continue;
            }

            // Marked children are always shown, so they do not count toward
            // the number of children shown
            if (!isMarked) {
                shown++;
            }

            collapsed = context.addCollapsed(depth + 1, collapsed);

            switch (child) {
                case Evaluated(Evaluation evaluation) ->
                        addEvaluation(context, evaluation, childNames.get(i), depth + 1, contributors.contains(evaluation));
                case SkippableEvaluation.Skipped skipped ->
                        addSkipped(context, skipped, childNames.get(i), depth + 1);
            }
        }

        context.addCollapsed(depth + 1, collapsed);
    }

    // TODO Review generated documentation
    /**
     * Finds the children that contributed to the result of the supplied
     * evaluation. If no child decided the result by itself, all of the
     * evaluated children did so together.
     *
     * @param compound
     *         The evaluation.
     *
     * @return The children, compared by identity.
     */
    private static Set<Evaluation> contributorsOf(final CompoundEvaluation compound) {

        final Set<Evaluation> contributors = Collections.newSetFromMap(new IdentityHashMap<>());

        switch (compound.cause().direct()) {
            case DirectCause.Self() -> {

                // The children caused the result together
                for (final SkippableEvaluation child : compound.children()) {
                    if (child instanceof Evaluated(Evaluation evaluation)) {
                        contributors.add(evaluation);
                    }
                }
            }
            case DirectCause.Delegated(final List<Evaluation> delegates) -> contributors.addAll(delegates);
        }

        return contributors;
    }

    private static void addSkipped(
            final Context context,
            final SkippableEvaluation.Skipped skipped,
            final Description name,
            final int depth
    ) {

        context.add(new Skipped(depth, name, skipped));

        if (skipped instanceof final SkippedCompound compound) {
            addSkippedChildren(context, compound, depth);
        }
    }

    private static void addSkippedChildren(
            final Context context,
            final SkippedCompound skipped,
            final int depth
    ) {

        final List<SkippableEvaluation.Skipped> children = skipped.children();
        final List<Description> childNames = DisplayNames.ofChildren(skipped);
        final boolean expands = depth < context.configuration.maximumExpandedDepth()
                && depth < context.configuration.maximumDepth();
        List<SkippableEvaluation> collapsed = new ArrayList<>();
        int shown = 0;

        for (int i = 0; i < children.size(); i++) {
            if (context.canShow(expands, shown)) {
                collapsed = context.addCollapsed(depth + 1, collapsed);
                shown++;
                addSkipped(context, children.get(i), childNames.get(i), depth + 1);
            }
            else {
                collapsed.add(children.get(i));
            }
        }

        context.addCollapsed(depth + 1, collapsed);
    }

    /**
     * The state of a single plan, created for each call to
     * {@link #plan(Evaluation, List, TreeConfiguration)}, so that a planner
     * holds no state of its own and can be reused.
     */
    private static final class Context {

        // The markers and marked evaluations are keyed by identity rather than
        // according to equals(), which might match for Evaluations with the
        // same field values, like two Tautologies. This is critical when
        // marking the exact instance that is a root cause, since the
        // comparison is done by identity, not by field comparisons.
        //
        // Identity also reduces lookup to O(1) rather than O(n) for a List. A
        // HashMap is not used because it relies on equals() and hashCode() to
        // compare, requiring a CompoundEvaluation to hash its entire tree.
        private final Map<Evaluation, Integer> rootCauseNumbers = new IdentityHashMap<>();
        private final Set<Evaluation> marked = Collections.newSetFromMap(new IdentityHashMap<>());
        private final List<Entry> entries = new ArrayList<>();
        private final TreeConfiguration configuration;
        private final List<Cause.Trace> traces;
        private final boolean isDecided;
        private int remainingLines;

        private Context(
                final TreeConfiguration configuration,
                final List<Cause.Trace> traces,
                final boolean isDecided
        ) {
            this.configuration = configuration;
            this.traces = traces;
            this.isDecided = isDecided;
            this.remainingLines = configuration.maximumLines();
        }

        private boolean isMarked(final SkippableEvaluation child) {
            return child instanceof Evaluated(
                    Evaluation evaluation
            ) && marked.contains(evaluation);
        }

        private boolean canShow(final boolean expands, final int shownSiblings) {
            return expands && shownSiblings < configuration.maximumChildren() && remainingLines > 0;
        }

        private void add(final Entry entry) {
            entries.add(entry);
            remainingLines--;
        }

        /**
         * Ends a run of collapsed siblings, adding it as a single entry if it
         * collapsed any, and starts a new, empty run.
         *
         * @param depth
         *         The depth of the collapsed siblings.
         * @param collapsed
         *         The run of collapsed siblings to end.
         *
         * @return A new, empty run.
         */
        private List<SkippableEvaluation> addCollapsed(final int depth, final List<SkippableEvaluation> collapsed) {

            if (collapsed.isEmpty()) {
                return collapsed;
            }

            add(new Collapsed(depth, collapsed));

            return new ArrayList<>();
        }
    }
}
