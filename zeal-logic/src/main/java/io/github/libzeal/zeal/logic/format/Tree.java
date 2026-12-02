package io.github.libzeal.zeal.logic.format;

import io.github.libzeal.zeal.logic.CompoundExpression;
import io.github.libzeal.zeal.logic.Expression;
import io.github.libzeal.zeal.logic.evaluation.Cause;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Skipped;
import org.jspecify.annotations.Nullable;

import java.time.Duration;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import static java.util.Objects.requireNonNull;

record Tree(List<Tree.Entry> entries) implements Section {

    static final String ROOT_CAUSE = "Root cause";
    static final String DECIDED_BY = "Decided by";
    private static final String INDENT = "    ";
    private static final String MARKER_ARROW = "  <-- ";

    Tree {
        entries = List.copyOf(entries);
    }

    sealed interface Entry permits Node, SkippedNode {
        int depth();
    }

    record Node(int depth, boolean isTrue, String name, Duration duration, @Nullable String marker) implements Entry {

        Node {
            requireNonNull(name);
            requireNonNull(duration);
        }
    }

    record SkippedNode(int depth, String name) implements Entry {

        SkippedNode {
            requireNonNull(name);
        }
    }

    static Tree of(final Evaluation root, final List<Cause.Trace> traces, final DisplayNames names) {

        final List<Entry> entries = new ArrayList<>();

        addEvaluation(root, 0, markersOf(root, traces), names, entries);

        return new Tree(entries);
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
            return DECIDED_BY;
        }
        else if (rootCauseCount == 1) {
            return ROOT_CAUSE;
        }
        else {
            return ROOT_CAUSE + " " + number;
        }
    }

    private static void addEvaluation(
            final Evaluation evaluation, final int depth, final Map<Evaluation, String> markers,
            final DisplayNames names, final List<Entry> entries
    ) {

        entries.add(new Node(
                depth,
                evaluation.isTrue(),
                names.nameOf(evaluation),
                evaluation.duration(),
                markers.get(evaluation)
        ));

        if (evaluation instanceof final CompoundEvaluation compound) {

            final List<SkippableEvaluation> children = compound.children();
            final List<String> childNames = DisplayNames.ofChildren(compound);

            for (int i = 0; i < children.size(); i++) {
                switch (children.get(i)) {
                    case Evaluated(Evaluation evaluated) ->
                            addEvaluation(evaluated, depth + 1, markers, names, entries);
                    case Skipped skipped ->
                            addSkipped(skipped.expression(), childNames.get(i), depth + 1, entries);
                }
            }
        }
    }

    private static void addSkipped(
            final Expression expression, final String name,
            final int depth, final List<Entry> entries
    ) {

        entries.add(new SkippedNode(depth, name));

        if (expression instanceof final CompoundExpression compound) {

            final List<Expression> children = compound.children();
            final List<String> childNames = DisplayNames.numbered(
                    children.stream().map(Expression::name).toList()
            );

            for (int i = 0; i < children.size(); i++) {
                addSkipped(children.get(i), childNames.get(i), depth + 1, entries);
            }
        }
    }

    @Override
    public List<String> lines() {

        final List<String> lines = new ArrayList<>();

        lines.add("Evaluation:");

        for (final Entry entry : entries) {
            lines.add(INDENT.repeat(entry.depth()) + line(entry));
        }

        return lines;
    }

    private static String line(final Entry entry) {
        return switch (entry) {
            case Node node -> nodeLine(node);
            case SkippedNode skipped -> "[-] " + skipped.name() + " (skipped)";
        };
    }

    private static String nodeLine(final Node node) {

        final String line = (node.isTrue() ? "[T] " : "[F] ") +
                node.name() +
                " (" + DurationFormatter.format(node.duration()) + ")";

        return node.marker() == null ? line : line + MARKER_ARROW + node.marker();
    }
}
