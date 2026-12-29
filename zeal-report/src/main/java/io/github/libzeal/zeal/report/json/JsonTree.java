package io.github.libzeal.zeal.report.json;

import io.github.libzeal.zeal.logic.describe.Description;
import io.github.libzeal.zeal.logic.evaluation.CompoundEvaluation;
import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.logic.evaluation.Rationale;
import io.github.libzeal.zeal.logic.evaluation.SkipCause;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation;
import io.github.libzeal.zeal.logic.evaluation.SkippableEvaluation.Evaluated;
import io.github.libzeal.zeal.report.describe.DescriptionText;
import io.github.libzeal.zeal.report.describe.DisplayNames;
import io.github.libzeal.zeal.report.describe.Outcome;
import io.github.libzeal.zeal.report.tree.TreeEntry;
import io.github.libzeal.zeal.report.tree.TreeLimits;
import io.github.libzeal.zeal.report.tree.TreePlanner;
import org.jspecify.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

final class JsonTree {

    private static final TreePlanner PLANNER = new TreePlanner();
    private static final int MAXIMUM_DECIDED_BY = 10;

    private final JsonWriter json;
    private final Deque<Node> open = new ArrayDeque<>();

    private JsonTree(final JsonWriter json) {
        this.json = json;
    }

    static void write(final JsonWriter json, final Evaluation evaluation, final TreeLimits limits) {

        final JsonTree tree = new JsonTree(json);

        json.name("evaluation");

        for (final TreeEntry entry : PLANNER.plan(evaluation, evaluation.cause().traces(), limits)) {
            tree.closeNodesFrom(entry.depth());
            tree.open(entry);
        }

        tree.closeNodesFrom(0);
    }

    // The entries are in the order of the tree, so an entry belongs to the
    // last one before it that is less deep
    private void closeNodesFrom(final int depth) {

        while (!open.isEmpty() && open.element().depth >= depth) {

            if (open.pop().hasChildren) {
                json.endArray();
            }

            json.endObject();
        }
    }

    private void open(final TreeEntry entry) {

        final Node parent = open.peek();

        if (parent != null && !parent.hasChildren) {
            json.name("children").beginArray();
            parent.hasChildren = true;
        }

        json.beginObject();

        switch (entry) {
            case TreeEntry.EvaluationEntry evaluated -> writeEvaluated(evaluated.name(), evaluated.evaluation());
            case TreeEntry.Skipped(int ignored, Description name, SkippableEvaluation.Skipped skipped) ->
                    writeSkipped(parent, name, skipped);
            case TreeEntry.Collapsed collapsed -> writeCollapsed(collapsed.evaluations());
            case TreeEntry.Elided elided ->
                    json.name("elided").beginObject().name("levels").value(elided.evaluations().size()).endObject();
        }

        open.push(new Node(entry));
    }

    private void writeEvaluated(final Description name, final Evaluation evaluation) {

        final Rationale rationale = evaluation.rationale();

        writeNameAndOutcome(name, Outcome.of(evaluation));
        evaluation.duration().ifPresent(duration -> json.name("durationNanos").value(duration.toNanos()));

        JsonRationale.write(json, rationale.expected(), rationale.actual(), rationale.hint().orElse(null));
    }

    private void writeSkipped(
            final @Nullable Node parent,
            final Description name,
            final SkippableEvaluation.Skipped skipped
    ) {

        writeNameAndOutcome(name, Outcome.SKIPPED);

        // The children of a skipped evaluation were skipped for the same
        // reason as their parent, so it is not repeated for each one
        if (parent != null && skipped.directCause() instanceof SkipCause.Decided(List<Evaluation> evaluations)) {
            writeDecidedBy(parent, evaluations);
        }
    }

    private void writeDecidedBy(final Node parent, final List<Evaluation> evaluations) {

        final int count = Math.min(evaluations.size(), MAXIMUM_DECIDED_BY);
        final int omitted = evaluations.size() - count;

        json.name("decidedBy").beginArray();

        for (final Evaluation evaluation : evaluations.subList(0, count)) {
            json.value(DescriptionText.of(parent.nameOf(evaluation)));
        }

        json.endArray();

        if (omitted > 0) {
            json.name("omittedDecidedBy").value(omitted);
        }
    }

    private void writeCollapsed(final List<SkippableEvaluation> evaluations) {

        json.name("collapsed").beginObject();

        Outcome.count(evaluations).forEach((outcome, count) -> json.name(outcome.text()).value(count));

        json.endObject();
    }

    private void writeNameAndOutcome(final Description name, final Outcome outcome) {
        json.name("name").value(DescriptionText.of(name)).name("outcome").value(outcome.text());
    }

    private static final class Node {

        private final TreeEntry entry;
        private final int depth;
        private boolean hasChildren;
        private @Nullable Map<Evaluation, Description> childNames;

        private Node(final TreeEntry entry) {
            this.entry = entry;
            this.depth = entry.depth();
        }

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
                    if (compound.children().get(i) instanceof Evaluated(Evaluation child)) {
                        names.put(child, displayNames.get(i));
                    }
                }
            }

            return names;
        }
    }
}
