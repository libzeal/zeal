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

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Decides which evaluations in a tree are shown. Marked evaluations (root
// causes, the evaluations that decided a passing result, and the path to them)
// are always shown. Every other evaluation is shown only if it fits within the
// budgets: the number of children shown per parent, the total number of lines,
// and the depth below which only marked evaluations are expanded. Each run of
// hidden siblings is replaced by a single line counting them.
final class TreePlanner {

    private final Map<Evaluation, String> markers;
    private final Set<Evaluation> marked;
    private final DisplayNames names;
    private final List<Entry> entries = new ArrayList<>();
    private int remainingLines = FormatLimits.MAX_TREE_LINES;

    private TreePlanner(final Map<Evaluation, String> markers, final Set<Evaluation> marked, final DisplayNames names) {
        this.markers = markers;
        this.marked = marked;
        this.names = names;
    }

    static List<Entry> plan(final Evaluation root, final List<Cause.Trace> traces, final DisplayNames names) {

        final TreePlanner planner = new TreePlanner(markersOf(root, traces), markedOf(traces), names);

        planner.addEvaluation(root, 0);

        return planner.entries;
    }

    private static Map<Evaluation, String> markersOf(final Evaluation root, final List<Cause.Trace> traces) {

        // An identity map is used so that the root causes are keyed by
        // identity rather than according to equals(), which might match for
        // Evaluations with the same field values, like two Tautologies. This
        // is critical when marking the exact instance that is a root cause
        // during formatting, since the comparison will be done by identity,
        // not by field comparisons.
        //
        // This map also reduces lookup to O(1) rather than O(n) for a List. A
        // HashMap is not used because it relies on equals() and hashCode() to
        // compare, requiring a CompoundEvaluation to hash its entire tree.
        final Map<Evaluation, String> markers = new IdentityHashMap<>();

        for (int i = 0; i < traces.size(); i++) {

            final Evaluation rootCause = traces.get(i).rootCause();

            // The root is never marked, since its result is already shown on
            // its own line and, when it fails, it is explained under the root
            // cause heading
            if (rootCause != root) {
                markers.putIfAbsent(rootCause, markerOf(root, traces.size(), i + 1));
            }
        }

        return markers;
    }

    private static String markerOf(final Evaluation root, final int rootCauseCount, final int number) {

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

    // Every evaluation on a cause trace, from the root down to the root cause,
    // keyed by identity for the same reasons as the markers
    private static Set<Evaluation> markedOf(final List<Cause.Trace> traces) {

        final Set<Evaluation> marked = Collections.newSetFromMap(new IdentityHashMap<>());

        for (final Cause.Trace trace : traces) {
            marked.addAll(trace.evaluations());
        }

        return marked;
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
        final HiddenRun hidden = new HiddenRun();
        int shown = 0;

        for (int i = 0; i < children.size(); i++) {

            final SkippableEvaluation child = children.get(i);
            final boolean isMarked = isMarked(child);

            if (!isMarked && !canShow(expandsUnmarked, shown)) {
                hidden.add(child);
                continue;
            }

            // Marked children are always shown, so they do not count toward
            // the number of children shown
            if (!isMarked) {
                shown++;
            }

            hidden.flush(depth + 1);

            switch (child) {
                case Evaluated(Evaluation evaluation) -> addEvaluation(evaluation, depth + 1);
                case Skipped skipped -> addSkipped(skipped.expression(), childNames.get(i), depth + 1);
            }
        }

        hidden.flush(depth + 1);
    }

    private boolean isMarked(final SkippableEvaluation child) {
        return child instanceof Evaluated(Evaluation evaluation) && marked.contains(evaluation);
    }

    private void addSkipped(final Expression expression, final String name, final int depth) {

        add(new SkippedNode(depth, name));

        if (expression instanceof final CompoundExpression compound) {

            final List<Expression> children = compound.children();
            final List<String> childNames = DisplayNames.numbered(
                    children.stream().map(Expression::name).toList()
            );
            final boolean expands = depth < FormatLimits.MAX_INDENT_DEPTH;
            final HiddenRun hidden = new HiddenRun();
            int shown = 0;

            for (int i = 0; i < children.size(); i++) {
                if (canShow(expands, shown)) {
                    hidden.flush(depth + 1);
                    shown++;
                    addSkipped(children.get(i), childNames.get(i), depth + 1);
                }
                else {
                    hidden.addSkipped();
                }
            }

            hidden.flush(depth + 1);
        }
    }

    private boolean canShow(final boolean expands, final int shownSiblings) {
        return expands && shownSiblings < FormatLimits.MAX_TREE_CHILDREN && remainingLines > 0;
    }

    private void add(final Entry entry) {
        entries.add(entry);
        remainingLines--;
    }

    // Counts a run of consecutive hidden siblings, which is added as a single
    // line when the run ends
    private final class HiddenRun {

        private int passed;
        private int failed;
        private int skipped;

        void add(final SkippableEvaluation child) {
            switch (child) {
                case Evaluated(Evaluation evaluation) when evaluation.isTrue() -> passed++;
                case Evaluated ignored -> failed++;
                case Skipped ignored -> skipped++;
            }
        }

        void addSkipped() {
            skipped++;
        }

        void flush(final int depth) {

            if (passed + failed + skipped > 0) {
                TreePlanner.this.add(new Hidden(depth, passed, failed, skipped));
            }

            passed = 0;
            failed = 0;
            skipped = 0;
        }
    }
}
