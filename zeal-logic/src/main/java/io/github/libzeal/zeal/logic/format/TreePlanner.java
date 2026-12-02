package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import io.github.libzeal.zeal.logic.format.Tree.Entry;
import io.github.libzeal.zeal.logic.format.Tree.Hidden;
import io.github.libzeal.zeal.logic.format.Tree.Node;
import io.github.libzeal.zeal.logic.format.Tree.SkippedNode;

import java.util.*;

// Decides which evaluations in a tree are shown. Marked evaluations (root
// causes, the evaluations that decided a passing result, and the path to them)
// are always shown. Every other evaluation is shown only if it fits within the
// budgets: the number of children shown per parent, the total number of lines,
// and the depth below which only marked evaluations are expanded. Each run of
// hidden siblings is replaced by a single line counting them.
final class TreePlanner {

    // The markers and marked evaluations are keyed by identity rather than
    // according to equals(), which might match for Evaluations with the same
    // field values, like two Tautologies. This is critical when marking the
    // exact instance that is a root cause, since the comparison is done by
    // identity, not by field comparisons.
    //
    // Identity also reduces lookup to O(1) rather than O(n) for a List. A
    // HashMap is not used because it relies on equals() and hashCode() to
    // compare, requiring a CompoundEvaluation to hash its entire tree.
    private final Map<Evaluation, String> markers = new IdentityHashMap<>();
    private final Set<Evaluation> marked = Collections.newSetFromMap(new IdentityHashMap<>());
    private final DisplayNames names;
    private final List<Entry> entries = new ArrayList<>();
    private int remainingLines = FormatLimits.MAX_TREE_LINES;

    private TreePlanner(final DisplayNames names) {
        this.names = names;
    }

    static List<Entry> plan(
            final Evaluation root,
            final List<Cause.Trace> traces,
            final DisplayNames names
    ) {

        final TreePlanner planner = new TreePlanner(names);

        planner.mark(root, traces);
        planner.addEvaluation(root, 0);

        return planner.entries;
    }

    // Marks every evaluation on a cause trace (from the root down to the root
    // cause), and labels each root cause
    private void mark(final Evaluation root, final List<Cause.Trace> traces) {

        for (int i = 0; i < traces.size(); i++) {

            final Cause.Trace trace = traces.get(i);
            final Evaluation rootCause = trace.rootCause();

            marked.addAll(trace.evaluations());

            // The root is never labeled, since its result is already shown on
            // its own line and, when it fails, it is explained under the root
            // cause heading
            if (rootCause != root) {
                markers.putIfAbsent(rootCause, markerOf(root, traces.size(), i + 1));
            }
        }
    }

    private static String markerOf(
            final Evaluation root,
            final int rootCauseCount,
            final int number
    ) {

        if (root.isTrue()) {
            return Tree.DECIDED_BY;
        }
        else if (rootCauseCount == 1) {
            return Tree.ROOT_CAUSE;
        }
        else {
            return Tree.ROOT_CAUSE + " " + number;
        }
    }

    private void addEvaluation(final Evaluation evaluation, final int depth) {

        add(new Node(
                depth,
                evaluation.isTrue(),
                names.nameOf(evaluation),
                evaluation.duration(),
                markers.get(evaluation)
        ));

        if (evaluation instanceof final CompoundEvaluation compound) {
            addChildren(compound, depth);
        }
    }

    private void addChildren(final CompoundEvaluation compound, final int depth) {

        final List<SkippableEvaluation> children = compound.children();
        final List<String> childNames = DisplayNames.ofChildren(compound);
        final boolean expandsUnmarked = marked.contains(compound) || depth < FormatLimits.MAX_INDENT_DEPTH;
        Hidden hidden = Hidden.none(depth + 1);
        int shown = 0;

        for (int i = 0; i < children.size(); i++) {

            final SkippableEvaluation child = children.get(i);
            final boolean isMarked = isMarked(child);

            if (!isMarked && !canShow(expandsUnmarked, shown)) {
                hidden = withChild(hidden, child);
                continue;
            }

            // Marked children are always shown, so they do not count toward
            // the number of children shown
            if (!isMarked) {
                shown++;
            }

            hidden = addHidden(hidden);

            switch (child) {
                case Evaluated(Evaluation evaluation) ->
                        addEvaluation(evaluation, depth + 1);
                case Skipped skipped ->
                        addSkipped(skipped.expression(), childNames.get(i), depth + 1);
            }
        }

        addHidden(hidden);
    }

    private static Hidden withChild(final Hidden hidden, final SkippableEvaluation child) {
        return switch (child) {
            case Evaluated(Evaluation evaluation) when evaluation.isTrue() ->
                    hidden.withPassed();
            case Evaluated ignored -> hidden.withFailed();
            case Skipped ignored -> hidden.withSkipped();
        };
    }

    private boolean isMarked(final SkippableEvaluation child) {
        return child instanceof Evaluated(
                Evaluation evaluation
        ) && marked.contains(evaluation);
    }

    private void addSkipped(final Expression expression, final String name, final int depth) {

        add(new SkippedNode(depth, name));

        if (expression instanceof final CompoundExpression compound) {

            final List<Expression> children = compound.children();
            final List<String> childNames = DisplayNames.numbered(
                    children.stream().map(Expression::name).toList()
            );
            final boolean expands = depth < FormatLimits.MAX_INDENT_DEPTH;
            Hidden hidden = Hidden.none(depth + 1);
            int shown = 0;

            for (int i = 0; i < children.size(); i++) {
                if (canShow(expands, shown)) {
                    hidden = addHidden(hidden);
                    shown++;
                    addSkipped(children.get(i), childNames.get(i), depth + 1);
                }
                else {
                    hidden = hidden.withSkipped();
                }
            }

            addHidden(hidden);
        }
    }

    private boolean canShow(final boolean expands, final int shownSiblings) {
        return expands && shownSiblings < FormatLimits.MAX_TREE_CHILDREN && remainingLines > 0;
    }

    private void add(final Entry entry) {
        entries.add(entry);
        remainingLines--;
    }

    // Ends a run of hidden siblings, adding it as a single line if it hid any,
    // and starts a new, empty run
    private Hidden addHidden(final Hidden hidden) {

        if (hidden.count() > 0) {
            add(hidden);
        }

        return Hidden.none(hidden.depth());
    }
}
