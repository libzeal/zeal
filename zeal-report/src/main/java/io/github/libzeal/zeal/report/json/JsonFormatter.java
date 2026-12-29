package io.github.libzeal.zeal.report.json;

import io.github.libzeal.zeal.logic.evaluation.Evaluation;
import io.github.libzeal.zeal.report.FailedAssertion;
import io.github.libzeal.zeal.report.FormatConfiguration;
import io.github.libzeal.zeal.report.Formatter;
import io.github.libzeal.zeal.report.Report;
import io.github.libzeal.zeal.report.describe.Outcome;
import io.github.libzeal.zeal.report.tree.TreeLimits;
import org.jspecify.annotations.Nullable;

import java.util.function.UnaryOperator;

import static io.github.libzeal.zeal.report.tree.Limits.requireAtLeast;
import static java.util.Objects.requireNonNull;

public final class JsonFormatter implements Formatter {

    private static final int VERSION = 1;

    private final CausesConfiguration causes;
    private final TreeConfiguration tree;

    public JsonFormatter() {
        this(CausesConfiguration.DEFAULTS, TreeConfiguration.DEFAULTS);
    }

    private JsonFormatter(final CausesConfiguration causes, final TreeConfiguration tree) {
        this.causes = requireNonNull(causes);
        this.tree = requireNonNull(tree);
    }

    public CausesConfiguration causes() {
        return causes;
    }

    public JsonFormatter withCauses(final UnaryOperator<CausesConfiguration> change) {
        return new JsonFormatter(change.apply(causes), tree);
    }

    public TreeConfiguration tree() {
        return tree;
    }

    public JsonFormatter withTree(final UnaryOperator<TreeConfiguration> change) {
        return new JsonFormatter(causes, change.apply(tree));
    }

    @Override
    public Report format(final Evaluation evaluation, final FormatConfiguration configuration) {

        requireNonNull(evaluation);
        requireNonNull(configuration);

        return createReport(evaluation, null);
    }

    @Override
    public Report formatFailure(final FailedAssertion failure, final FormatConfiguration configuration) {

        requireNonNull(failure);
        requireNonNull(configuration);

        return createReport(failure.evaluation(), failure.message().orElse(null));
    }

    private Report createReport(final Evaluation evaluation, final @Nullable String message) {

        final JsonWriter json = new JsonWriter();
        final TreeLimits limits = new TreeLimits(
                causes.maximum,
                tree.maximumChildren,
                tree.maximumEvaluations,
                tree.maximumDepth,
                tree.maximumExpandedDepth
        );

        json.beginObject().name("version").value(VERSION);

        if (message != null) {
            json.name("message").value(message);
        }

        json.name("outcome").value(Outcome.of(evaluation).text());

        JsonCauses.write(json, evaluation.cause().traces(), causes.maximum);
        JsonTree.write(json, evaluation, limits);

        json.endObject();

        return new Report(json.toString());
    }

    public static final class CausesConfiguration {

        private static final CausesConfiguration DEFAULTS = new CausesConfiguration(100);

        private final int maximum;

        private CausesConfiguration(final int maximum) {
            this.maximum = requireAtLeast(1, maximum, "maximum number of causes");
        }

        public int maximum() {
            return maximum;
        }

        public CausesConfiguration withMaximum(final int maximum) {
            return new CausesConfiguration(maximum);
        }
    }

    public static final class TreeConfiguration {

        private static final TreeConfiguration DEFAULTS = new TreeConfiguration(
                1_000,
                Integer.MAX_VALUE,
                100,
                Integer.MAX_VALUE
        );

        private final int maximumEvaluations;
        private final int maximumChildren;
        private final int maximumDepth;
        private final int maximumExpandedDepth;

        private TreeConfiguration(
                final int maximumEvaluations,
                final int maximumChildren,
                final int maximumDepth,
                final int maximumExpandedDepth
        ) {
            this.maximumEvaluations = requireAtLeast(0, maximumEvaluations, "maximum number of evaluations");
            this.maximumChildren = requireAtLeast(0, maximumChildren, "maximum number of children");
            this.maximumDepth = requireAtLeast(0, maximumDepth, "maximum depth");
            this.maximumExpandedDepth = requireAtLeast(0, maximumExpandedDepth, "maximum expanded depth");
        }

        public int maximumEvaluations() {
            return maximumEvaluations;
        }

        public TreeConfiguration withMaximumEvaluations(final int maximumEvaluations) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }

        public int maximumChildren() {
            return maximumChildren;
        }

        public TreeConfiguration withMaximumChildren(final int maximumChildren) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }

        public int maximumDepth() {
            return maximumDepth;
        }

        public TreeConfiguration withMaximumDepth(final int maximumDepth) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }

        public int maximumExpandedDepth() {
            return maximumExpandedDepth;
        }

        public TreeConfiguration withMaximumExpandedDepth(final int maximumExpandedDepth) {
            return new TreeConfiguration(maximumEvaluations, maximumChildren, maximumDepth, maximumExpandedDepth);
        }
    }
}
