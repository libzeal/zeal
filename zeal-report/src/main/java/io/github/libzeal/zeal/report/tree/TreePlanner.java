package io.github.libzeal.zeal.report.tree;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.SkippedCompound;
import io.github.libzeal.zeal.report.describe.DisplayNames;
import io.github.libzeal.zeal.report.tree.TreeEntry.*;

import java.util.*;

/**
 * Planning utility that decides which evaluations in a tree are shown. Marked
 * evaluations (root causes, the evaluations that decided a passing result, and
 * the path to them) are always shown. If there are more root causes than the
 * maximum, only the first ones are marked, and the rest are collapsed.
 * <p>
 * Every other evaluation is shown only if it fits within the budgets: the
 * number of children shown per parent, the total number of entries, and the
 * depth below which only marked evaluations are expanded. Each run of collapsed
 * siblings is replaced by a single entry containing them.
 * <p>
 * The tree is never walked below its maximum depth. A path to a root cause that
 * goes deeper has its middle left out, replaced by a single entry containing
 * the levels left out, followed by the root cause itself.
 * <p>
 * This class is stateless and designed to be reused if desired.
 *
 * @author Justin Albano
 */
public final class TreePlanner {

    /**
     * Plans the entries of a tree of the supplied evaluation. The evaluations
     * along the supplied traces are marked, and so always shown, up to the
     * maximum number of root causes. The root cause of each of these traces has
     * its own type of entry (see {@link RootCause} and {@link Deciding}).
     *
     * @param root
     *         The evaluation at the root of the tree.
     * @param traces
     *         The cause traces of the supplied evaluation.
     * @param limits
     *         The limits of the tree.
     *
     * @return The entries of the tree, in the order in which they are
     * displayed.
     */
    public List<TreeEntry> plan(
            final Evaluation root,
            final List<Cause.Trace> traces,
            final TreeLimits limits
    ) {

        final Context context = new Context(limits, traces, root.isTrue());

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

            // The root causes that are not marked are still numbered, so that
            // they can be told apart from other evaluations and collapsed
            if (i < context.limits.maximumRootCauses()) {
                context.marked.addAll(trace.evaluations());
            }

            // The root is never labeled, since its result is already shown on
            // its own line and, when it fails, it is explained under the root
            // cause heading
            if (rootCause != root) {
                context.rootCauseNumbers.putIfAbsent(rootCause, i + 1);
            }
        }
    }

    private static TreeEntry completed(
            final Context context,
            final Evaluation evaluation,
            final Description name,
            final int depth,
            final boolean isContributor
    ) {

        final Integer number = context.rootCauseNumbers.get(evaluation);

        if (number == null) {
            return new Completed(depth, name, evaluation, isContributor);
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
            final boolean isContributor
    ) {

        context.add(completed(context, evaluation, name, depth, isContributor));

        if (evaluation instanceof final CompoundEvaluation compound) {
            if (depth < context.limits.maximumDepth()) {
                addChildren(context, compound, depth, isContributor);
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
     * compound and the root cause. The root causes beyond the maximum are
     * collapsed. If no root cause is shown below the compound, its children are
     * collapsed instead.
     */
    private static void addBelowMaximumDepth(
            final Context context,
            final CompoundEvaluation compound,
            final int depth
    ) {

        final Set<Evaluation> found = Collections.newSetFromMap(new IdentityHashMap<>());
        final List<SkippableEvaluation> hidden = new ArrayList<>();

        for (final Cause.Trace trace : context.traces) {

            final int index = indexOf(trace.evaluations(), compound);
            final Evaluation rootCause = trace.rootCause();

            if (index < 0 || rootCause == compound || !found.add(rootCause)) {
                continue;
            }

            if (!context.marked.contains(rootCause)) {
                hidden.add(new Evaluated(rootCause));
                continue;
            }

            final List<Evaluation> elided = trace.evaluations().subList(index + 1, trace.evaluations().size() - 1);

            if (!elided.isEmpty()) {
                context.add(new Elided(depth + 1, elided));
            }

            final Description name = DisplayNames.ofTrace(trace).getLast();

            context.add(completed(context, rootCause, name, depth + 1 + elided.size(), true));
        }

        final boolean isRootCauseShown = found.size() > hidden.size();

        context.addCollapsed(depth + 1, isRootCauseShown ? hidden : compound.children());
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
            final boolean isContributor
    ) {

        final Set<Evaluation> contributors = Collections.newSetFromMap(new IdentityHashMap<>());
        final boolean expandsUnmarked = context.marked.contains(compound) || depth < context.limits.maximumExpandedDepth();

        if (isContributor) {
            contributors.addAll(compound.contributors());
        }

        addChildren(
                context, compound.children(), DisplayNames.ofChildren(compound), contributors, depth + 1, expandsUnmarked
        );
    }

    /**
     * Adds the supplied children, whether they were evaluated or skipped. Each
     * run of children that are not shown is replaced by a single entry.
     *
     * @param context
     *         The state of the plan.
     * @param children
     *         The children.
     * @param names
     *         The name of each child.
     * @param contributors
     *         The children that contributed to the result, compared by
     *         identity.
     * @param depth
     *         The depth of the children.
     * @param expandsUnmarked
     *         True if children that are not marked are shown when they fit
     *         within the budgets; false if they are always collapsed.
     */
    private static void addChildren(
            final Context context,
            final List<? extends SkippableEvaluation> children,
            final List<Description> names,
            final Set<Evaluation> contributors,
            final int depth,
            final boolean expandsUnmarked
    ) {

        List<SkippableEvaluation> collapsed = new ArrayList<>();
        int shown = 0;

        for (int i = 0; i < children.size(); i++) {

            final SkippableEvaluation child = children.get(i);
            final boolean isMarked = context.isMarked(child);

            if (!isMarked && !context.canShow(child, expandsUnmarked, shown)) {
                collapsed.add(child);
                continue;
            }

            // Marked children are always shown, so they do not count toward
            // the number of children shown
            if (!isMarked) {
                shown++;
            }

            collapsed = context.addCollapsed(depth, collapsed);

            switch (child) {
                case Evaluated(Evaluation evaluation) ->
                        addEvaluation(context, evaluation, names.get(i), depth, contributors.contains(evaluation));
                case SkippableEvaluation.Skipped skipped ->
                        addSkipped(context, skipped, names.get(i), depth);
            }
        }

        context.addCollapsed(depth, collapsed);
    }

    private static void addSkipped(
            final Context context,
            final SkippableEvaluation.Skipped skipped,
            final Description name,
            final int depth
    ) {

        context.add(new Skipped(depth, name, skipped));

        if (skipped instanceof final SkippedCompound compound) {

            final boolean expands = depth < context.limits.maximumExpandedDepth()
                    && depth < context.limits.maximumDepth();

            addChildren(context, compound.children(), DisplayNames.ofChildren(compound), Set.of(), depth + 1, expands);
        }
    }

    /**
     * The state of a single plan, created for each call to
     * {@link #plan(Evaluation, List, TreeLimits)}, so that a planner holds no
     * state of its own and can be reused.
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
        private final List<TreeEntry> entries = new ArrayList<>();
        private final TreeLimits limits;
        private final List<Cause.Trace> traces;
        private final boolean isDecided;
        private int remainingEntries;

        private Context(
                final TreeLimits limits,
                final List<Cause.Trace> traces,
                final boolean isDecided
        ) {
            this.limits = limits;
            this.traces = traces;
            this.isDecided = isDecided;
            this.remainingEntries = limits.maximumEntries();
        }

        private boolean isMarked(final SkippableEvaluation child) {
            return child instanceof Evaluated(
                    Evaluation evaluation
            ) && marked.contains(evaluation);
        }

        private boolean isRootCause(final SkippableEvaluation child) {
            return child instanceof Evaluated(
                    Evaluation evaluation
            ) && rootCauseNumbers.containsKey(evaluation);
        }

        private boolean canShow(final SkippableEvaluation unmarked, final boolean expands, final int shownSiblings) {
            return expands
                    && shownSiblings < limits.maximumChildren()
                    && remainingEntries > 0
                    && !isRootCause(unmarked);
        }

        private void add(final TreeEntry entry) {
            entries.add(entry);
            remainingEntries--;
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
