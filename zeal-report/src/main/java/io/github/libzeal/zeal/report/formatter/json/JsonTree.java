package io.github.libzeal.zeal.report.formatter.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.*;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.describe.DisplayNames;
import io.github.libzeal.zeal.report.describe.Outcome;
import io.github.libzeal.zeal.report.tree.TreeEntry;
import io.github.libzeal.zeal.report.tree.TreeLimits;
import io.github.libzeal.zeal.report.tree.TreePlanner;
import org.jspecify.annotations.Nullable;

import java.util.*;

/**
 * Writes the tree of an evaluation as JSON. The {@link TreePlanner} creates a
 * flat list of entries, so this class keeps the entries that are still open and
 * closes them as soon as an entry follows that is not below them. For example,
 * the entries on the left create the JSON on the right:
 * <pre>{@code
 * AND          {"name":"AND","children":[
 *     OR           {"name":"OR","children":[
 *         a            {"name":"a"}]},
 *     b            {"name":"b"}]}
 * }</pre>
 * What was left out does not have an object of its own. Siblings that are left
 * out are counted by their parent, and the levels left out above a root cause
 * are counted by that root cause (see {@link JsonOmitted}).
 *
 * @author Justin Albano
 */
final class JsonTree {

    private static final TreePlanner PLANNER = new TreePlanner();
    private static final int MAXIMUM_DECIDED_BY = 10;

    private final JsonWriter json;
    private final Deque<Node> open = new ArrayDeque<>();
    private final Set<Evaluation> causes;
    private int elidedLevels;

    private JsonTree(final JsonWriter json, final Set<Evaluation> causes) {
        this.json = json;
        this.causes = causes;
    }

    /**
     * Writes the tree of the supplied evaluation in the current object.
     *
     * @param json
     *         The writer.
     * @param evaluation
     *         The evaluation at the root of the tree.
     * @param limits
     *         The limits of the tree.
     */
    static void write(final JsonWriter json, final Evaluation evaluation, final TreeLimits limits) {

        final List<Cause.Trace> traces = evaluation.cause().traces();
        final JsonTree tree = new JsonTree(json, causesOf(traces));

        json.name("evaluation");

        for (final TreeEntry entry : PLANNER.plan(evaluation, traces, limits)) {
            tree.closeNodesFrom(entry.depth());
            tree.write(entry);
        }

        tree.closeNodesFrom(0);
    }

    private static Set<Evaluation> causesOf(final List<Cause.Trace> traces) {
        // Different evaluations can be equal, so they are compared by identity

        final Set<Evaluation> causes = Collections.newSetFromMap(new IdentityHashMap<>());

        for (final Cause.Trace trace : traces) {
            causes.add(trace.rootCause());
        }

        return causes;
    }

    private void closeNodesFrom(final int depth) {
        // The entries are in the order of the tree, so an entry belongs to the
        // last one before it that is less deep

        while (!open.isEmpty() && open.element().depth >= depth) {

            final Node node = open.pop();

            if (node.hasChildren) {
                json.endArray();
            }

            JsonOmitted.write(json, node.omitted);

            json.endObject();
        }
    }

    private void write(final TreeEntry entry) {
        switch (entry) {
            case TreeEntry.EvaluationEntry evaluated -> {
                open(entry);
                writeEvaluated(evaluated);
            }
            case TreeEntry.Skipped(
                    int ignored, Description name,
                    SkippableEvaluation.Skipped skipped
            ) -> {
                final Node parent = open.element();

                writeSkipped(parent, open(entry), name, skipped);
            }
            case TreeEntry.Collapsed collapsed ->
                    open.element().omit("children", collapsed.evaluations().size());
            case TreeEntry.Elided elided ->
                // The next entry is the root cause below these levels
                    elidedLevels = elided.evaluations().size();
        }
    }

    private Node open(final TreeEntry entry) {

        final Node parent = open.peek();
        final Node node = new Node(entry);

        if (parent != null && !parent.hasChildren) {
            json.name("children").beginArray();
            parent.hasChildren = true;
        }

        json.beginObject();

        node.omit("levels", elidedLevels);
        elidedLevels = 0;

        open.push(node);

        return node;
    }

    private void writeEvaluated(final TreeEntry.EvaluationEntry entry) {

        final Evaluation evaluation = entry.evaluation();
        final Rationale rationale = evaluation.rationale();

        writeNameAndOutcome(entry.name(), evaluation.name(), Outcome.of(evaluation));

        if (causes.contains(evaluation)) {
            json.name("cause").value(true);
        }

        evaluation.duration().ifPresent(duration -> json.name("durationNanos").value(duration.toNanos()));

        JsonRationale.write(json, rationale.expected(), rationale.actual(), rationale.hint().orElse(null));
    }

    private void writeSkipped(
            final Node parent,
            final Node node,
            final Description name,
            final SkippableEvaluation.Skipped skipped
    ) {

        writeNameAndOutcome(name, skipped.name(), Outcome.SKIPPED);

        // The children of a skipped evaluation were skipped for the same
        // reason as their parent, so it is not repeated for each one
        if (skipped.directCause() instanceof SkipCause.Decided(
                List<Evaluation> evaluations
        )) {
            writeDecidedBy(parent, node, evaluations);
        }
    }

    private void writeDecidedBy(final Node parent, final Node node, final List<Evaluation> evaluations) {

        final int count = Math.min(evaluations.size(), MAXIMUM_DECIDED_BY);

        json.name("decidedBy").beginArray();

        for (final Evaluation evaluation : evaluations.subList(0, count)) {
            json.value(DescriptionText.of(parent.nameOf(evaluation)));
        }

        json.endArray();

        node.omit("decidedBy", evaluations.size() - count);
    }

    private void writeNameAndOutcome(
            final Description displayName,
            final Description name,
            final Outcome outcome
    ) {
        // The displayed name can be numbered, which hides its condition
        json.name("name").value(DescriptionText.of(displayName));

        JsonCondition.write(json, name);

        json.name("outcome").value(outcome.text());
    }

    /**
     * An entry whose object has not been closed yet, since its children may
     * follow.
     */
    private static final class Node {

        private final TreeEntry entry;
        private final int depth;
        private final Map<String, Integer> omitted = new LinkedHashMap<>();
        private boolean hasChildren;
        private @Nullable Map<Evaluation, Description> childNames;

        private Node(final TreeEntry entry) {
            this.entry = entry;
            this.depth = entry.depth();
        }

        private void omit(final String name, final int count) {
            if (count > 0) {
                omitted.merge(name, count, Integer::sum);
            }
        }

        /**
         * Obtains the display name of a child of this entry, so that it is
         * named in the same way as in the tree, even if the child itself is not
         * shown. The names are only found once one of them is needed.
         *
         * @param child
         *         The child.
         *
         * @return The display name of the child.
         */
        private Description nameOf(final Evaluation child) {

            if (childNames == null) {
                childNames = findChildNames();
            }

            return childNames.getOrDefault(child, child.name());
        }

        private Map<Evaluation, Description> findChildNames() {

            final Map<Evaluation, Description> names = new IdentityHashMap<>();

            if (entry instanceof final TreeEntry.EvaluationEntry evaluated
                    && evaluated.evaluation() instanceof final CompoundEvaluation compound) {

                final List<Description> displayNames = DisplayNames.ofChildren(compound);

                for (int i = 0; i < displayNames.size(); i++) {
                    if (compound.children().get(i) instanceof Evaluated(
                            Evaluation child
                    )) {
                        names.put(child, displayNames.get(i));
                    }
                }
            }

            return names;
        }
    }
}
